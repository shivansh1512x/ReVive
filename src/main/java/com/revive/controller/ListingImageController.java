package com.revive.controller;

import com.revive.dto.ListingResponse;
import com.revive.service.ListingImageService;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/listings")
public class ListingImageController {
    private final ListingImageService service;
    public ListingImageController(ListingImageService service) { this.service = service; }
    @PostMapping(value = "/{id}/image", consumes = "multipart/form-data")
    public ListingResponse upload(Authentication auth, @PathVariable Long id,
                                  @RequestPart("file") @NotNull MultipartFile file) {
        return service.upload(id, auth.getName(), file);
    }
}
