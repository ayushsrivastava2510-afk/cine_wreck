package com.guvi.recommendation.controller;

import com.guvi.recommendation.model.*;
import com.guvi.recommendation.repository.*;
import com.guvi.recommendation.service.TmdbService;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/tmdb")
@CrossOrigin(origins = "*")
public class TmdbApiController {

    private final TmdbService tmdbService;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final WatchlistItemRepository watchlistRepository;
    private final InteractionRepository interactionRepository;

    public TmdbApiController(TmdbService tmdbService,
                             ProductRepository productRepository,
                             UserRepository userRepository,
                             WatchlistItemRepository watchlistRepository,
                             InteractionRepository interactionRepository) {
        this.tmdbService = tmdbService;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.watchlistRepository = watchlistRepository;
        this.interactionRepository = interactionRepository;
    }

    @GetMapping("/search")
    public ResponseEntity<List<Map<String, Object>>> searchGlobalDatabase(@RequestParam String query) {
        return ResponseEntity.ok(tmdbService.searchMulti(query));
    }

    @PostMapping("/import")
    public ResponseEntity<Product> importMedia(@RequestBody Map<String, Object> payload) {
        Long tmdbId = payload.get("tmdbId") != null ? Long.valueOf(payload.get("tmdbId").toString()) : 0L;
        String mediaType = (String) payload.getOrDefault("mediaType", "MOVIE");
        String title = (String) payload.get("title");
        String imdbId = (String) payload.get("imdbId");
        String imageUrl = (String) payload.get("imageUrl");
        String cast = (String) payload.get("cast");
        Integer year = payload.get("releaseYear") != null ? Integer.valueOf(payload.get("releaseYear").toString()) : null;

        Product product = tmdbService.importMedia(tmdbId, mediaType, title, imdbId, imageUrl, cast, year);
        return ResponseEntity.ok(product);
    }

    @PostMapping("/import-and-watchlist")
    @Transactional
    public ResponseEntity<Map<String, Object>> importAndWatchlist(
            @RequestParam Long userId,
            @RequestBody Map<String, Object> payload) {

        Long tmdbId = payload.get("tmdbId") != null ? Long.valueOf(payload.get("tmdbId").toString()) : 0L;
        String mediaType = (String) payload.getOrDefault("mediaType", "MOVIE");
        String title = (String) payload.get("title");
        String imdbId = (String) payload.get("imdbId");
        String imageUrl = (String) payload.get("imageUrl");
        String cast = (String) payload.get("cast");
        Integer year = payload.get("releaseYear") != null ? Integer.valueOf(payload.get("releaseYear").toString()) : null;

        Product product = tmdbService.importMedia(tmdbId, mediaType, title, imdbId, imageUrl, cast, year);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        if (!watchlistRepository.existsByUserIdAndMediaItemId(userId, product.getId())) {
            watchlistRepository.save(new WatchlistItem(user, product));
            product.setWatchlistCount(product.getWatchlistCount() + 1);
            productRepository.save(product);
            interactionRepository.save(new Interaction(user, product, InteractionType.WATCHLIST_ADD, 9.0));
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("product", product);
        response.put("message", "Imported '" + product.getTitle() + "' & added to your Watchlist! AI Concierge updated.");
        return ResponseEntity.ok(response);
    }
}
