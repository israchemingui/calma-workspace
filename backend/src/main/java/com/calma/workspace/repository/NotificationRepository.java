package com.calma.workspace.repository;

import com.calma.workspace.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByDestinataireEmailOrderByDateCreationDesc(String destinataireEmail);
}
