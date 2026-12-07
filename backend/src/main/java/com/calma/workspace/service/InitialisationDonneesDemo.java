package com.calma.workspace.service;

import com.calma.workspace.entity.*;
import com.calma.workspace.entity.enums.*;
import com.calma.workspace.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Jeu de données de démonstration pour le profil h2 (salles, agents, clients, réservations, paiements).
 */
@Slf4j
@Component
@Profile("h2")
@Order(10)
@RequiredArgsConstructor
public class InitialisationDonneesDemo implements ApplicationRunner {

    private final SalleRepository salleRepository;
    private final EquipementRepository equipementRepository;
    private final PersonnelRepository personnelRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ReservationRepository reservationRepository;
    private final PaiementRepository paiementRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (salleRepository.count() > 0) {
            return;
        }

        Personnel gerant = personnelRepository.findAll().stream()
                .filter(p -> p.getRole() == Role.GERANT)
                .findFirst()
                .orElse(null);

        // 1. Agents
        Personnel agentSuivi = creerPersonnelSiAbsent(
                "Ben Ali", "Sami", "suivi@calma.tn", "Agent123!", Role.AGENT_SUIVI, gerant);
        Personnel agentPaiement = creerPersonnelSiAbsent(
                "Trabelsi", "Meriem", "paiement@calma.tn", "Agent123!", Role.AGENT_PAIEMENT, gerant);

        // 2. Clients
        Client amine = creerClientSiAbsent(
                "Ben Salah", "Amine", "amine@calma.tn", "Client123!",
                TypeProfil.ETUDIANT, LocalDate.of(2002, 5, 14), "ISIMS");
        Client sarra = creerClientSiAbsent(
                "Khelifi", "Sarra", "sarra@calma.tn", "Client123!",
                TypeProfil.DEVELOPPEUR, LocalDate.of(1998, 9, 22), "TechLab");
        Client youssef = creerClientSiAbsent(
                "Mansouri", "Youssef", "youssef@calma.tn", "Client123!",
                TypeProfil.ENTREPRENEUR, LocalDate.of(1995, 2, 10), "StartupHub");

        // 3. Salles avec équipements
        List<Equipement> eqs = equipementRepository.findAll();
        Equipement wifi = trouverEq(eqs, "Wi-Fi");
        Equipement tableau = trouverEq(eqs, "Tableau blanc");
        Equipement proj = trouverEq(eqs, "Vidéoprojecteur");
        Equipement tv = trouverEq(eqs, "Écran TV");
        Equipement clim = trouverEq(eqs, "Climatisation");
        Equipement prises = trouverEq(eqs, "Prises électriques");

        Salle box1 = creerSalle("Box 1", "Box calme pour révision individuelle.", TypeSalle.BOX_INDIVIDUEL, 1,
                wifi, prises);
        Salle box2 = creerSalle("Box 2", "Box individuel climatisé.", TypeSalle.BOX_INDIVIDUEL, 1,
                wifi, clim, prises);
        Salle carthage = creerSalle("Salle Carthage", "Salle lumineuse pour révisions en groupe.",
                TypeSalle.SALLE_REVISION, 8, wifi, tableau, clim);
        Salle atlas = creerSalle("Salle Atlas", "Salle équipée pour réunions d'équipe.",
                TypeSalle.SALLE_REUNION, 12, wifi, proj, tv, clim);
        creerSalle("Salle Zitouna", "Grande salle dédiée aux formations.",
                TypeSalle.SALLE_FORMATION, 30, wifi, proj, tableau, clim);

        // 4. Réservations de démonstration (aujourd'hui & demain)
        LocalDate aujourdhui = LocalDate.now();
        LocalDate demain = aujourdhui.plusDays(1);

        Reservation r1 = new Reservation(amine, carthage, NatureReservation.REVISION_GROUPE,
                ModeReservation.HEURE, aujourdhui.atTime(18, 0), aujourdhui.atTime(20, 0), 5);
        r1.setMontant(new BigDecimal("20.000"));
        r1.setPresent(true);
        r1 = reservationRepository.save(r1);

        Reservation r2 = new Reservation(sarra, atlas, NatureReservation.REUNION,
                ModeReservation.HEURE, demain.atTime(10, 0), demain.atTime(12, 0), 6);
        r2.setMontant(new BigDecimal("30.000"));
        r2 = reservationRepository.save(r2);

        Reservation r3 = new Reservation(youssef, box1, NatureReservation.TACHE_PERSONNELLE,
                ModeReservation.HEURE, demain.atTime(14, 0), demain.atTime(17, 0), 1);
        r3.setMontant(new BigDecimal("12.000"));
        r3 = reservationRepository.save(r3);

        // 5. Un paiement enregistré + notifications
        if (agentPaiement != null) {
            paiementRepository.save(new Paiement(
                    r1, r1.getMontant(), ModePaiement.ESPECES, LocalDateTime.now(), agentPaiement));
        }

        notificationRepository.save(new Notification(
                amine.getEmail(),
                "Réservation #%d confirmée : Salle Carthage aujourd'hui (18:00 – 20:00).".formatted(r1.getId())));
        notificationRepository.save(new Notification(
                sarra.getEmail(),
                "Réservation #%d confirmée : Salle Atlas demain (10:00 – 12:00).".formatted(r2.getId())));

        log.info("Données de démonstration initialisées (agents, clients, 5 salles, 3 réservations, 1 paiement).");
        if (agentSuivi != null) {
            log.info("Comptes démo -> Gérant: gerant@calma.tn/Gerant123! | Suivi: suivi@calma.tn/Agent123! | Paiement: paiement@calma.tn/Agent123! | Client: amine@calma.tn/Client123!");
        }
    }

    private Personnel creerPersonnelSiAbsent(String nom, String prenom, String email, String mdp,
                                             Role role, Personnel creePar) {
        return utilisateurRepository.findByEmailIgnoreCase(email)
                .filter(Personnel.class::isInstance)
                .map(Personnel.class::cast)
                .orElseGet(() -> personnelRepository.save(
                        new Personnel(nom, prenom, email, passwordEncoder.encode(mdp), role, creePar)));
    }

    private Client creerClientSiAbsent(String nom, String prenom, String email, String mdp,
                                       TypeProfil profil, LocalDate naissance, String etab) {
        return utilisateurRepository.findByEmailIgnoreCase(email)
                .filter(Client.class::isInstance)
                .map(Client.class::cast)
                .orElseGet(() -> {
                    Client c = new Client(nom, prenom, email, passwordEncoder.encode(mdp), profil, naissance);
                    c.setEtablissement(etab);
                    return utilisateurRepository.save(c);
                });
    }

    private Salle creerSalle(String nom, String desc, TypeSalle type, int capacite, Equipement... eqs) {
        Salle s = new Salle(nom, desc, type, capacite);
        s.setEquipements(java.util.Arrays.stream(eqs)
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet()));
        return salleRepository.save(s);
    }

    private Equipement trouverEq(List<Equipement> eqs, String nom) {
        return eqs.stream().filter(e -> e.getNom().equalsIgnoreCase(nom)).findFirst().orElse(null);
    }
}
