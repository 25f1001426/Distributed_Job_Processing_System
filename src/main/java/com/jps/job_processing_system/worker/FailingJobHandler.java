package com.jps.job_processing_system.worker;
import com.jps.job_processing_system.worker.JobHandler;
import org.springframework.stereotype.Component;
import java.util.Map;
@Component
public class FailingJobHandler implements JobHandler {

    @Override
    public String type() { return "FAIL"; }

    @Override
    public Map<String, Object> handle(Map<String, Object> payload) {
        throw new IllegalStateException("Simulated failure");
    }
}
// Always fails,just for testing 