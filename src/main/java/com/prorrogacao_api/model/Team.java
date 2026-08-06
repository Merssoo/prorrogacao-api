package com.prorrogacao_api.model;

import com.prorrogacao_api.model.enums.CrestShape;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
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
@Table(name = "teams")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_teams")
    @SequenceGenerator(name = "seq_teams", sequenceName = "seq_teams", allocationSize = 1)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "crest_url", length = 500)
    private String crestUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "crest_shape", length = 20)
    private CrestShape crestShape;

    @Column(name = "foundation_date")
    private LocalDate foundationDate;

    @Column(length = 100)
    private String city;

    @Column(length = 280)
    private String description;

    @Column(name = "home_field", length = 150)
    private String homeField;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
