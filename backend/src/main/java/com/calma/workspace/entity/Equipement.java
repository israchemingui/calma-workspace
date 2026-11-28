package com.calma.workspace.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Équipement pouvant être présent dans une salle (US2.3) : Wi-Fi, vidéoprojecteur... */
@Entity
@Table(name = "equipements",
       uniqueConstraints = @UniqueConstraint(name = "uk_equipement_nom", columnNames = "nom"))
@Getter
@Setter
@NoArgsConstructor
public class Equipement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    private String nom;

    public Equipement(String nom) {
        this.nom = nom;
    }
}
