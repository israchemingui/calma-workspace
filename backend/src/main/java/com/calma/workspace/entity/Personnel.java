package com.calma.workspace.entity;

import com.calma.workspace.entity.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Membre du personnel du centre : gérant, agent de suivi ou agent de paiement.
 * Les comptes agents sont créés par un gérant qui leur attribue un rôle (Ticket Jira : CWP-3 / US1.3).
 *
 * @author Eya Kilani
 */
@Entity
@Table(name = "personnel")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
@Getter
@Setter
@NoArgsConstructor
public class Personnel extends Utilisateur {

    /** Gérant ayant créé ce compte (null pour le gérant initial). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cree_par_id")
    private Personnel creePar;

    public Personnel(String nom, String prenom, String email, String motDePasse,
                     Role role, Personnel creePar) {
        super(nom, prenom, email, motDePasse, role);
        verifierRole(role);
        this.creePar = creePar;
    }

    @Override
    public void setRole(Role role) {
        verifierRole(role);
        super.setRole(role);
    }

    private static void verifierRole(Role role) {
        if (role == null || role == Role.CLIENT) {
            throw new IllegalArgumentException(
                    "Le personnel doit avoir le rôle GERANT, AGENT_SUIVI ou AGENT_PAIEMENT");
        }
    }
}
