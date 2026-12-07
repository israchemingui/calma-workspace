package com.calma.workspace.repository;

import com.calma.workspace.entity.Reservation;
import com.calma.workspace.entity.enums.StatutReservation;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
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

    /** Verrouille la réservation pendant son encaissement : empêche un double paiement simultané. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Reservation r where r.id = :id")
    Optional<Reservation> findByIdForUpdate(@Param("id") Long id);

    /** Réservations créées avant le Sprint 3, dont le montant reste à calculer. */
    @EntityGraph(attributePaths = "salle")
    List<Reservation> findByMontantIsNull();

    /**
     * US4.2 : recherche d'une réservation par l'agent de paiement.
     * motif : texte en minuscules entouré de % (nom, prénom, email du client ou nom de la salle) ;
     * idExact : numéro de réservation tapé tel quel (-1 si le texte n'est pas un nombre) ;
     * filtre : TOUTES, PAYEES ou A_PAYER.
     */
    @Query("""
            select r from Reservation r join fetch r.client c join fetch r.salle s
            where r.debut >= :debut and r.debut < :fin
              and (r.id = :idExact
                   or lower(concat(c.prenom, ' ', c.nom)) like :motif
                   or lower(concat(c.nom, ' ', c.prenom)) like :motif
                   or lower(c.email) like :motif
                   or lower(s.nom) like :motif)
              and (:filtre = 'TOUTES'
                   or (:filtre = 'PAYEES' and exists (select p.id from Paiement p where p.reservation = r))
                   or (:filtre = 'A_PAYER' and r.statut = :confirmee
                       and not exists (select p.id from Paiement p where p.reservation = r)))
            order by r.debut desc""")
    List<Reservation> rechercher(@Param("motif") String motif,
                                 @Param("idExact") Long idExact,
                                 @Param("debut") LocalDateTime debut,
                                 @Param("fin") LocalDateTime fin,
                                 @Param("filtre") String filtre,
                                 @Param("confirmee") StatutReservation confirmee,
                                 Pageable page);

    /** US5.1 : réservations commençant sur la période [debut, fin[, avec client et salle. */
    @Query("""
            select r from Reservation r join fetch r.client join fetch r.salle s
            where r.debut >= :debut and r.debut < :fin
            order by s.nom, r.debut""")
    List<Reservation> findPlanning(@Param("debut") LocalDateTime debut,
                                   @Param("fin") LocalDateTime fin);

    /** US5.2 : réservations d'un statut commençant sur la période [debut, fin[. */
    @EntityGraph(attributePaths = "salle")
    List<Reservation> findByStatutAndDebutGreaterThanEqualAndDebutLessThan(StatutReservation statut,
                                                                           LocalDateTime debut,
                                                                           LocalDateTime fin);
}
