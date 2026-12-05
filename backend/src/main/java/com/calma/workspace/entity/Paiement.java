package com.calma.workspace.entity;

import com.calma.workspace.entity.enums.ModePaiement;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Paiement d'une réservation enregistré par un agent de paiement (US4.2).
 * Une réservation est payée en une seule fois : au plus un paiement par réservation.
 */
@Entity
@Table(name = "paiements",
       uniqueConstraints = @UniqueConstraint(name = "uk_paiement_reservation", columnNames = "reservation_id"),
       indexes = @Index(name = "idx_paiement_date", columnList = "date_paiement"))
@Getter
@Setter
@NoArgsConstructor
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode_paiement", nullable = false, length = 20)
    private ModePaiement modePaiement;

    @Column(name = "date_paiement", nullable = false, updatable = false)
    private LocalDateTime datePaiement;

    /** Agent (ou gérant) qui a encaissé. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agent_id", nullable = false)
    private Personnel agent;

    public Paiement(Reservation reservation, BigDecimal montant, ModePaiement modePaiement,
                    LocalDateTime datePaiement, Personnel agent) {
        this.reservation = reservation;
        this.montant = montant;
        this.modePaiement = modePaiement;
        this.datePaiement = datePaiement;
        this.agent = agent;
    }

    /** Numéro de reçu lisible, dérivé de l'identifiant : RC-2026-000042. */
    @Transient
    public String getNumeroRecu() {
        return "RC-%d-%06d".formatted(datePaiement.getYear(), id);
    }
}
