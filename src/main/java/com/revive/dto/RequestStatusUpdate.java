package com.revive.dto;

import com.revive.entity.RequestStatus;
import jakarta.validation.constraints.NotNull;

public record RequestStatusUpdate(@NotNull RequestStatus status) {}
