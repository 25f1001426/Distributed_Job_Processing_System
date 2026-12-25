package com.jps.job_processing_system.worker;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class JobHandlerRegistry {
    private final Map<String, JobHandler> handlers;

    public JobHandlerRegistry(List<JobHandler> all) {
        this.handlers = all.stream().collect(Collectors.toMap(JobHandler::type, Function.identity()));
    }
    public JobHandler get(String type) {
        JobHandler h = handlers.get(type);
        if (h == null) {
            throw new IllegalArgumentException("No handler registered for job type: " + type);
        }
        return h;
    }
}
