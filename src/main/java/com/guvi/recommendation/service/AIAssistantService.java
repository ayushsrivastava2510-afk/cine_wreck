package com.guvi.recommendation.service;

import com.guvi.recommendation.model.*;
import com.guvi.recommendation.repository.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AIAssistantService {

    private final WatchlistItemRepository watchlistRepository;
    private final UserPreferenceRepository preferenceRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public AIAssistantService(WatchlistItemRepository watchlistRepository,
                              UserPreferenceRepository preferenceRepository,
                              ProductRepository productRepository,
                              UserRepository userRepository) {
        this.watchlistRepository = watchlistRepository;
        this.preferenceRepository = preferenceRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public Map<String, Object> generateBotInsights(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        List<WatchlistItem> watchlist = watchlistRepository.findByUserIdOrderByAddedAtDesc(userId);
        UserPreference pref = preferenceRepository.findByUserId(userId).orElse(null);

        Map<String, Object> response = new HashMap<>();

        if (watchlist.isEmpty()) {
            String greeting = "Hello " + user.getName().split(" ")[0] + "! I'm your Cinema AI Concierge. ";
            String advice = (pref != null && pref.getPreferredCategories() != null && !pref.getPreferredCategories().isEmpty())
                    ? "Based on your interest in " + String.join(", ", pref.getPreferredCategories()) + ", choose a title below and add it to your Watchlist to start training your personalized recommendation graph!"
                    : "Add any movie or series to your Watchlist using the '+ Watchlist' button below, and I will tailor suggestions matching its director, actors, and genre!";
            response.put("status", "COLD_START");
            response.put("botMessage", greeting + advice);
            response.put("watchlistCount", 0);
            response.put("topDirectors", Collections.emptyList());
            response.put("topCast", Collections.emptyList());
            return response;
        }

        // Extract key directors and cast from watchlist
        Map<String, Long> directorCounts = new HashMap<>();
        Map<String, Long> castCounts = new HashMap<>();
        Map<String, Long> genreCounts = new HashMap<>();

        for (WatchlistItem item : watchlist) {
            Product p = item.getMediaItem();
            if (p != null) {
                if (p.getDirector() != null) {
                    directorCounts.put(p.getDirector(), directorCounts.getOrDefault(p.getDirector(), 0L) + 1);
                }
                if (p.getCast() != null) {
                    for (String act : p.getCast()) {
                        castCounts.put(act, castCounts.getOrDefault(act, 0L) + 1);
                    }
                }
                if (p.getGenres() != null) {
                    for (String g : p.getGenres()) {
                        genreCounts.put(g, genreCounts.getOrDefault(g, 0L) + 1);
                    }
                }
            }
        }

        String topDirector = directorCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElse(null);

        String topActor = castCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElse(null);

        List<String> topGenres = genreCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(2)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        List<String> recentWatchlistTitles = watchlist.stream()
                .map(w -> w.getMediaItem() != null ? w.getMediaItem().getTitle() : null)
                .filter(Objects::nonNull)
                .limit(3)
                .collect(Collectors.toList());

        StringBuilder botMessage = new StringBuilder();
        botMessage.append("🤖 **Cinema AI Agent**: I analyzed your watchlist (")
                .append(watchlist.size())
                .append(" title").append(watchlist.size() == 1 ? "" : "s");
        if (!recentWatchlistTitles.isEmpty()) {
            botMessage.append(": ").append(String.join(", ", recentWatchlistTitles));
            if (watchlist.size() > 3) botMessage.append(", ...");
        }
        botMessage.append("). ");

        if (topDirector != null && directorCounts.get(topDirector) >= 1) {
            botMessage.append("You have strong affinity for **").append(topDirector).append("**! ");
        }

        if (topActor != null && castCounts.get(topActor) >= 1) {
            botMessage.append("Featuring favorite star **").append(topActor).append("**. ");
        }

        if (!topGenres.isEmpty()) {
            botMessage.append("Your taste leans heavily toward **").append(String.join(" & ", topGenres)).append("**. ");
        }

        botMessage.append("Your feed below is dynamically tuned with recommendations similar to the titles in your watchlist!");

        response.put("status", "ACTIVE");
        response.put("botMessage", botMessage.toString());
        response.put("watchlistCount", watchlist.size());
        response.put("topDirector", topDirector);
        response.put("topActor", topActor);
        response.put("topGenres", topGenres);

        return response;
    }
}
