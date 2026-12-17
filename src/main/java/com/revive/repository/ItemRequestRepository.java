package com.revive.repository;

import com.revive.entity.ItemRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ItemRequestRepository extends JpaRepository<ItemRequest, Long> {
    boolean existsByListingIdAndRequesterId(Long listingId, Long requesterId);
    List<ItemRequest> findByRequesterIdOrderByCreatedAtDesc(Long requesterId);
    List<ItemRequest> findByListingOwnerIdOrderByCreatedAtDesc(Long ownerId);
}
