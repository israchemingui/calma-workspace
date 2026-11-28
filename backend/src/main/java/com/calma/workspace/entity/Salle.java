package com.calma.workspace.entity;

import com.calma.workspace.entity.enums.TypeSalle;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Salle du centre, configurée par le gérant (US2.2, US2.3).
 * Une salle désactivée n'apparaît plus aux clients et ne peut plus être réservée.
 */
@Entity
@Table(name = "salles",
       uniqueConstraints = @UniqueConstraint(name = "uk_salle_nom", columnNames = "nom"))
@Getter
@Setter
@NoArgsConstructor
public class Salle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    private String nom;

    @Size(max = 500)
    @Column(length = 500)
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TypeSalle type;

    @Min(1)
    @Column(nullable = false)
    private int capacite;

    @Column(nullable = false)
    private boolean active = true;

    @ManyToMany
    @JoinTable(name = "salle_equipements",
            joinColumns = @JoinColumn(name = "salle_id"),
            inverseJoinColumns = @JoinColumn(name = "equipement_id"))
    private Set<Equipement> equipements = new HashSet<>();

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    public Salle(String nom, String description, TypeSalle type, int capacite) {
        this.nom = nom;
        this.description = description;
        this.type = type;
        this.capacite = capacite;
    }

    @PrePersist
    protected void onCreate() {
        this.dateCreation = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.dateModification = LocalDateTime.now();
    }
}
