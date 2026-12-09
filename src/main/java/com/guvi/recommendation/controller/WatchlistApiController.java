package com.guvi.recommendation.controller;

import com.guvi.recommendation.model.*;
import com.guvi.recommendation.repository.*;
import com.guvi.recommendation.service.AIAssistantService;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/users/{userId}")
@CrossOrigin(origins = "*")
public class WatchlistApiController {

    private final WatchlistItemRepository watchlistRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final InteractionRepository interactionRepository;
    private final AIAssistantService aiAssistantService;

    public WatchlistApiController(WatchlistItemRepository watchlistRepository,
                                  ProductRepository productRepository,
                                  UserRepository userRepository,
                                  InteractionRepository interactionRepository,
                                  AIAssistantService aiAssistantService) {
        this.watchlistRepository = watchlistRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.interactionRepository = interactionRepository;
        this.aiAssistantService = aiAssistantService;
    }

    @GetMapping("/watchlist")
    public ResponseEntity<List<WatchlistItem>> getWatchlist(@PathVariable Long userId) {
        return ResponseEntity.ok(watchlistRepository.findByUserIdOrderByAddedAtDesc(userId));
    }

    @PostMapping("/watchlist/{mediaId}")
    @Transactional
    public ResponseEntity<Map<String, Object>> addToWatchlist(@PathVariable Long userId, @PathVariable Long mediaId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        Product media = productRepository.findById(mediaId)
                .orElseThrow(() -> new IllegalArgumentException("Media not found: " + mediaId));

        Map<String, Object> response = new HashMap<>();

        if (watchlistRepository.existsByUserIdAndMediaItemId(userId, mediaId)) {
            response.put("success", true);
            response.put("message", media.getTitle() + " is already in your watchlist.");
            response.put("inWatchlist", true);
            return ResponseEntity.ok(response);
        }

        WatchlistItem item = new WatchlistItem(user, media);
        watchlistRepository.save(item);

        media.setWatchlistCount(media.getWatchlistCount() + 1);
        productRepository.save(media);

        // Record interaction for recommendation learning
        interactionRepository.save(new Interaction(user, media, InteractionType.WATCHLIST_ADD, 9.0));

        response.put("success", true);
        response.put("message", "Added '" + media.getTitle() + "' to Watchlist! AI recommendations updated.");
        response.put("inWatchlist", true);
        response.put("mediaId", mediaId);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/watchlist/{mediaId}")
    @Transactional
    public ResponseEntity<Map<String, Object>> removeFromWatchlist(@PathVariable Long userId, @PathVariable Long mediaId) {
        watchlistRepository.deleteByUserIdAndMediaItemId(userId, mediaId);

        productRepository.findById(mediaId).ifPresent(p -> {
            p.setWatchlistCount(Math.max(0, p.getWatchlistCount() - 1));
            productRepository.save(p);
        });

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Removed from Watchlist.");
        response.put("inWatchlist", false);
        response.put("mediaId", mediaId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/watchlist/{mediaId}/watched")
    @Transactional
    public ResponseEntity<Map<String, Object>> toggleWatched(@PathVariable Long userId, @PathVariable Long mediaId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        Product media = productRepository.findById(mediaId)
                .orElseThrow(() -> new IllegalArgumentException("Media not found: " + mediaId));

        Optional<WatchlistItem> itemOpt = watchlistRepository.findByUserIdAndMediaItemId(userId, mediaId);
        boolean newStatus = true;

        if (itemOpt.isPresent()) {
            WatchlistItem item = itemOpt.get();
            newStatus = !Boolean.TRUE.equals(item.getIsWatched());
            item.setIsWatched(newStatus);
            watchlistRepository.save(item);
        } else {
            WatchlistItem item = new WatchlistItem(user, media);
            item.setIsWatched(true);
            watchlistRepository.save(item);
        }

        if (newStatus) {
            interactionRepository.save(new Interaction(user, media, InteractionType.WATCHED, 8.5));
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("isWatched", newStatus);
        response.put("message", newStatus ? "Marked as Watched!" : "Unmarked as Watched.");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/ai-bot")
    public ResponseEntity<Map<String, Object>> getAIBotInsights(@PathVariable Long userId) {
        return ResponseEntity.ok(aiAssistantService.generateBotInsights(userId));
    }
}
