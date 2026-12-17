
package com.revive.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "listings")
public class Listing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false, length = 60)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(name = "listing_type", nullable = false, length = 20)
    private ListingType listingType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ListingStatus status = ListingStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(name = "condition_label", nullable = false, length = 30)
    private ItemCondition condition;

    @Column(name = "approximate_location", length = 160)
    private String approximateLocation;

    @Column(name = "image_path", length = 500)
    private String imagePath;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Column(name = "latitude")
    private BigDecimal latitude;

    @Column(name = "longitude")
    private BigDecimal longitude;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Listing() {
    }

    public Listing(User owner, String title, String description, String category,
                   ListingType listingType, ItemCondition condition,
                   String approximateLocation, String contactPhone,
                   BigDecimal latitude, BigDecimal longitude) {

        this.owner = owner;
        this.title = title;
        this.description = description;
        this.category = category;
        this.listingType = listingType;
        this.condition = condition;
        this.approximateLocation = approximateLocation;
        this.contactPhone = contactPhone;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public void update(String title, String description, String category,
                       ItemCondition condition, String location) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.condition = condition;
        this.approximateLocation = location;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public void setStatus(ListingStatus status) {
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public User getOwner() {
        return owner;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public ListingType getListingType() {
        return listingType;
    }

    public ListingStatus getStatus() {
        return status;
    }

    public ItemCondition getCondition() {
        return condition;
    }

    public String getApproximateLocation() {
        return approximateLocation;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
