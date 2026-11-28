package com.calma.workspace.repository;

import com.calma.workspace.entity.Personnel;
import com.calma.workspace.entity.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository pour l'accès aux données du personnel (Ticket Jira : CWP-3 / US1.3).
 *
 * @author Eya Kilani
 */
public interface PersonnelRepository extends JpaRepository<Personnel, Long> {

    List<Personnel> findAllByOrderByNomAscPrenomAsc();

    boolean existsByRole(Role role);
}
