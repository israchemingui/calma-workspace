package com.calma.workspace.service;

import com.calma.workspace.config.ReservationProperties;
import com.calma.workspace.dto.Creneau;
import com.calma.workspace.entity.Salle;
import com.calma.workspace.entity.enums.ModeReservation;
import com.calma.workspace.entity.enums.NatureReservation;
import com.calma.workspace.exception.RegleMetierException;
import org.springframework.stereotype.Component;

import java.time.*;
import java.time.temporal.ChronoUnit;

/**
 * Règles de gestion d'une réservation qui ne dépendent pas de la base de données :
 * horaires d'ouverture, durée min / max, granularité, pas de réservation dans le passé,
 * compatibilité salle / nature / nombre de personnes, capacité.
 */
@Component
public class ReglesReservation {

    private final ReservationProperties props;
    private final Clock clock;

    public ReglesReservation(ReservationProperties props, Clock clock) {
        this.props = props;
        this.clock = clock;
    }

    /** Calcule et valide le créneau demandé. */
    public Creneau calculerCreneau(ModeReservation mode, LocalDate date, LocalTime heureDebut, LocalTime heureFin) {
        if (date == null) {
            throw new RegleMetierException("La date est obligatoire");
        }
        LocalTime debut;
        LocalTime fin;
        if (mode == ModeReservation.JOURNEE) {
            debut = props.heureOuverture();
            fin = props.heureFermeture();
        } else {
            if (heureDebut == null || heureFin == null) {
                throw new RegleMetierException(
                        "heureDebut et heureFin sont obligatoires pour une réservation à l'heure");
            }
            debut = heureDebut;
            fin = heureFin;
            if (!fin.isAfter(debut)) {
                throw new RegleMetierException("L'heure de fin doit être après l'heure de début");
            }
            if (debut.isBefore(props.heureOuverture()) || fin.isAfter(props.heureFermeture())) {
                throw new RegleMetierException("Le centre est ouvert de %s à %s"
                        .formatted(props.heureOuverture(), props.heureFermeture()));
            }
            if (!estAligne(debut) || !estAligne(fin)) {
                throw new RegleMetierException("Les horaires doivent être des multiples de %d minutes (ex. 10:00, 10:30)"
                        .formatted(props.pas().toMinutes()));
            }
            Duration duree = Duration.between(debut, fin);
            if (duree.compareTo(props.dureeMin()) < 0) {
                throw new RegleMetierException("La durée minimale d'une réservation est de %d minutes"
                        .formatted(props.dureeMin().toMinutes()));
            }
            if (duree.compareTo(props.dureeMax()) > 0) {
                throw new RegleMetierException(("La durée maximale d'une réservation à l'heure est de %d heures ; "
                        + "choisissez une réservation à la journée").formatted(props.dureeMax().toHours()));
            }
        }
        Creneau creneau = new Creneau(date.atTime(debut), date.atTime(fin));
        if (!creneau.debut().isAfter(maintenant())) {
            throw new RegleMetierException("Impossible de réserver un créneau déjà commencé ou passé");
        }
        return creneau;
    }

    /** Vérifie que la salle peut accueillir cette réservation. */
    public void verifierCompatibilite(Salle salle, NatureReservation nature, int nombrePersonnes) {
        if (!salle.isActive()) {
            throw new RegleMetierException("La salle « %s » n'est pas disponible à la réservation"
                    .formatted(salle.getNom()));
        }
        if (!salle.getType().accepte(nature)) {
            throw new RegleMetierException("Une salle de type %s n'accepte pas les réservations de nature %s (acceptées : %s)"
                    .formatted(salle.getType(), nature, salle.getType().getNaturesAcceptees()));
        }
        if (nature.isIndividuelle() && nombrePersonnes != 1) {
            throw new RegleMetierException("Une réservation de nature %s est individuelle : 1 personne"
                    .formatted(nature));
        }
        if (!nature.isIndividuelle() && nombrePersonnes < 2) {
            throw new RegleMetierException("Une réservation de nature %s est collective : au moins 2 personnes"
                    .formatted(nature));
        }
        if (nombrePersonnes > salle.getCapacite()) {
            throw new RegleMetierException("La salle « %s » accueille au maximum %d personnes"
                    .formatted(salle.getNom(), salle.getCapacite()));
        }
    }

    /** Créneau élargi du temps de battement, à utiliser pour chercher les conflits. */
    public Creneau avecBattement(Creneau creneau) {
        return creneau.elargir(props.battement());
    }

    public LocalDateTime maintenant() {
        return LocalDateTime.now(clock);
    }

    /** Arrondit à l'horaire autorisé suivant (ex. 10:15 -> 10:30). */
    public LocalDateTime arrondirSup(LocalDateTime t) {
        LocalDateTime base = t.truncatedTo(ChronoUnit.MINUTES);
        if (base.isBefore(t)) {
            base = base.plusMinutes(1);
        }
        long reste = minutesDuJour(base) % props.pas().toMinutes();
        return reste == 0 ? base : base.plusMinutes(props.pas().toMinutes() - reste);
    }

    /** Arrondit à l'horaire autorisé précédent (ex. 09:45 -> 09:30). */
    public LocalDateTime arrondirInf(LocalDateTime t) {
        LocalDateTime base = t.truncatedTo(ChronoUnit.MINUTES);
        return base.minusMinutes(minutesDuJour(base) % props.pas().toMinutes());
    }

    private boolean estAligne(LocalTime t) {
        return t.getSecond() == 0 && t.getNano() == 0
                && (t.getHour() * 60L + t.getMinute()) % props.pas().toMinutes() == 0;
    }

    private static long minutesDuJour(LocalDateTime t) {
        return t.getHour() * 60L + t.getMinute();
    }

    public ReservationProperties props() {
        return props;
    }
}
