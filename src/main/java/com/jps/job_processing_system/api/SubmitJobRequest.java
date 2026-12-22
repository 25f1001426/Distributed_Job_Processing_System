package com.jps.job_processing_system.api;
import java.util.Map;
import jakarta.validation.constraints.*;

public record SubmitJobRequest(
    @NotBlank @Size(max=100) String type,
    @NotNull Map<String, Object>payload,
    @Min(1) @Max(10) Integer maxAttempts
){
    
}
    

