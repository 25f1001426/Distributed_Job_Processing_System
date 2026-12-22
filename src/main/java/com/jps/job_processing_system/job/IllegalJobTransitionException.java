package com.jps.job_processing_system.job;

public class IllegalJobTransitionException extends RuntimeException {
    public IllegalJobTransitionException(JobStatus from, JobStatus to) {
        super("Illegal job transition: " + from + " -> " + to);
    }
}
