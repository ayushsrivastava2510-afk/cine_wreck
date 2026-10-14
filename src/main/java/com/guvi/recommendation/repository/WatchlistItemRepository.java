package com.guvi.recommendation.repository;

import com.guvi.recommendation.model.WatchlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WatchlistItemRepository extends JpaRepository<WatchlistItem, Long> {
    List<WatchlistItem> findByUserIdOrderByAddedAtDesc(Long userId);
    Optional<WatchlistItem> findByUserIdAndMediaItemId(Long userId, Long mediaItemId);
    boolean existsByUserIdAndMediaItemId(Long userId, Long mediaItemId);
    void deleteByUserIdAndMediaItemId(Long userId, Long mediaItemId);
    long countByUserId(Long userId);
}
