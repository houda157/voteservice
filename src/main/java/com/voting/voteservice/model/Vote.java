package com.voting.voteservice.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
/*
    change name of the table from Vote to votes in the database
    add unique constraint to (userId,pollId) because every user must make a unique vote
 */
@Table(
    name = "votes",
    uniqueConstraints = @UniqueConstraint(columnNames = {"userId", "pollId"})
)
public class Vote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long pollId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String selectedOption;

    private LocalDateTime votedAt;

    @PrePersist
    protected void onCreate() {
        this.votedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPollId() { return pollId; }
    public void setPollId(Long pollId) { this.pollId = pollId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getSelectedOption() { return selectedOption; }
    public void setSelectedOption(String selectedOption) { this.selectedOption = selectedOption; }
    public LocalDateTime getVotedAt() { return votedAt; }
    public void setVotedAt(LocalDateTime votedAt) { this.votedAt = votedAt; }
}
