package com.calma.workspace.repository;

import com.calma.workspace.entity.Salle;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SalleRepository extends JpaRepository<Salle, Long> {

    @EntityGraph(attributePaths = "equipements")
    List<Salle> findAllByOrderByNomAsc();

    boolean existsByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCaseAndIdNot(String nom, Long id);

    /**
     * Verrouille la salle pendant la transaction de réservation : deux clients qui
     * réservent la même salle en même temps sont traités l'un après l'autre,
     * ce qui empêche une double réservation.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Salle s where s.id = :id")
    Optional<Salle> findByIdForUpdate(@Param("id") Long id);
}
