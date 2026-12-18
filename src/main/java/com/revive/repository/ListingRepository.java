
package com.revive.repository;

import com.revive.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ListingRepository extends JpaRepository<Listing, Long> {

    Page<Listing> findByStatusAndListingType(
        ListingStatus status, ListingType type, Pageable pageable
    );

    Page<Listing> findByStatus(
        ListingStatus status, Pageable pageable
    );

    Page<Listing> findByOwnerId(
        Long ownerId, Pageable pageable
    );

    List<Listing> findAllByOwnerId(Long ownerId);
}
