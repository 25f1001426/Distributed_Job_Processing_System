package com.jps.job_processing_system.job;

import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jps.job_processing_system.outbox.OutboxEventRepository;
import com.jps.job_processing_system.messaging.RabbitConfig;
import com.jps.job_processing_system.outbox.OutboxEvent;

@Service
public class JobService {
    private static final int DEFAULT_MAX_ATTEMPTS = 5;
    private final JobRepository repo;
    private final OutboxEventRepository outbox;

    public JobService(JobRepository repo, OutboxEventRepository outbox) {
        this.repo = repo;
        this.outbox = outbox;
    }
    public record SubmitResult(Job job, boolean created){

    }

    @Transactional
    public SubmitResult submit(String type, Map<String, Object> payload, Integer maxAttempts, String idempotencyKey){
        if(idempotencyKey != null){
            var existing = repo.findByIdempotencyKey(idempotencyKey);
            if(existing.isPresent()){
                return new SubmitResult(existing.get(), false);
            }
        }
        Job job = new Job(type, payload, maxAttempts != null ? maxAttempts : DEFAULT_MAX_ATTEMPTS, idempotencyKey);
        repo.saveAndFlush(job);
        outbox.save(new OutboxEvent(job.getId(), RabbitConfig.JOBS_ROUTING_KEY));
        return new SubmitResult(job, true);
    }
    @Transactional(readOnly = true)
    public Job get(UUID id){
        return repo.findById(id).orElseThrow(() -> new JobNotFoundException(id));
    }
    @Transactional(readOnly = true)
    public Page<Job>list(JobStatus status,int page, int size){
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return status == null ? repo.findAll(pageable) : repo.findByStatus(status, pageable);
    }
}