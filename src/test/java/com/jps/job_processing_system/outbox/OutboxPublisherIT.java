package com.jps.job_processing_system.outbox;
import com.jps.job_processing_system.job.JobService;
import com.jps.job_processing_system.messaging.RabbitConfig;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.rabbitmq.RabbitMQContainer;
import org.springframework.test.context.TestPropertySource;

import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
@TestPropertySource(properties = "spring.rabbitmq.listener.simple.auto-startup=false")
@SpringBootTest
@Testcontainers
class OutboxPublisherIT {

    @Container @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Container @ServiceConnection
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:4-management");

    @Autowired JobService service;
    @Autowired RabbitTemplate rabbitTemplate;
    @Autowired OutboxEventRepository outbox;

    @Test
    void submittedJobIsPublishedToRabbit() {
        var job = service.submit("EMAIL", Map.of("to", "a@b.com"), null, null).job();

        Message msg = rabbitTemplate.receive(RabbitConfig.JOBS_QUEUE, 10_000);

        assertThat(msg).isNotNull();
        assertThat(new String(msg.getBody())).isEqualTo(job.getId().toString());
        await().atMost(Duration.ofSeconds(5))
               .untilAsserted(() -> assertThat(outbox.countByPublishedAtIsNull()).isZero());
    }
}
