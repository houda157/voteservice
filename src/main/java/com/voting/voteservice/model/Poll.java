package com.voting.voteservice.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
/*
change name of the table from Poll to polls
 */
@Table(name = "polls")
public class Poll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String question;

    @Column(nullable = false)
    private String options; // comma-separated: "Java,Python,JavaScript"

    @Column(nullable = false)
    private Long creatorId;

    private LocalDateTime createdAt;
    private LocalDateTime closesAt;

    @Version
    private Integer version;
    // Utilisé pour le "optimistic locking"
    // Permet d’éviter les conflits quand plusieurs utilisateurs modifient la même donnée en même temps
    // Spring/JPA augmente automatiquement cette valeur à chaque mise à jour

    @PrePersist
    protected void onCreate() {

        // Cette méthode est exécutée automatiquement AVANT l’insertion en base de données

        this.createdAt = LocalDateTime.now();

        // On enregistre la date et l’heure actuelles
        // Cela permet de savoir quand l’objet a été créé
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getOptions() { return options; }
    public void setOptions(String options) { this.options = options; }
    public Long getCreatorId() { return creatorId; }
    public void setCreatorId(Long creatorId) { this.creatorId = creatorId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getClosesAt() { return closesAt; }
    public void setClosesAt(LocalDateTime closesAt) { this.closesAt = closesAt; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
}
