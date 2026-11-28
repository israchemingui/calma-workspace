package com.calma.workspace.repository;

import com.calma.workspace.entity.Equipement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EquipementRepository extends JpaRepository<Equipement, Long> {

    List<Equipement> findAllByOrderByNomAsc();

    boolean existsByNomIgnoreCase(String nom);
}
