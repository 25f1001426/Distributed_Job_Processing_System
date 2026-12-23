package com.jps.job_processing_system.api;

import com.jps.job_processing_system.job.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(JobController.class)
class JobControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean JobService service;

    @Test
    void submitReturns202WithLocation() throws Exception {
        Job job = new Job("EMAIL", Map.of("to", "a@b.com"), 5, null);
        when(service.submit(any(), any(), any(), any()))
                .thenReturn(new JobService.SubmitResult(job, true));

        mvc.perform(post("/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"EMAIL","payload":{"to":"a@b.com"}}"""))
                .andExpect(status().isAccepted())
                .andExpect(header().string("Location", "/jobs/" + job.getId()))
                .andExpect(jsonPath("$.status").value("QUEUED"));
    }

    @Test
    void duplicateIdempotencyKeyReturns200() throws Exception {
        Job job = new Job("EMAIL", Map.of(), 5, "k1");
        when(service.submit(any(), any(), any(), eq("k1")))
                .thenReturn(new JobService.SubmitResult(job, false));

        mvc.perform(post("/jobs")
                        .header("Idempotency-Key", "k1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"EMAIL","payload":{}}"""))
                .andExpect(status().isOk());
    }

    @Test
    void blankTypeReturns400() throws Exception {
        mvc.perform(post("/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"","payload":{}}"""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownJobReturns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.get(id)).thenThrow(new JobNotFoundException(id));

        mvc.perform(get("/jobs/{id}", id))
                .andExpect(status().isNotFound());
    }
}