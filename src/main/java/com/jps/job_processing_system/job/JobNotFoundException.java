package com.jps.job_processing_system.job;
import java.util.UUID;
public class JobNotFoundException extends RuntimeException {
    public JobNotFoundException(UUID jobId) {
        super("Job not found with ID: " + jobId);
    }
}
