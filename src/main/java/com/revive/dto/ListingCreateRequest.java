
package com.revive.dto;

import com.revive.entity.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ListingCreateRequest(
    @NotBlank @Size(max = 120) String title,
    @NotBlank @Size(max = 2000) String description,
    @NotBlank @Size(max = 60) String category,
    @NotNull ListingType listingType,
    @NotNull ItemCondition condition,
    @Size(max = 160) String approximateLocation,
    @NotBlank
    @Size(max = 20)
    @Pattern(
        regexp = "^[+0-9()\\-\\s]{7,20}$",
        message = "Enter a valid phone number."
    )
    String contactPhone,

    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    BigDecimal latitude,

    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    BigDecimal longitude
) {}
