package com.jps.job_processing_system.api;
import com.jps.job_processing_system.job.JobService;
import com.jps.job_processing_system.job.JobStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/jobs")
public class JobController {

    private final JobService service;

    public JobController(JobService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<JobResponse> submit(
            @Valid @RequestBody SubmitJobRequest req,
            @RequestHeader(name = "Idempotency-Key", required = false)
            @Size(max = 255) String idempotencyKey) {

        var result = service.submit(req.type(), req.payload(), req.maxAttempts(), idempotencyKey);
        JobResponse body = JobResponse.from(result.job());
        URI location = URI.create("/jobs/" + body.id());

        return result.created()? ResponseEntity.accepted().location(location).body(body):
        ResponseEntity.ok().location(location).body(body);
    }

    @GetMapping("/{id}")
    public JobResponse get(@PathVariable UUID id) {
        return JobResponse.from(service.get(id));
    }

    @GetMapping
    public PageResponse<JobResponse> list(
            @RequestParam(required = false) JobStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {

        return PageResponse.from(service.list(status, page, size), JobResponse::from);
    }
}
