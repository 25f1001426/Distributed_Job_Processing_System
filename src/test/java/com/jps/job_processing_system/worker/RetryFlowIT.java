package com.jps.job_processing_system.worker;
import com.jps.job_processing_system.job.Job;
import com.jps.job_processing_system.job.JobRepository;
import com.jps.job_processing_system.job.JobService;
import com.jps.job_processing_system.job.JobStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.rabbitmq.RabbitMQContainer;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest(properties = "app.retry.delays=1s,1s,1s")
@Testcontainers
class RetryFlowIT {

    @Container @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Container @ServiceConnection
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:4-management");

    @TestConfiguration
    static class TestHandlers {
        @Bean
        JobHandler failTwiceThenSucceed() {
            AtomicInteger calls = new AtomicInteger();
            return new JobHandler() {
                public String type() { return "FAIL_TWICE"; }
                public Map<String, Object> handle(Map<String, Object> payload) {
                    if (calls.incrementAndGet() <= 2) {
                        throw new IllegalStateException("not yet");
                    }
                    return Map.of("ok", true);
                }
            };
        }
    }

    @Autowired JobService service;
    @Autowired JobRepository repo;

    private Job waitForStatus(UUID id, JobStatus expected) {
        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                assertThat(repo.findById(id).orElseThrow().getStatus()).isEqualTo(expected));
        return repo.findById(id).orElseThrow();
    }

    @Test
    void temporaryFailureRecoversOnItsOwn() {
        UUID id = service.submit("FAIL_TWICE", Map.of(), 5, null).job().getId();

        Job job = waitForStatus(id, JobStatus.SUCCEEDED);

        assertThat(job.getAttempts()).isEqualTo(3);   // failed twice, succeeded on the third try
    }

    @Test
    void permanentFailureRetriesThenDies() {
        UUID id = service.submit("FAIL", Map.of(), 3, null).job().getId();

        Job job = waitForStatus(id, JobStatus.DEAD);

        assertThat(job.getAttempts()).isEqualTo(3);
        assertThat(job.getLastError()).contains("Simulated failure");
    }
}