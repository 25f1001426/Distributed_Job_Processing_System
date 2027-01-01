package com.jps.job_processing_system.deadlletter;o

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface DeadLetterRepository extends JpaRepository<DeadLetter, Long> {

    @Modifying
    @Query("UPDATE DeadLetter d SET d.replayedAt = :now WHERE d.jobId = :jobId AND d.replayedAt IS NULL")
    int markReplayed(@Param("jobId") UUID jobId, @Param("now") Instant now);
}