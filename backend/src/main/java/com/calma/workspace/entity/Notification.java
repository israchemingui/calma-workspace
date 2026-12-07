package com.calma.workspace.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String destinataireEmail;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(nullable = false)
    private boolean lu = false;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    public Notification(String destinataireEmail, String message) {
        this.destinataireEmail = destinataireEmail;
        this.message = message;
    }
}
