package com.calma.workspace.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;
import java.time.LocalTime;

/**
 * Règles de réservation du centre, modifiables dans application.properties.
 *
 * @param heureOuverture     ouverture du centre (début d'une réservation à la journée)
 * @param heureFermeture     fermeture du centre (fin d'une réservation à la journée)
 * @param dureeMin           durée minimale d'une réservation à l'heure
 * @param dureeMax           durée maximale d'une réservation à l'heure
 * @param battement          temps libre obligatoire entre deux réservations d'une même salle
 * @param pas                granularité des horaires (ex. 30 min : 10:00, 10:30...)
 * @param delaiModification  une réservation est modifiable / annulable jusqu'à ce délai avant son début
 */
@ConfigurationProperties(prefix = "calma.reservation")
public record ReservationProperties(
        @DefaultValue("08:00") LocalTime heureOuverture,
        @DefaultValue("22:00") LocalTime heureFermeture,
        @DefaultValue("1h") Duration dureeMin,
        @DefaultValue("8h") Duration dureeMax,
        @DefaultValue("15m") Duration battement,
        @DefaultValue("30m") Duration pas,
        @DefaultValue("2h") Duration delaiModification
) {
}
