package com.calma.workspace.dto;

import com.calma.workspace.entity.Client;
import com.calma.workspace.entity.Paiement;
import com.calma.workspace.entity.Reservation;
import com.calma.workspace.entity.enums.ModePaiement;
import com.calma.workspace.entity.enums.ModeReservation;
import com.calma.workspace.entity.enums.NatureReservation;
import com.calma.workspace.entity.enums.StatutReservation;
import com.calma.workspace.entity.enums.TypeSalle;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Réservation vue par le personnel du centre (planning US5.1, encaissement US4.2) :
 * avec les coordonnées du client et l'état du paiement.
 */
public record ReservationCentreResponse(
        Long id,
        Long salleId,
        String salleNom,
        TypeSalle typeSalle,
        Long clientId,
        String clientNom,
        String clientEmail,
        String clientTelephone,
        NatureReservation nature,
        ModeReservation mode,
        LocalDateTime debut,
        LocalDateTime fin,
        int nombrePersonnes,
        StatutReservation statut,
        Boolean present,
        BigDecimal montant,
        PaiementResume paiement
) {
    /** null si la réservation n'est pas encore payée. */
    public record PaiementResume(Long id, String numeroRecu, LocalDateTime datePaiement, ModePaiement modePaiement) {
        static PaiementResume from(Paiement p) {
            return p == null ? null : new PaiementResume(p.getId(), p.getNumeroRecu(), p.getDatePaiement(),
                    p.getModePaiement());
        }
    }

    public static ReservationCentreResponse from(Reservation r, Paiement paiement) {
        Client c = r.getClient();
        return new ReservationCentreResponse(r.getId(), r.getSalle().getId(), r.getSalle().getNom(),
                r.getSalle().getType(), c.getId(), c.getPrenom() + " " + c.getNom(), c.getEmail(),
                c.getTelephone(), r.getNature(), r.getMode(), r.getDebut(), r.getFin(), r.getNombrePersonnes(),
                r.getStatut(), r.getPresent(), r.getMontant(), PaiementResume.from(paiement));
    }
}
