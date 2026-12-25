package com.jps.job_processing_system.worker;
import com.jps.job_processing_system.worker.JobHandler;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class EmailJobHandler implements JobHandler {

    @Override
    public String type() {
        return "EMAIL";
    }

    @Override
    public Map<String, Object> handle(Map<String, Object> payload) throws Exception {
        long delayMs = ((Number) payload.getOrDefault("delayMs", 100)).longValue();
        Thread.sleep(delayMs);
        return Map.of("sent", true, "to", payload.getOrDefault("to", "unknown"));
    }
}
