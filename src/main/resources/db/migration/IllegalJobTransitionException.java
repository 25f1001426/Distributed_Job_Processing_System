package com.jps.jobprocessor.job;

public class IllegalJobTransitionException {
    public IllegalJobTransitionException(JobStatus from, JobStatus to) {
        super(String.format("Illegal transition from %s to %s", from, to));
    }
}
