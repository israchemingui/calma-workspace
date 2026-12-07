package com.calma.workspace.controller;

import com.calma.workspace.entity.Abonnement;
import com.calma.workspace.entity.Notification;
import com.calma.workspace.exception.RegleMetierException;
import com.calma.workspace.repository.AbonnementRepository;
import com.calma.workspace.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/abonnements")
@RequiredArgsConstructor
public class AbonnementController {

    private final AbonnementRepository abonnementRepository;
    private final NotificationRepository notificationRepository;

    @GetMapping("/mon-abonnement")
    public Optional<Abonnement> monAbonnement(@AuthenticationPrincipal Jwt jwt) {
        return abonnementRepository.findFirstByClientEmailAndActifTrueOrderByDateFinDesc(jwt.getSubject());
    }

    @GetMapping("/historique")
    public List<Abonnement> historique(@AuthenticationPrincipal Jwt jwt) {
        return abonnementRepository.findByClientEmailOrderByDateDebutDesc(jwt.getSubject());
    }

    @PostMapping("/souscrire")
    @ResponseStatus(HttpStatus.CREATED)
    public Abonnement souscrire(@AuthenticationPrincipal Jwt jwt) {
        if (abonnementRepository.findFirstByClientEmailAndActifTrueOrderByDateFinDesc(jwt.getSubject()).isPresent()) {
            throw new RegleMetierException("Vous avez déjà un abonnement actif.");
        }
        LocalDate debut = LocalDate.now();
        LocalDate fin = debut.plusMonths(1);
        Abonnement abo = abonnementRepository.save(new Abonnement(jwt.getSubject(), debut, fin));
        notificationRepository.save(new Notification(jwt.getSubject(),
                "Votre abonnement mensuel est actif jusqu'au " + fin + "."));
        return abo;
    }

    @PatchMapping("/renouveler")
    public Abonnement renouveler(@AuthenticationPrincipal Jwt jwt) {
        LocalDate debut = abonnementRepository.findFirstByClientEmailAndActifTrueOrderByDateFinDesc(jwt.getSubject())
                .map(Abonnement::getDateFin)
                .orElseGet(LocalDate::now);
        LocalDate fin = debut.plusMonths(1);
        Abonnement saved = abonnementRepository.save(new Abonnement(jwt.getSubject(), debut, fin));
        notificationRepository.save(new Notification(jwt.getSubject(),
                "Votre abonnement mensuel a été renouvelé du " + debut + " au " + fin + "."));
        return saved;
    }

    @DeleteMapping("/resilier")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resilier(@AuthenticationPrincipal Jwt jwt) {
        abonnementRepository.findFirstByClientEmailAndActifTrueOrderByDateFinDesc(jwt.getSubject())
                .ifPresent(abo -> {
                    abo.setStatut("RESILIATION_PROGRAMMEE");
                    abonnementRepository.save(abo);
                    notificationRepository.save(new Notification(jwt.getSubject(),
                            "Résiliation programmée : votre abonnement reste actif jusqu'au " + abo.getDateFin() + "."));
                });
    }
}
