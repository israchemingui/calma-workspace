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
 * Initialise the first manager (gerant) account at application startup if none exists.
 * Uses the concrete {@code Personnel} entity (which extends {@code Utilisateur}).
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
        Personnel gerant = new Personnel(
                "Gérant",
                "Calma",
                email.trim().toLowerCase(),
                passwordEncoder.encode(motDePasse),
                Role.GERANT,
                null);
        personnelRepository.save(gerant);
        log.info("Compte gérant initial créé : {}", email);
    }
}
