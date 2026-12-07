package com.calma.workspace.repository;

import com.calma.workspace.entity.Paiement;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    boolean existsByReservationId(Long reservationId);

    List<Paiement> findByReservationIdIn(Collection<Long> reservationIds);

    @EntityGraph(attributePaths = {"reservation", "reservation.client", "reservation.salle", "agent"})
    Optional<Paiement> findWithDetailsById(Long id);

    /** Journal des transactions sur une période [debut, fin[. */
    @EntityGraph(attributePaths = {"reservation", "reservation.client", "reservation.salle", "agent"})
    List<Paiement> findByDatePaiementGreaterThanEqualAndDatePaiementLessThanOrderByDatePaiementDesc(
            LocalDateTime debut, LocalDateTime fin);
}
