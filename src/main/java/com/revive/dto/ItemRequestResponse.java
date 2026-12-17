package com.revive.dto;

import com.revive.entity.*;
import java.time.Instant;

public record ItemRequestResponse(Long id, Long listingId, String listingTitle,
    Long requesterId, String requesterName, String message, RequestStatus status, Instant createdAt) {
    public static ItemRequestResponse from(ItemRequest r) {
        return new ItemRequestResponse(r.getId(), r.getListing().getId(), r.getListing().getTitle(),
            r.getRequester().getId(), r.getRequester().getName(), r.getMessage(), r.getStatus(), r.getCreatedAt());
    }
}
