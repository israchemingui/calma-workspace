package com.calma.workspace.dto;

import jakarta.validation.constraints.NotNull;

/**
 * DTO de modification du statut d'un agent par le gérant (Ticket Jira : CWP-3 / US1.3).
 *
 * @author Eya Kilani
 */
public record ModificationStatutRequest(@NotNull Boolean actif) {
}
