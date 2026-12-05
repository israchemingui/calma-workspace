package com.calma.workspace.repository;

import com.calma.workspace.entity.Tarif;
import com.calma.workspace.entity.enums.TypeSalle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TarifRepository extends JpaRepository<Tarif, Long> {

    Optional<Tarif> findByTypeSalle(TypeSalle typeSalle);
}
