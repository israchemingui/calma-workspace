package com.calma.workspace.entity;

import com.calma.workspace.entity.enums.Role;
import com.calma.workspace.entity.enums.TypeProfil;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Period;

/**
 * Utilisateur qui crée lui-même son compte pour réserver des salles (US1.1).
 */
@Entity
@Table(name = "clients")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
@Getter
@Setter
@NoArgsConstructor
public class Client extends Utilisateur {

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type_profil", nullable = false, length = 20)
    private TypeProfil typeProfil;

    /** Utile pour identifier les mineurs (extension : autorisation parentale). */
    @Past
    @Column(name = "date_naissance")
    private LocalDate dateNaissance;

    /** Établissement scolaire / université / entreprise selon le profil. */
    @Size(max = 100)
    @Column(length = 100)
    private String etablissement;

    public Client(String nom, String prenom, String email, String motDePasse,
                  TypeProfil typeProfil, LocalDate dateNaissance) {
        super(nom, prenom, email, motDePasse, Role.CLIENT);
        this.typeProfil = typeProfil;
        this.dateNaissance = dateNaissance;
    }

    @Override
    public void setRole(Role role) {
        if (role != Role.CLIENT) {
            throw new IllegalArgumentException("Un client ne peut avoir que le rôle CLIENT");
        }
        super.setRole(role);
    }

    @Transient
    public boolean isMineur() {
        return dateNaissance != null && Period.between(dateNaissance, LocalDate.now()).getYears() < 18;
    }
}
