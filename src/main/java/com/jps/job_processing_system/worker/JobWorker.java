package com.jps.job_processing_system.worker;
import com.jps.job_processing_system.job.ClaimedJob;
import com.jps.job_processing_system.job.JobExecutionService;
import com.jps.job_processing_system.messaging.RabbitConfig;
import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
public class JobWorker {

    private static final Logger log = LoggerFactory.getLogger(JobWorker.class);

    private final JobExecutionService execution;
    private final JobHandlerRegistry registry;

    public JobWorker(JobExecutionService execution, JobHandlerRegistry registry) {
        this.execution = execution;
        this.registry = registry;
    }

    @RabbitListener(queues = RabbitConfig.JOBS_QUEUE)
    public void onMessage(String body, Channel channel,@Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {
        UUID jobId;
        try {
            jobId = UUID.fromString(body.trim());
        } catch (IllegalArgumentException e) {
            log.error("Malformed message body '{}', sending to DLQ", body);
            channel.basicReject(tag, false);        
            return;
        }

        try {
            process(jobId);
            channel.basicAck(tag, false);             
        } catch (Exception e) {
            log.error("Could not record outcome for job {}, requeueing", jobId, e);
            channel.basicNack(tag, false, true);
        }
    }

    private void process(UUID jobId) {
        Optional<ClaimedJob> claimed;
        try {
            claimed = execution.claim(jobId);
        } catch (OptimisticLockingFailureException e) {
            log.info("Job {} was claimed by another worker", jobId);
            return;
        }
        if (claimed.isEmpty()) return;

        ClaimedJob job = claimed.get();
        log.info("Running job {} type={} attempt={}", job.id(), job.type(), job.attempt());

        Map<String, Object> result;
        try {
            result = registry.get(job.type()).handle(job.payload());
        } catch (Exception handlerError) {
            var status = execution.fail(job.id(), handlerError.toString());
            log.warn("Job {} failed on attempt {} -> {}: {}",job.id(), job.attempt(), status, handlerError.toString());
            return;
        }
        execution.complete(job.id(), result == null ? Map.of() : result);
        log.info("Job {} succeeded", job.id());
    }
}
