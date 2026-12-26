package com.jps.job_processing_system.messaging;
import org.springframework.boot.context.properties.ConfigurationProperties;
import java.time.Duration;
import java.util.List;

@ConfigurationProperties(prefix = "app.retry")
public record RetryProperties(List<Duration> delays) {
    public RetryProperties {
        if (delays == null || delays.isEmpty()) {
            throw new IllegalArgumentException("app.retry.delays must contain at least one delay");
        }
    }
}
