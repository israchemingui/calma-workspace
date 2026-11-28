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

/** US1.3 : endpoints réservés au gérant (voir SecurityConfig). */
@RestController
@RequestMapping("/api/personnel")
@RequiredArgsConstructor
public class PersonnelController {

    private final PersonnelService personnelService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurResponse creer(@Valid @RequestBody CreationPersonnelRequest req,
                                     @AuthenticationPrincipal Jwt jwt) {
        return personnelService.creer(req, jwt.getSubject());
    }

    @GetMapping
    public List<UtilisateurResponse> lister() {
        return personnelService.lister();
    }

    @PatchMapping("/{id}/role")
    public UtilisateurResponse modifierRole(@PathVariable Long id,
                                            @Valid @RequestBody ModificationRoleRequest req,
                                            @AuthenticationPrincipal Jwt jwt) {
        return personnelService.modifierRole(id, req.role(), jwt.getSubject());
    }

    @PatchMapping("/{id}/statut")
    public UtilisateurResponse modifierStatut(@PathVariable Long id,
                                              @Valid @RequestBody ModificationStatutRequest req,
                                              @AuthenticationPrincipal Jwt jwt) {
        return personnelService.modifierStatut(id, req.actif(), jwt.getSubject());
    }
}
