package com.jps.job_processing_system.messaging;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Component
public class RetryPolicy {

    private final List<Duration> delays;

    public RetryPolicy(RetryProperties props) {
        this.delays = props.delays();
    }

    /** Routing key of the delay queue to use after the given number of failed attempts. */
    public String routingKeyFor(int attemptsMade) {
        int tier = Math.min(Math.max(attemptsMade, 1), delays.size());
        return RabbitConfig.retryQueueName(tier);
    }

    public Duration delayFor(int attemptsMade) {
        return delays.get(Math.min(Math.max(attemptsMade, 1), delays.size()) - 1);
    }
}
