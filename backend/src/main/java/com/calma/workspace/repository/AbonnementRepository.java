package com.calma.workspace.repository;

import com.calma.workspace.entity.Abonnement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AbonnementRepository extends JpaRepository<Abonnement, Long> {
    Optional<Abonnement> findFirstByClientEmailAndActifTrueOrderByDateFinDesc(String clientEmail);
    List<Abonnement> findByClientEmailOrderByDateDebutDesc(String clientEmail);
}
