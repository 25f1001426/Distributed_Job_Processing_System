package com.jps.job_processing_system.outbox;
import com.jps.job_processing_system.messaging.RabbitConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
public class OutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);
    private static final int BATCH_SIZE = 100;

    private final OutboxEventRepository repo;
    private final RabbitTemplate rabbit;
    private final TransactionTemplate tx;

    public OutboxPublisher(OutboxEventRepository repo, RabbitTemplate rabbit,PlatformTransactionManager txManager) {
        this.repo = repo;
        this.rabbit = rabbit;
        this.tx = new TransactionTemplate(txManager);
    }

    @Scheduled(fixedDelayString = "${app.outbox.poll-interval-ms:500}")
    public void publishPending() {
        try {
            Integer sent;
            do {
                sent = tx.execute(status -> publishBatch());
            } while (sent != null && sent == BATCH_SIZE);   // drain backlog quickly
        } catch (AmqpException e) {
            // RabbitMQ down or nack,the transaction rolled back, rows stay unpublished
            log.warn("Outbox publish failed, will retry: {}", e.getMessage());
        }
    }

    private int publishBatch() {
        List<OutboxEvent> batch = repo.lockNextBatch(BATCH_SIZE);
        if (batch.isEmpty()) return 0;

        // invoke() pins one channel so we can wait for the broker's confirms for the whole batch
        rabbit.invoke(ops -> {
            for (OutboxEvent e : batch) {
                ops.convertAndSend(RabbitConfig.JOBS_EXCHANGE, e.getRoutingKey(),
                        e.getJobId().toString(), message -> {
                            message.getMessageProperties().setMessageId(String.valueOf(e.getId()));
                            return message;
                        });
            }
            ops.waitForConfirmsOrDie(5_000);   // throws if the broker nacks or times out
            return null;
        });

        Instant now = Instant.now();
        batch.forEach(e -> e.markPublished(now));   // flushed on commit
        return batch.size();
    }

    /** Keep the table small,delete events published more than an hour ago. */
    @Scheduled(fixedDelay = 3_600_000)
    public void cleanup() {
        tx.executeWithoutResult(s ->repo.deletePublishedBefore(Instant.now().minus(Duration.ofHours(1))));
    }
}
