package com.calma.workspace.controller;

import com.calma.workspace.dto.TarifRequest;
import com.calma.workspace.dto.TarifResponse;
import com.calma.workspace.entity.enums.TypeSalle;
import com.calma.workspace.service.TarificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * GET : tout utilisateur connecté (les clients voient les prix avant de réserver).
 * PUT : gérant uniquement (US4.1, voir SecurityConfig).
 */
@RestController
@RequestMapping("/api/tarifs")
@RequiredArgsConstructor
public class TarifController {

    private final TarificationService tarificationService;

    @GetMapping
    public List<TarifResponse> lister() {
        return tarificationService.lister();
    }

    /** US4.1 : définir / modifier le tarif horaire et journalier d'un type de salle. */
    @PutMapping("/{type}")
    public TarifResponse modifier(@PathVariable TypeSalle type, @Valid @RequestBody TarifRequest req) {
        return tarificationService.modifier(type, req);
    }
}
