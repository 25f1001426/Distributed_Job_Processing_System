package com.jps.job_processing_system.messaging;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RetryPolicyTest {

    private final RetryPolicy policy = new RetryPolicy(new RetryProperties(
            List.of(Duration.ofSeconds(5), Duration.ofSeconds(15), Duration.ofSeconds(60))));

    @Test
    void usesTierMatchingTheAttemptNumber() {
        assertThat(policy.routingKeyFor(1)).isEqualTo("jobs.retry.1");
        assertThat(policy.routingKeyFor(2)).isEqualTo("jobs.retry.2");
        assertThat(policy.delayFor(3)).isEqualTo(Duration.ofSeconds(60));
    }

    @Test
    void reusesLastTierWhenAttemptsExceedTiers() {
        assertThat(policy.routingKeyFor(9)).isEqualTo("jobs.retry.3");
        assertThat(policy.delayFor(9)).isEqualTo(Duration.ofSeconds(60));
    }
}