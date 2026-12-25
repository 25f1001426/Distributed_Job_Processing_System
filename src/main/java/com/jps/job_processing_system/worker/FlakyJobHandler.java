package com.jps.job_processing_system.worker;
import com.jps.job_processing_system.worker.JobHandler;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class FlakyJobHandler implements JobHandler {
    @Override
    public String type() { return "FLAKY"; }
    @Override
    public Map<String, Object> handle(Map<String, Object> payload) {
        double failRate = ((Number) payload.getOrDefault("failRate", 0.5)).doubleValue();
        if (ThreadLocalRandom.current().nextDouble() < failRate) {
            throw new IllegalStateException("Flaky failure (failRate=" + failRate + ")");
        }
        return Map.of("ok", true);
    }
}

// Fails randomly