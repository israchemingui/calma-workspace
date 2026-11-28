package com.calma.workspace.controller;

import com.calma.workspace.dto.EquipementRequest;
import com.calma.workspace.dto.EquipementResponse;
import com.calma.workspace.service.EquipementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** GET : tout utilisateur connecté. POST : gérant (voir SecurityConfig). */
@RestController
@RequestMapping("/api/equipements")
@RequiredArgsConstructor
public class EquipementController {

    private final EquipementService equipementService;

    @GetMapping
    public List<EquipementResponse> lister() {
        return equipementService.lister();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipementResponse creer(@Valid @RequestBody EquipementRequest req) {
        return equipementService.creer(req);
    }
}
