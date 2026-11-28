package com.calma.workspace.service;

import com.calma.workspace.dto.CreationPersonnelRequest;
import com.calma.workspace.dto.UtilisateurResponse;
import com.calma.workspace.entity.Personnel;
import com.calma.workspace.entity.enums.Role;
import com.calma.workspace.exception.EmailDejaUtiliseException;
import com.calma.workspace.exception.RegleMetierException;
import com.calma.workspace.exception.RessourceIntrouvableException;
import com.calma.workspace.repository.PersonnelRepository;
import com.calma.workspace.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service métier pour la gestion des comptes du personnel par le gérant (Ticket Jira : CWP-3 / US1.3).
 *
 * @author Eya Kilani
 */
@Service
@RequiredArgsConstructor
public class PersonnelService {

    private final PersonnelRepository personnelRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UtilisateurResponse creer(CreationPersonnelRequest req, String emailGerant) {
        verifierRolePersonnel(req.role());
        String email = AuthService.normaliser(req.email());
        if (utilisateurRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailDejaUtiliseException(email);
        }
        Personnel gerant = trouverParEmail(emailGerant);
        Personnel agent = new Personnel(req.nom().trim(), req.prenom().trim(), email,
                passwordEncoder.encode(req.motDePasse()), req.role(), gerant);
        agent.setTelephone(req.telephone());
        return UtilisateurResponse.from(personnelRepository.save(agent));
    }

    @Transactional(readOnly = true)
    public List<UtilisateurResponse> lister() {
        return personnelRepository.findAllByOrderByNomAscPrenomAsc().stream()
                .map(UtilisateurResponse::from)
                .toList();
    }

    @Transactional
    public UtilisateurResponse modifierRole(Long id, Role role, String emailGerant) {
        verifierRolePersonnel(role);
        Personnel p = trouverParId(id);
        if (p.getEmail().equalsIgnoreCase(emailGerant)) {
            throw new RegleMetierException("Un gérant ne peut pas modifier son propre rôle");
        }
        p.setRole(role);
        return UtilisateurResponse.from(p);
    }

    @Transactional
    public UtilisateurResponse modifierStatut(Long id, boolean actif, String emailGerant) {
        Personnel p = trouverParId(id);
        if (!actif && p.getEmail().equalsIgnoreCase(emailGerant)) {
            throw new RegleMetierException("Un gérant ne peut pas désactiver son propre compte");
        }
        p.setActif(actif);
        return UtilisateurResponse.from(p);
    }

    private static void verifierRolePersonnel(Role role) {
        if (role == Role.CLIENT) {
            throw new RegleMetierException("Le rôle doit être GERANT, AGENT_SUIVI ou AGENT_PAIEMENT");
        }
    }

    private Personnel trouverParId(Long id) {
        return personnelRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Membre du personnel introuvable : " + id));
    }

    private Personnel trouverParEmail(String email) {
        return utilisateurRepository.findByEmailIgnoreCase(email)
                .filter(Personnel.class::isInstance)
                .map(Personnel.class::cast)
                .orElseThrow(() -> new RessourceIntrouvableException("Gérant introuvable"));
    }
}
