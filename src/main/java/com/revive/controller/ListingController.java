package com.revive.controller;

import com.revive.dto.*;
import com.revive.entity.ListingType;
import com.revive.service.ListingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/listings")
public class ListingController {
    private final ListingService service;
    public ListingController(ListingService service) { this.service = service; }

    @GetMapping
    public Page<ListingResponse> browse(@RequestParam(required = false) ListingType type,
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        if (page < 0 || size < 1 || size > 50) throw new IllegalArgumentException("Invalid pagination values.");
        return service.browse(type, page, size);
    }
    @GetMapping("/mine")
    public Page<ListingResponse> mine(Authentication auth,
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        if (page < 0 || size < 1 || size > 50) throw new IllegalArgumentException("Invalid pagination values.");
        return service.mine(auth.getName(), page, size);
    }
    @GetMapping("/{id}/contact")
    public ListingContactResponse contact(Authentication auth, @PathVariable Long id) {
        return service.contact(id);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ListingResponse create(Authentication auth, @Valid @RequestBody ListingCreateRequest request) {
        return service.create(auth.getName(), request);
    }
    @PutMapping("/{id}")
    public ListingResponse update(Authentication auth, @PathVariable Long id,
                                  @Valid @RequestBody ListingUpdateRequest request) {
        return service.update(id, auth.getName(), request);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication auth, @PathVariable Long id) { service.delete(id, auth.getName()); }


    @DeleteMapping("/mine/all")
public java.util.Map<String, Object> deleteAllMine(Authentication auth) {
    int deletedCount = service.deleteAllMine(auth.getName());

    return java.util.Map.of(
        "message", "Your listings have been deleted successfully.",
        "deletedCount", deletedCount
    );
}

@DeleteMapping("/{id}/permanent")
public ResponseEntity<Void> deletePermanently(
        @PathVariable Long id,
        Authentication authentication) {

    service.deletePermanently(id, authentication.getName());

    return ResponseEntity.noContent().build();
}

}
