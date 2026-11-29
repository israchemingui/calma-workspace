package com.calma.workspace.controller;

import com.calma.workspace.dto.ConnexionRequest;
import com.calma.workspace.dto.ConnexionResponse;
import com.calma.workspace.dto.UtilisateurResponse;
import com.calma.workspace.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    /** US1.2 : se connecter et obtenir un jeton. */
    @PostMapping("connexion")
    public ConnexionResponse connecter(@Valid @RequestBody ConnexionRequest req) {
        return authService.connecter(req);
    }

    /** US1.2 : accéder à son espace personnel. */
    @GetMapping("utilisateurs/moi")
    public UtilisateurResponse moi(@AuthenticationPrincipal Jwt jwt) {
        return authService.profil(jwt.getSubject());
    }
}
