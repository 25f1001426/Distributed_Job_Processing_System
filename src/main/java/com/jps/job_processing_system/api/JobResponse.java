package com.jps.job_processing_system.api;
import com.jps.job_processing_system.job.Job;
import com.jps.job_processing_system.job.JobStatus;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record JobResponse(
        UUID id,
        String type,
        JobStatus status,
        int attempts,
        int maxAttempts,
        Map<String, Object> payload,
        Map<String, Object> result,
        String lastError,
        Instant createdAt,
        Instant updatedAt,
        Instant startedAt,
        Instant completedAt
) {
    public static JobResponse from(Job j) {
        return new JobResponse(j.getId(), j.getType(), j.getStatus(), j.getAttempts(),j.getMaxAttempts(), j.getPayload()
        , j.getResult(), j.getLastError(),j.getCreatedAt(), j.getUpdatedAt(), j.getStartedAt(), j.getCompletedAt());
    }
}