package com.calma.workspace.controller;

import com.calma.workspace.dto.JournalPaiementsResponse;
import com.calma.workspace.dto.PaiementRequest;
import com.calma.workspace.dto.RecuResponse;
import com.calma.workspace.dto.ReservationCentreResponse;
import com.calma.workspace.service.PaiementService;
import com.calma.workspace.service.PaiementService.FiltrePaiement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** US4.2 : agent de paiement (et gérant), voir SecurityConfig. */
@RestController
@RequestMapping("/api/paiements")
@RequiredArgsConstructor
public class PaiementController {

    private final PaiementService paiementService;

    /** Rechercher une réservation à encaisser. */
    @GetMapping("/reservations")
    public List<ReservationCentreResponse> rechercher(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "TOUTES") FiltrePaiement filtre) {
        return paiementService.rechercher(q, date, filtre);
    }

    /** Enregistrer le paiement d'une réservation ; renvoie le reçu. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecuResponse encaisser(@Valid @RequestBody PaiementRequest req, @AuthenticationPrincipal Jwt jwt) {
        return paiementService.encaisser(req, jwt.getSubject());
    }

    /** Journal des transactions d'une journée (aujourd'hui par défaut). */
    @GetMapping
    public JournalPaiementsResponse journal(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return paiementService.journal(date);
    }

    /** Réimprimer le reçu d'un paiement. */
    @GetMapping("/{id}/recu")
    public RecuResponse recu(@PathVariable Long id) {
        return paiementService.recu(id);
    }
}
