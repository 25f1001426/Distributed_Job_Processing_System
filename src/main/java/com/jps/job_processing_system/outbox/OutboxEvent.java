package com.jps.job_processing_system.outbox;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_events")
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private UUID jobId;

    @Column(nullable = false)
    private String routingKey;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant publishedAt;

    protected OutboxEvent() {}

    public OutboxEvent(UUID jobId, String routingKey) {
        this.jobId = jobId;
        this.routingKey = routingKey;
        this.createdAt = Instant.now();
    }

    public void markPublished(Instant when) { this.publishedAt = when; }

    public Long getId() { return id; }
    public UUID getJobId() { return jobId; }
    public String getRoutingKey() { return routingKey; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getPublishedAt() { return publishedAt; }
}
