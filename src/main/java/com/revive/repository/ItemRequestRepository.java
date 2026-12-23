package com.revive.repository;

import com.revive.entity.ItemRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ItemRequestRepository extends JpaRepository<ItemRequest, Long> {

    boolean existsByListingIdAndRequesterId(Long listingId, Long requesterId);

    List<ItemRequest> findByRequesterIdOrderByCreatedAtDesc(Long requesterId);

    List<ItemRequest> findByListingOwnerIdOrderByCreatedAtDesc(Long ownerId);

    @Modifying
    @Query("""
        DELETE FROM ItemRequest r
        WHERE r.listing.id IN (
            SELECT l.id FROM Listing l
            WHERE l.owner.id = :ownerId
        )
    """)
    int deleteAllByListingOwnerId(@Param("ownerId") Long ownerId);


@Modifying
@Transactional
@Query("DELETE FROM ItemRequest r WHERE r.listing.id = :listingId")
int deleteAllByListingId(@Param("listingId") Long listingId);

}