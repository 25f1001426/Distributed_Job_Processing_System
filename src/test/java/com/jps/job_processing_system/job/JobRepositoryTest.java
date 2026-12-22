package com.jps.job_processing_system.job;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.jps.job_processing_system.job.Job;
import com.jps.job_processing_system.job.JobRepository;
import com.jps.job_processing_system.job.JobStatus;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class JobRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17");

    @Autowired JobRepository repo;

    @Test
    void savesAndQueriesByStatus() {
        repo.saveAndFlush(new Job("EMAIL", Map.of("to", "a@b.com"), 3, null));

        var page = repo.findByStatus(JobStatus.QUEUED, PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getPayload()).containsEntry("to", "a@b.com");
    }

    @Test
    void duplicateIdempotencyKeyIsRejectedByDatabase() {
        repo.saveAndFlush(new Job("EMAIL", Map.of(), 3, "key-1"));

        assertThatThrownBy(() ->
                repo.saveAndFlush(new Job("EMAIL", Map.of(), 3, "key-1")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}