
package com.revive.dto;

import com.revive.entity.*;
import java.math.BigDecimal;
import java.time.Instant;

public record ListingResponse(
    Long id,
    Long ownerId,
    String ownerName,
    String title,
    String description,
    String category,
    ListingType listingType,
    ListingStatus status,
    ItemCondition condition,
    String approximateLocation,
    String imageUrl,
    BigDecimal latitude,
    BigDecimal longitude,
    Instant createdAt,
    Instant updatedAt
) {
    public static ListingResponse from(Listing l) {
        return new ListingResponse(
            l.getId(),
            l.getOwner().getId(),
            l.getOwner().getName(),
            l.getTitle(),
            l.getDescription(),
            l.getCategory(),
            l.getListingType(),
            l.getStatus(),
            l.getCondition(),
            l.getApproximateLocation(),
            l.getImagePath(),
            l.getLatitude(),
            l.getLongitude(),
            l.getCreatedAt(),
            l.getUpdatedAt()
        );
    }
}
