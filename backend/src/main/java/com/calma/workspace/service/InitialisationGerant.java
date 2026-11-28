package com.calma.workspace.service;

import com.calma.workspace.entity.Personnel;
import com.calma.workspace.entity.enums.Role;
import com.calma.workspace.repository.PersonnelRepository;
import com.calma.workspace.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Crée le premier compte gérant au démarrage s'il n'en existe aucun :
 * sans lui, personne ne pourrait créer les comptes des agents (US1.3).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InitialisationGerant implements ApplicationRunner {

    private final PersonnelRepository personnelRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${calma.gerant-initial.email:}")
    private String email;

    @Value("${calma.gerant-initial.mot-de-passe:}")
    private String motDePasse;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email.isBlank() || motDePasse.isBlank()
                || personnelRepository.existsByRole(Role.GERANT)
                || utilisateurRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        personnelRepository.save(new Personnel("Gérant", "Calma", email.trim().toLowerCase(),
                passwordEncoder.encode(motDePasse), Role.GERANT, null));
        log.info("Compte gérant initial créé : {}", email);
    }
}
