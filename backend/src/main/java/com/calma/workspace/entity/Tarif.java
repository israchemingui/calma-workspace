package com.calma.workspace.entity;

import com.calma.workspace.entity.enums.TypeSalle;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Tarif d'un type de salle, défini par le gérant (US4.1).
 * Montants en dinars tunisiens (3 décimales : millimes).
 */
@Entity
@Table(name = "tarifs",
       uniqueConstraints = @UniqueConstraint(name = "uk_tarif_type_salle", columnNames = "type_salle"))
@Getter
@Setter
@NoArgsConstructor
public class Tarif {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_salle", nullable = false, length = 30)
    private TypeSalle typeSalle;

    @Column(name = "tarif_horaire", nullable = false, precision = 10, scale = 3)
    private BigDecimal tarifHoraire;

    @Column(name = "tarif_journalier", nullable = false, precision = 10, scale = 3)
    private BigDecimal tarifJournalier;

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    public Tarif(TypeSalle typeSalle, BigDecimal tarifHoraire, BigDecimal tarifJournalier) {
        this.typeSalle = typeSalle;
        this.tarifHoraire = tarifHoraire;
        this.tarifJournalier = tarifJournalier;
    }

    @PrePersist
    @PreUpdate
    protected void horodater() {
        this.dateModification = LocalDateTime.now();
    }
}
