package com.jps.job_processing_system.job;
import java.util.Map;
import java.util.UUID;

public record ClaimedJob(UUID id, String type, Map<String, Object> payload, int attempt) {
    
}   

