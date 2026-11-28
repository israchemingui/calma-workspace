package com.calma.workspace.controller;

import com.calma.workspace.dto.CreationPersonnelRequest;
import com.calma.workspace.dto.ModificationRoleRequest;
import com.calma.workspace.dto.ModificationStatutRequest;
import com.calma.workspace.dto.UtilisateurResponse;
import com.calma.workspace.service.PersonnelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST pour la gestion du personnel par le gérant (Ticket Jira : CWP-3 / US1.3).
 * Permet au gérant de créer des agents, lister le personnel, modifier les rôles et activer/désactiver des comptes.
 *
 * @author Eya Kilani
 */
@RestController
@RequestMapping("/api/personnel")
@RequiredArgsConstructor
public class PersonnelController {

    private final PersonnelService personnelService;

    /**
     * US1.3 : Création d'un compte agent par le gérant.
     *
     * @param req Données de création de l'agent (nom, prénom, email, mot de passe, rôle, téléphone)
     * @param jwt Jeton JWT du gérant connecté
     * @return UtilisateurResponse contenant les détails de l'agent créé
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurResponse creer(@Valid @RequestBody CreationPersonnelRequest req,
                                     @AuthenticationPrincipal Jwt jwt) {
        return personnelService.creer(req, jwt.getSubject());
    }

    /**
     * US1.3 : Consultation de la liste des membres du personnel.
     *
     * @return Liste de tous les agents et gérants
     */
    @GetMapping
    public List<UtilisateurResponse> lister() {
        return personnelService.lister();
    }

    /**
     * US1.3 : Modification du rôle attribué à un agent.
     *
     * @param id Identifiant de l'agent
     * @param req Nouveau rôle souhaité (AGENT_SUIVI ou AGENT_PAIEMENT)
     * @param jwt Jeton JWT du gérant connecté
     * @return UtilisateurResponse avec le rôle mis à jour
     */
    @PatchMapping("/{id}/role")
    public UtilisateurResponse modifierRole(@PathVariable Long id,
                                            @Valid @RequestBody ModificationRoleRequest req,
                                            @AuthenticationPrincipal Jwt jwt) {
        return personnelService.modifierRole(id, req.role(), jwt.getSubject());
    }

    /**
     * US1.3 : Activation ou désactivation du compte d'un agent.
     *
     * @param id Identifiant de l'agent
     * @param req Nouveau statut actif (true/false)
     * @param jwt Jeton JWT du gérant connecté
     * @return UtilisateurResponse avec le statut mis à jour
     */
    @PatchMapping("/{id}/statut")
    public UtilisateurResponse modifierStatut(@PathVariable Long id,
                                              @Valid @RequestBody ModificationStatutRequest req,
                                              @AuthenticationPrincipal Jwt jwt) {
        return personnelService.modifierStatut(id, req.actif(), jwt.getSubject());
    }
}
