package com.jps.job_processing_system.worker;

import java.util.Map;
public interface JobHandler {
    String type();
    Map<String, Object> handle(Map<String, Object> payload) throws Exception;
}