package com.calma.workspace.repository;

import com.calma.workspace.entity.Reservation;
import com.calma.workspace.entity.enums.StatutReservation;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Deux créneaux [d1, f1[ et [d2, f2[ se chevauchent si d1 < f2 et f1 > d2.
 * Le temps de battement est appliqué par l'appelant en élargissant le créneau recherché.
 */
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("""
            select count(r) from Reservation r
            where r.salle.id = :salleId and r.statut = :statut and r.id <> :exclureId
              and r.debut < :fin and r.fin > :debut""")
    long compterConflitsSalle(@Param("salleId") Long salleId,
                              @Param("statut") StatutReservation statut,
                              @Param("debut") LocalDateTime debut,
                              @Param("fin") LocalDateTime fin,
                              @Param("exclureId") Long exclureId);

    @Query("""
            select count(r) from Reservation r
            where r.client.id = :clientId and r.statut = :statut and r.id <> :exclureId
              and r.debut < :fin and r.fin > :debut""")
    long compterConflitsClient(@Param("clientId") Long clientId,
                               @Param("statut") StatutReservation statut,
                               @Param("debut") LocalDateTime debut,
                               @Param("fin") LocalDateTime fin,
                               @Param("exclureId") Long exclureId);

    /** Identifiants des salles occupées sur un créneau (US3.1). */
    @Query("""
            select distinct r.salle.id from Reservation r
            where r.statut = :statut and r.debut < :fin and r.fin > :debut""")
    List<Long> findSallesOccupees(@Param("statut") StatutReservation statut,
                                  @Param("debut") LocalDateTime debut,
                                  @Param("fin") LocalDateTime fin);

    /** Réservations d'une salle sur une période, triées (planning de la salle). */
    @Query("""
            select r from Reservation r
            where r.salle.id = :salleId and r.statut = :statut
              and r.debut < :fin and r.fin > :debut
            order by r.debut""")
    List<Reservation> findOccupationsSalle(@Param("salleId") Long salleId,
                                           @Param("statut") StatutReservation statut,
                                           @Param("debut") LocalDateTime debut,
                                           @Param("fin") LocalDateTime fin);

    @EntityGraph(attributePaths = "salle")
    List<Reservation> findByClientIdOrderByDebutDesc(Long clientId);

    @EntityGraph(attributePaths = "salle")
    Optional<Reservation> findByIdAndClientId(Long id, Long clientId);

    List<Reservation> findBySalleIdAndStatutAndFinAfter(Long salleId, StatutReservation statut,
                                                        LocalDateTime apres);

    boolean existsBySalleId(Long salleId);
}
