package com.jps.job_processing_system.job;

import org.junit.jupiter.api.Test;

import com.jps.job_processing_system.job.IllegalJobTransitionException;
import com.jps.job_processing_system.job.Job;
import com.jps.job_processing_system.job.JobStatus;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class JobTest {

    private Job newJob(int maxAttempts) {
        return new Job("EMAIL", Map.of("to", "a@b.com"), maxAttempts, null);
    }

    @Test
    void happyPath() {
        Job job = newJob(3);
        job.markRunning();
        job.markSucceeded(Map.of("ok", true));
        assertThat(job.getStatus()).isEqualTo(JobStatus.SUCCEEDED);
        assertThat(job.getAttempts()).isEqualTo(1);
    }

    @Test
    void failureWithAttemptsLeftGoesToRetrying() {
        Job job = newJob(3);
        job.markRunning();
        job.markFailed("timeout");
        assertThat(job.getStatus()).isEqualTo(JobStatus.RETRYING);
    }

    @Test
    void failureWithNoAttemptsLeftGoesToDead() {
        Job job = newJob(1);
        job.markRunning();
        job.markFailed("boom");
        assertThat(job.getStatus()).isEqualTo(JobStatus.DEAD);
    }

    @Test
    void deadJobCanBeReplayed() {
        Job job = newJob(1);
        job.markRunning();
        job.markFailed("boom");
        job.requeue();
        assertThat(job.getStatus()).isEqualTo(JobStatus.QUEUED);
        assertThat(job.getAttempts()).isZero();
    }

    @Test
    void illegalTransitionIsRejected() {
        Job job = newJob(3);
        assertThatThrownBy(() -> job.markSucceeded(Map.of()))
                .isInstanceOf(IllegalJobTransitionException.class);
    }
}