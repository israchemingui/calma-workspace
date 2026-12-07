package com.calma.workspace.controller;

import com.calma.workspace.entity.Notification;
import com.calma.workspace.exception.RessourceIntrouvableException;
import com.calma.workspace.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationRepository notificationRepository;

    @GetMapping
    public List<Notification> mesNotifications(@AuthenticationPrincipal Jwt jwt) {
        return notificationRepository.findByDestinataireEmailOrderByDateCreationDesc(jwt.getSubject());
    }

    @PatchMapping("/{id}/lu")
    public Notification marquerCommeLu(@PathVariable Long id) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Notification introuvable : " + id));
        n.setLu(true);
        return notificationRepository.save(n);
    }
}
