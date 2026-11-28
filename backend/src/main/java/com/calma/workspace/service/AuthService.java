package com.calma.workspace.service;

import com.calma.workspace.dto.ConnexionRequest;
import com.calma.workspace.dto.ConnexionResponse;
import com.calma.workspace.dto.InscriptionClientRequest;
import com.calma.workspace.dto.UtilisateurResponse;
import com.calma.workspace.entity.Client;
import com.calma.workspace.entity.Utilisateur;
import com.calma.workspace.exception.EmailDejaUtiliseException;
import com.calma.workspace.exception.RessourceIntrouvableException;
import com.calma.workspace.repository.ClientRepository;
import com.calma.workspace.repository.UtilisateurRepository;
import com.calma.workspace.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** Création de compte client (US1.1) et connexion (US1.2). */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public UtilisateurResponse inscrire(InscriptionClientRequest req) {
        String email = normaliser(req.email());
        if (utilisateurRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailDejaUtiliseException(email);
        }
        Client client = new Client(req.nom().trim(), req.prenom().trim(), email,
                passwordEncoder.encode(req.motDePasse()), req.typeProfil(), req.dateNaissance());
        client.setTelephone(req.telephone());
        client.setEtablissement(req.etablissement());
        return UtilisateurResponse.from(clientRepository.save(client));
    }

    /**
     * Vérifie les identifiants (lève BadCredentialsException ou DisabledException en cas d'échec)
     * puis renvoie un JWT.
     */
    @Transactional
    public ConnexionResponse connecter(ConnexionRequest req) {
        String email = normaliser(req.email());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, req.motDePasse()));
        Utilisateur u = utilisateurRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RessourceIntrouvableException("Compte introuvable"));
        u.setDerniereConnexion(LocalDateTime.now());
        return new ConnexionResponse(jwtService.genererJeton(u), jwtService.dureeValidite(),
                UtilisateurResponse.from(u));
    }

    @Transactional(readOnly = true)
    public UtilisateurResponse profil(String email) {
        return utilisateurRepository.findByEmailIgnoreCase(email)
                .map(UtilisateurResponse::from)
                .orElseThrow(() -> new RessourceIntrouvableException("Compte introuvable"));
    }

    static String normaliser(String email) {
        return email.trim().toLowerCase();
    }
}
