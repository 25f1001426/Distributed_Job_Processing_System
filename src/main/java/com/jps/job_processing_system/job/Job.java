package com.jps.job_processing_system.job;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "jobs")
public class Job {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String type;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobStatus status;

    private int attempts;
    private int maxAttempts;
    private String idempotencyKey;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> result;

    private String lastError;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant startedAt;
    private Instant completedAt;

    @Version
    private Long version;

    protected Job() {}

    public Job(String type, Map<String, Object> payload, int maxAttempts, String idempotencyKey) {
        this.id = UUID.randomUUID();
        this.type = type;
        this.payload = payload;
        this.maxAttempts = maxAttempts;
        this.idempotencyKey = idempotencyKey;
        this.status = JobStatus.QUEUED;
    }

    public void markRunning() {
        transitionTo(JobStatus.RUNNING);
        attempts++;
        startedAt = Instant.now();
    }

    public void markSucceeded(Map<String, Object> result) {
        transitionTo(JobStatus.SUCCEEDED);
        this.result = result;
        this.lastError = null;
        this.completedAt = Instant.now();
    }
    public void markFailed(String error) {
        this.lastError = error;
        if (attempts >= maxAttempts) {
            transitionTo(JobStatus.DEAD);
            this.completedAt = Instant.now();
        } else {
            transitionTo(JobStatus.RETRYING);
        }
    }
    public void requeue() {
        transitionTo(JobStatus.QUEUED);
        this.attempts = 0;
        this.lastError = null;
        this.completedAt = null;
    }

    private void transitionTo(JobStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new IllegalJobTransitionException(status, next);
        }
        this.status = next;
    }

    @PrePersist
    void onCreate() {
        createdAt = updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
    public UUID getId() { return id; }
    public String getType(){
        return type; 
    }
    public Map<String, Object> getPayload() { 
        return payload; 
    }
    public JobStatus getStatus() { 
        return status; 
    }
    public int getAttempts() { 
        return attempts; 
    }
    public int getMaxAttempts() { 
        return maxAttempts; 
    }
    public String getIdempotencyKey() { 
        return idempotencyKey;
    }
    public Map<String, Object> getResult() { 
        return result; 
    }
    public String getLastError() { 
        return lastError; 
    }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getCompletedAt() { return completedAt; }
}