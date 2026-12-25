package com.jps.job_processing_system.worker;
import com.jps.job_processing_system.job.Job;
import com.jps.job_processing_system.job.JobRepository;
import com.jps.job_processing_system.job.JobService;
import com.jps.job_processing_system.job.JobStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.rabbitmq.RabbitMQContainer;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@Testcontainers
class WorkerFlowIT {

    @Container @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Container @ServiceConnection
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:4-management");

    @Autowired JobService service;
    @Autowired JobRepository repo;

    private Job waitForStatus(UUID id, JobStatus expected) {
        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(repo.findById(id).orElseThrow().getStatus()).isEqualTo(expected));
        return repo.findById(id).orElseThrow();
    }

    @Test
    void emailJobGoesFromQueuedToSucceeded() {
        UUID id = service.submit("EMAIL", Map.of("to", "a@b.com", "delayMs", 50), null, null)
                .job().getId();

        Job job = waitForStatus(id, JobStatus.SUCCEEDED);

        assertThat(job.getAttempts()).isEqualTo(1);
        assertThat(job.getResult()).containsEntry("sent", true);
        assertThat(job.getCompletedAt()).isNotNull();
    }

    @Test
    void failingJobWithOneAttemptEndsDead() {
        UUID id = service.submit("FAIL", Map.of(), 1, null).job().getId();

        Job job = waitForStatus(id, JobStatus.DEAD);

        assertThat(job.getLastError()).contains("Simulated failure");
    }
}
