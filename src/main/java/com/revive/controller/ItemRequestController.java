package com.revive.controller;

import com.revive.dto.*;
import com.revive.service.ItemRequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ItemRequestController {
    private final ItemRequestService service;
    public ItemRequestController(ItemRequestService service) { this.service = service; }

    @PostMapping("/listings/{listingId}/requests")
    @ResponseStatus(HttpStatus.CREATED)
    public ItemRequestResponse create(Authentication auth, @PathVariable Long listingId,
                                      @Valid @RequestBody RequestCreateRequest body) {
        return service.create(listingId, auth.getName(), body);
    }
    @GetMapping("/requests/mine")
    public List<ItemRequestResponse> mine(Authentication auth) { return service.mine(auth.getName()); }
    @GetMapping("/requests/received")
    public List<ItemRequestResponse> received(Authentication auth) { return service.received(auth.getName()); }
    @PatchMapping("/requests/{id}/status")
    public ItemRequestResponse update(Authentication auth, @PathVariable Long id,
                                      @Valid @RequestBody RequestStatusUpdate body) {
        return service.updateStatus(id, auth.getName(), body.status());
    }
}
