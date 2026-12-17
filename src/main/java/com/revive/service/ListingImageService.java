package com.revive.service;

import com.revive.dto.ListingResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ListingImageService {
    private final ListingService listingService;
    private final StorageService storageService;
    public ListingImageService(ListingService listingService, StorageService storageService) {
        this.listingService = listingService; this.storageService = storageService;
    }
    @Transactional
    public ListingResponse upload(Long listingId, String email, MultipartFile file) {
        var listing = listingService.getOwnedEntity(listingId, email);
        listing.setImagePath(storageService.store(file));
        return ListingResponse.from(listing);
    }
}
