package com.calma.workspace.dto;

import com.calma.workspace.entity.enums.Role;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de modification du rôle d'un agent par le gérant (Ticket Jira : CWP-3 / US1.3).
 *
 * @author Eya Kilani
 */
public record ModificationRoleRequest(@NotNull Role role) {
}
