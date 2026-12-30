package com.jps.job_processing_system.deadlletter;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "dead_letters")
public class DeadLetter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private UUID jobId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeadLetterSource source;

    private String reason;
    private String body;
    private Integer attempts;
    private String messageId;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant replayedAt;

    protected DeadLetter() {}

    public DeadLetter(UUID jobId, DeadLetterSource source, String reason,
                      String body, Integer attempts, String messageId) {
        this.jobId = jobId;
        this.source = source;
        this.reason = reason;
        this.body = body;
        this.attempts = attempts;
        this.messageId = messageId;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public UUID getJobId() { return jobId; }
    public DeadLetterSource getSource() { return source; }
    public String getReason() { return reason; }
    public String getBody() { return body; }
    public Integer getAttempts() { return attempts; }
    public String getMessageId() { return messageId; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getReplayedAt() { return replayedAt; }
}
