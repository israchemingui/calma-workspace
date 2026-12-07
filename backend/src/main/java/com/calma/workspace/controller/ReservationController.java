package com.calma.workspace.controller;

import com.calma.workspace.dto.ReservationRequest;
import com.calma.workspace.dto.ReservationResponse;
import com.calma.workspace.entity.enums.StatutReservation;
import com.calma.workspace.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Réservé aux clients (voir SecurityConfig). */
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    /** US3.2 : réserver une salle. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse reserver(@Valid @RequestBody ReservationRequest req,
                                        @AuthenticationPrincipal Jwt jwt) {
        return reservationService.reserver(req, jwt.getSubject());
    }

    /** US3.3 : consulter son historique. */
    @GetMapping("/mes-reservations")
    public List<ReservationResponse> historique(@RequestParam(required = false) StatutReservation statut,
                                                @AuthenticationPrincipal Jwt jwt) {
        return reservationService.historique(jwt.getSubject(), statut);
    }

    @GetMapping("/{id}")
    public ReservationResponse detail(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return reservationService.detail(id, jwt.getSubject());
    }

    /** US3.3 : modifier sa réservation. */
    @PutMapping("/{id}")
    public ReservationResponse modifier(@PathVariable Long id, @Valid @RequestBody ReservationRequest req,
                                        @AuthenticationPrincipal Jwt jwt) {
        return reservationService.modifier(id, req, jwt.getSubject());
    }

    /** Extension facultative : annuler sa réservation. */
    @PatchMapping("/{id}/annulation")
    public ReservationResponse annuler(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return reservationService.annuler(id, jwt.getSubject());
    }

    /** Extension facultative : suivi des présences par l'agent de suivi ou le gérant. */
    @PatchMapping("/{id}/presence")
    public ReservationResponse marquerPresence(@PathVariable Long id, @RequestParam boolean present) {
        return reservationService.marquerPresence(id, present);
    }
}
