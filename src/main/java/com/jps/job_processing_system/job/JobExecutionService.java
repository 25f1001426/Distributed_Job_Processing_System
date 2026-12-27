package com.jps.job_processing_system.job;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jps.job_processing_system.outbox.OutboxEvent;
import com.jps.job_processing_system.outbox.OutboxEventRepository;
import com.jps.job_processing_system.messaging.*;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class JobExecutionService {

    private static final Logger log = LoggerFactory.getLogger(JobExecutionService.class);
    private static final int MAX_ERROR_LENGTH = 2000;

    private final JobRepository repo;
    private final OutboxEventRepository outbox;
    private final RetryPolicy retryPolicy;


    public JobExecutionService(JobRepository repo, OutboxEventRepository outbox, RetryPolicy retryPolicy) {
        this.repo = repo;
        this.outbox = outbox;
        this.retryPolicy = retryPolicy;
    }
    @Transactional
    public Optional<ClaimedJob> claim(UUID jobId){
        Job job = repo.findById(jobId).orElse(null);
        if (job == null) {
            log.error("Message refers to unknown job {}, discarding", jobId);
            return Optional.empty();
        }
        if (job.getStatus() != JobStatus.QUEUED && job.getStatus() != JobStatus.RETRYING) {
            log.info("Job {} is {}, skipping message", jobId, job.getStatus());
            return Optional.empty();
        }
        job.markRunning();
        return Optional.of(new ClaimedJob(job.getId(), job.getType(), job.getPayload(), job.getAttempts()));
    }

    @Transactional
    public void complete(UUID jobId, Map<String, Object> result) {
        repo.findById(jobId).orElseThrow(() -> new JobNotFoundException(jobId)).markSucceeded(result);
    }
   @Transactional
    public JobStatus fail(UUID jobId, String error) {
        Job job = repo.findById(jobId).orElseThrow(() -> new JobNotFoundException(jobId));
        job.markFailed(error.length() > MAX_ERROR_LENGTH ? error.substring(0, MAX_ERROR_LENGTH) : error);

        if (job.getStatus() == JobStatus.RETRYING) {
            outbox.save(new OutboxEvent(job.getId(), retryPolicy.routingKeyFor(job.getAttempts())));
        } else if (job.getStatus() == JobStatus.DEAD) {
            outbox.save(new OutboxEvent(job.getId(), RabbitConfig.DEAD_ROUTING_KEY));
        }
        return job.getStatus();
    }
}
