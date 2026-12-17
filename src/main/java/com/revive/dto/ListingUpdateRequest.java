package com.revive.dto;

import com.revive.entity.ItemCondition;
import jakarta.validation.constraints.*;

public record ListingUpdateRequest(
    @NotBlank @Size(max = 120) String title,
    @NotBlank @Size(max = 2000) String description,
    @NotBlank @Size(max = 60) String category,
    @NotNull ItemCondition condition,
    @Size(max = 160) String approximateLocation
) {}
