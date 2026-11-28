package com.calma.workspace.dto;

import com.calma.workspace.entity.enums.Role;
import jakarta.validation.constraints.NotNull;

public record ModificationRoleRequest(@NotNull Role role) {
}
