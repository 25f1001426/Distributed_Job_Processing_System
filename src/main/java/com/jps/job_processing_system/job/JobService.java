package com.jps.job_processing_system.job;

import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobService {
    private static final int DEFAULT_MAX_ATTEMPTS = 5;
    private final JobRepository repo;

    public JobService(JobRepository repo) {
        this.repo = repo;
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
        return new SubmitResult(repo.save(job), true);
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