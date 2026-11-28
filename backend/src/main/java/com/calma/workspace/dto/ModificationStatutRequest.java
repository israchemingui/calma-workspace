package com.calma.workspace.dto;

import jakarta.validation.constraints.NotNull;

public record ModificationStatutRequest(@NotNull Boolean actif) {
}
