package com.prorrogacao_api.model;

import com.prorrogacao_api.model.enums.DominantFoot;
import com.prorrogacao_api.model.enums.Position;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_profiles")
    @SequenceGenerator(name = "seq_profiles", sequenceName = "seq_profiles", allocationSize = 1)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false, length = 50)
    private String nickname;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Position position;

    @Enumerated(EnumType.STRING)
    @Column(name = "secondary_position", length = 20)
    private Position secondaryPosition;

    @Enumerated(EnumType.STRING)
    @Column(name = "dominant_foot", nullable = false, length = 20)
    private DominantFoot dominantFoot;

    @Column(name = "photo_url", length = 500)
    private String photoUrl;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "preferred_jersey_number")
    private Integer preferredJerseyNumber;

    @Column(name = "attack_rating")
    private Integer attackRating;

    @Column(name = "defense_rating")
    private Integer defenseRating;

    @Column(name = "physical_rating")
    private Integer physicalRating;

    @Column(name = "skill_rating")
    private Integer skillRating;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
