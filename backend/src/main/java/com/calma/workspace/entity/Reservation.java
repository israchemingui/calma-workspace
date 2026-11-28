package com.calma.workspace.entity;

import com.calma.workspace.entity.enums.ModeReservation;
import com.calma.workspace.entity.enums.NatureReservation;
import com.calma.workspace.entity.enums.StatutReservation;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Réservation d'une salle par un client sur un créneau [debut, fin[ (US3.2, US3.3).
 * Seules les réservations CONFIRMEE occupent la salle.
 */
@Entity
@Table(name = "reservations", indexes = {
        @Index(name = "idx_reservation_salle_debut", columnList = "salle_id, debut"),
        @Index(name = "idx_reservation_client", columnList = "client_id")
})
@Getter
@Setter
@NoArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "salle_id", nullable = false)
    private Salle salle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NatureReservation nature;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ModeReservation mode;

    @Column(nullable = false)
    private LocalDateTime debut;

    @Column(nullable = false)
    private LocalDateTime fin;

    @Column(name = "nombre_personnes", nullable = false)
    private int nombrePersonnes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatutReservation statut = StatutReservation.CONFIRMEE;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @Column(name = "date_annulation")
    private LocalDateTime dateAnnulation;

    public Reservation(Client client, Salle salle, NatureReservation nature, ModeReservation mode,
                       LocalDateTime debut, LocalDateTime fin, int nombrePersonnes) {
        this.client = client;
        this.salle = salle;
        this.nature = nature;
        this.mode = mode;
        this.debut = debut;
        this.fin = fin;
        this.nombrePersonnes = nombrePersonnes;
    }

    public void annuler(LocalDateTime maintenant) {
        this.statut = StatutReservation.ANNULEE;
        this.dateAnnulation = maintenant;
    }

    @PrePersist
    protected void onCreate() {
        this.dateCreation = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.dateModification = LocalDateTime.now();
    }
}
