package com.revive.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "item_requests", uniqueConstraints =
    @UniqueConstraint(name = "uq_listing_requester", columnNames = {"listing_id", "requester_id"}))
public class ItemRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false)
    private Listing listing;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;
    @Column(length = 500)
    private String message;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private RequestStatus status = RequestStatus.PENDING;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ItemRequest() {}
    public ItemRequest(Listing listing, User requester, String message) {
        this.listing = listing; this.requester = requester; this.message = message;
    }
    @PrePersist void onCreate() { createdAt = Instant.now(); }
    public void setStatus(RequestStatus status) { this.status = status; }
    public Long getId() { return id; }
    public Listing getListing() { return listing; }
    public User getRequester() { return requester; }
    public String getMessage() { return message; }
    public RequestStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
