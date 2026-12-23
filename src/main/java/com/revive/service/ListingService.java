
package com.revive.service;

import com.revive.dto.*;
import com.revive.entity.*;
import com.revive.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

@Service
public class ListingService {

    private final ListingRepository listings;
    private final UserRepository users;
    private final ItemRequestRepository requests;
    private final StorageService storage;

    public ListingService(
            ListingRepository listings,
            UserRepository users,
            ItemRequestRepository requests,
            StorageService storage) {
        this.listings = listings;
        this.users = users;
        this.requests = requests;
        this.storage = storage;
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
    public int deleteAllMine(String email) {

        User user = users.findByEmailIgnoreCase(email).orElseThrow();

        List<Listing> owned = listings.findAllByOwnerId(user.getId());

        if (owned.isEmpty()) {
            return 0;
        }

        List<String> imageUrls = owned.stream()
            .map(Listing::getImagePath)
            .filter(url -> url != null && !url.isBlank())
            .toList();

        requests.deleteAllByListingOwnerId(user.getId());

        listings.deleteAll(owned);
        listings.flush();

        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    for (String url : imageUrls) {
                        try {
                            storage.delete(url);
                        } catch (Exception e) {
                            System.err.println(
                                "ReVive: Could not delete an unused Cloudinary image."
                            );
                        }
                    }
                }
            }
        );

        return owned.size();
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

@Transactional
public void deletePermanently(Long id, String email) {

    Listing listing = ownedListing(id, email);

    String imageUrl = listing.getImagePath();

    requests.deleteAllByListingId(id);

    listings.delete(listing);
    listings.flush();

    if (imageUrl != null && !imageUrl.isBlank()) {
        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    try {
                        storage.delete(imageUrl);
                    } catch (Exception e) {
                        System.err.println(
                            "ReVive: Cloudinary image cleanup failed."
                        );
                    }
                }
            }
        );
    }
}

}
