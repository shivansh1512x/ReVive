package com.revive.service;

import com.revive.dto.*;
import com.revive.entity.*;
import com.revive.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ItemRequestService {
    private final ItemRequestRepository requests;
    private final ListingService listingService;
    private final UserRepository users;
    public ItemRequestService(ItemRequestRepository requests, ListingService listingService, UserRepository users) {
        this.requests = requests; this.listingService = listingService; this.users = users;
    }
    @Transactional
    public ItemRequestResponse create(Long listingId, String email, RequestCreateRequest body) {
        User requester = users.findByEmailIgnoreCase(email).orElseThrow();
        Listing listing = listingService.getActive(listingId);
        if (listing.getOwner().getId().equals(requester.getId()))
            throw new IllegalArgumentException("You cannot request your own listing.");
        if (requests.existsByListingIdAndRequesterId(listingId, requester.getId()))
            throw new IllegalArgumentException("You have already requested this listing.");
        return ItemRequestResponse.from(requests.save(new ItemRequest(listing, requester, body.message())));
    }
    @Transactional(readOnly = true)
    public List<ItemRequestResponse> mine(String email) {
        User user = users.findByEmailIgnoreCase(email).orElseThrow();
        return requests.findByRequesterIdOrderByCreatedAtDesc(user.getId()).stream()
            .map(ItemRequestResponse::from).toList();
    }
    @Transactional(readOnly = true)
    public List<ItemRequestResponse> received(String email) {
        User user = users.findByEmailIgnoreCase(email).orElseThrow();
        return requests.findByListingOwnerIdOrderByCreatedAtDesc(user.getId()).stream()
            .map(ItemRequestResponse::from).toList();
    }
    @Transactional
    public ItemRequestResponse updateStatus(Long id, String email, RequestStatus status) {
        User owner = users.findByEmailIgnoreCase(email).orElseThrow();
        ItemRequest r = requests.findById(id).orElseThrow(() -> new IllegalArgumentException("Request not found."));
        if (!r.getListing().getOwner().getId().equals(owner.getId()))
            throw new AccessDeniedException("Only the listing owner can update this request.");
        if (r.getStatus() != RequestStatus.PENDING)
            throw new IllegalArgumentException("Only pending requests can be updated.");
        if (status != RequestStatus.ACCEPTED && status != RequestStatus.DECLINED)
            throw new IllegalArgumentException("Allowed status values: ACCEPTED or DECLINED.");
        r.setStatus(status);
        return ItemRequestResponse.from(r);
    }
}
