
package com.revive.service;

import com.revive.dto.*;
import com.revive.entity.*;
import com.revive.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListingService {

    private final ListingRepository listings;
    private final UserRepository users;

    public ListingService(ListingRepository listings, UserRepository users) {
        this.listings = listings;
        this.users = users;
    }

    @Transactional
    public ListingResponse create(String email, ListingCreateRequest r) {

        User owner = users.findByEmailIgnoreCase(email).orElseThrow();

        if ((r.latitude() == null) != (r.longitude() == null)) {
            throw new IllegalArgumentException(
                "Location coordinates are incomplete. Please set your location again."
            );
        }

        Listing listing = new Listing(
            owner,
            r.title().trim(),
            r.description().trim(),
            r.category().trim(),
            r.listingType(),
            r.condition(),
            clean(r.approximateLocation()),
            clean(r.contactPhone()),
            r.latitude(),
            r.longitude()
        );

        return ListingResponse.from(listings.save(listing));
    }

    @Transactional(readOnly = true)
    public Page<ListingResponse> browse(ListingType type, int page, int size) {

        Pageable pageable = PageRequest.of(
            page, size, Sort.by("createdAt").descending()
        );

        Page<Listing> result = type == null
            ? listings.findByStatus(ListingStatus.ACTIVE, pageable)
            : listings.findByStatusAndListingType(
                ListingStatus.ACTIVE, type, pageable
            );

        return result.map(ListingResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<ListingResponse> mine(String email, int page, int size) {

        User user = users.findByEmailIgnoreCase(email).orElseThrow();

        return listings.findByOwnerId(
            user.getId(),
            PageRequest.of(page, size, Sort.by("createdAt").descending())
        ).map(ListingResponse::from);
    }

    @Transactional
    public ListingResponse update(Long id, String email, ListingUpdateRequest r) {

        Listing listing = ownedListing(id, email);

        listing.update(
            r.title().trim(),
            r.description().trim(),
            r.category().trim(),
            r.condition(),
            clean(r.approximateLocation())
        );

        return ListingResponse.from(listing);
    }

    @Transactional
    public void delete(Long id, String email) {
        Listing listing = ownedListing(id, email);
        listing.setStatus(ListingStatus.HIDDEN);
    }

    @Transactional
    public Listing getOwnedEntity(Long id, String email) {
        return ownedListing(id, email);
    }

    @Transactional(readOnly = true)
    public ListingContactResponse contact(Long id) {

        Listing listing = getActive(id);

        if (listing.getContactPhone() == null ||
            listing.getContactPhone().isBlank()) {

            throw new IllegalArgumentException(
                "The owner has not added a contact number for this listing."
            );
        }

        return new ListingContactResponse(listing.getContactPhone());
    }

    @Transactional(readOnly = true)
    public Listing getActive(Long id) {

        Listing listing = listings.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Listing not found."));

        if (listing.getStatus() != ListingStatus.ACTIVE) {
            throw new IllegalArgumentException("Listing is not active.");
        }

        return listing;
    }

    private Listing ownedListing(Long id, String email) {

        Listing listing = listings.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Listing not found."));

        if (!listing.getOwner().getEmail().equalsIgnoreCase(email)) {
            throw new org.springframework.security.access.AccessDeniedException(
                "You do not own this listing."
            );
        }

        return listing;
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
