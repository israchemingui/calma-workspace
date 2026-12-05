package com.calma.workspace.dto;

import com.calma.workspace.entity.Client;
import com.calma.workspace.entity.Paiement;
import com.calma.workspace.entity.Reservation;
import com.calma.workspace.entity.enums.ModePaiement;
import com.calma.workspace.entity.enums.ModeReservation;
import com.calma.workspace.entity.enums.NatureReservation;
import com.calma.workspace.entity.enums.TypeSalle;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** US4.2 : reçu de paiement, avec tout ce qui doit figurer sur le document remis au client. */
public record RecuResponse(
        Long paiementId,
        String numeroRecu,
        LocalDateTime datePaiement,
        BigDecimal montant,
        ModePaiement modePaiement,
        String agent,
        Long reservationId,
        String clientNom,
        String clientEmail,
        String salleNom,
        TypeSalle typeSalle,
        NatureReservation nature,
        ModeReservation mode,
        LocalDateTime debut,
        LocalDateTime fin,
        int nombrePersonnes
) {
    public static RecuResponse from(Paiement p) {
        Reservation r = p.getReservation();
        Client c = r.getClient();
        return new RecuResponse(p.getId(), p.getNumeroRecu(), p.getDatePaiement(), p.getMontant(),
                p.getModePaiement(), p.getAgent().getPrenom() + " " + p.getAgent().getNom(),
                r.getId(), c.getPrenom() + " " + c.getNom(), c.getEmail(),
                r.getSalle().getNom(), r.getSalle().getType(), r.getNature(), r.getMode(),
                r.getDebut(), r.getFin(), r.getNombrePersonnes());
    }
}
