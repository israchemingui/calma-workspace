package com.calma.workspace.repository;

import com.calma.workspace.entity.Personnel;
import com.calma.workspace.entity.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PersonnelRepository extends JpaRepository<Personnel, Long> {

    List<Personnel> findAllByOrderByNomAscPrenomAsc();

    boolean existsByRole(Role role);
}
