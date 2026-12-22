package com.jps.job_processing_system.job;

import java.util.Set;

public enum JobStatus {
    QUEUED, RUNNING, RETRYING, SUCCEEDED, DEAD;

    public Set<JobStatus> allowedNext() {
        return switch (this) {
            case QUEUED    -> Set.of(RUNNING);
            case RUNNING   -> Set.of(SUCCEEDED, RETRYING, DEAD);
            case RETRYING  -> Set.of(RUNNING);
            case DEAD      -> Set.of(QUEUED);
            case SUCCEEDED -> Set.of();
        };
    }

    public boolean canTransitionTo(JobStatus next) {
        return allowedNext().contains(next);
    }
}