package com.guvi.recommendation.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.guvi.recommendation.model.*;
import com.guvi.recommendation.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final UserPreferenceRepository preferenceRepository;
    private final InteractionRepository interactionRepository;
    private final WatchlistItemRepository watchlistRepository;
    private final SystemSettingRepository settingRepository;
    private final RecommendationLogRepository logRepository;

    public DataInitializer(UserRepository userRepository,
                           ProductRepository productRepository,
                           UserPreferenceRepository preferenceRepository,
                           InteractionRepository interactionRepository,
                           WatchlistItemRepository watchlistRepository,
                           SystemSettingRepository settingRepository,
                           RecommendationLogRepository logRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.preferenceRepository = preferenceRepository;
        this.interactionRepository = interactionRepository;
        this.watchlistRepository = watchlistRepository;
        this.settingRepository = settingRepository;
        this.logRepository = logRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) {
            return;
        }

        // 1. Seed System Settings
        SystemSetting settings = new SystemSetting(
                AlgorithmMode.HYBRID,
                0.55, // Content & Watchlist-weighted
                0.45, // Collaborative
                0.10, // Similarity threshold
                6,    // Top 6 recommendations
                2     // Min interactions
        );
        settingRepository.save(settings);

        // 2. Seed User Personas
        User admin = new User("System Administrator", "admin@guvi.in", UserRole.ADMIN, "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150");
        User alice = new User("Alice Johnson", "alice@cinema.io", UserRole.USER, "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150");
        User bob = new User("Bob Smith", "bob@serieslover.com", UserRole.USER, "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150");
        User charlie = new User("Charlie Davis", "charlie@globifilm.org", UserRole.USER, "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150");
        User dave = new User("Dave Wilson (New User)", "dave@coldstart.com", UserRole.USER, "https://images.unsplash.com/photo-1522075469751-3a6694fb2f61?w=150");

        userRepository.saveAll(Arrays.asList(admin, alice, bob, charlie, dave));

        // 3. Seed Cinema & Web Series Catalog directly from authentic catalog.json (100% verified Amazon/IMDb CDN posters)
        loadCatalogFromJson();

        // Retrieve seeded anchor titles for persona watchlists and interactions
        Product m1 = productRepository.findByTitleIgnoreCase("Inception").orElse(null);
        Product m2 = productRepository.findByTitleIgnoreCase("Oppenheimer").orElse(null);
        Product m3 = productRepository.findByTitleIgnoreCase("Interstellar").orElse(null);
        Product m4 = productRepository.findByTitleIgnoreCase("The Dark Knight").orElse(null);
        Product m6 = productRepository.findByTitleIgnoreCase("Parasite").orElse(null);
        Product m7 = productRepository.findByTitleIgnoreCase("Memories of Murder").orElse(null);
        Product m11 = productRepository.findByTitleIgnoreCase("Pulp Fiction").orElse(null);
        Product s1 = productRepository.findByTitleIgnoreCase("Stranger Things").orElse(null);
        Product s2 = productRepository.findByTitleIgnoreCase("Breaking Bad").orElse(null);
        Product s3 = productRepository.findByTitleIgnoreCase("Better Call Saul").orElse(null);
        Product s5 = productRepository.findByTitleIgnoreCase("Squid Game").orElse(null);

        // 4. Seed User Preferences
        // Admin: Curated Taste Profile
        UserPreference adminPref = new UserPreference(
                admin, "ALL", Arrays.asList("Sci-Fi", "Thriller", "Action"),
                Arrays.asList("2010s", "2020s"), Arrays.asList("USA", "UK"),
                Arrays.asList("English"), "ANY", 8.0
        );

        // Alice: Sci-Fi / Christopher Nolan
        UserPreference alicePref = new UserPreference(
                alice, "ALL", Arrays.asList("Sci-Fi", "Thriller"),
                Arrays.asList("2010s", "2020s"), Arrays.asList("USA", "UK"),
                Arrays.asList("English"), "ANY", 8.0
        );

        // Bob: Crime & Drama Web Series (Vince Gilligan)
        UserPreference bobPref = new UserPreference(
                bob, "WEB_SERIES", Arrays.asList("Crime", "Drama"),
                Arrays.asList("2000s", "2010s"), Arrays.asList("USA"),
                Arrays.asList("English"), "LONG", 8.5
        );

        // Charlie: Global Cinema & Korean Thrillers
        UserPreference charliePref = new UserPreference(
                charlie, "ALL", Arrays.asList("Thriller", "Mystery"),
                Arrays.asList("2010s", "2020s"), Arrays.asList("South Korea", "Japan"),
                Arrays.asList("Korean", "Japanese"), "ANY", 7.5
        );

        // Dave: Fresh / Cold-Start
        UserPreference davePref = new UserPreference(
                dave, "ALL", Collections.emptyList(),
                Collections.emptyList(), Collections.emptyList(),
                Collections.emptyList(), "ANY", 7.0
        );

        preferenceRepository.saveAll(Arrays.asList(adminPref, alicePref, bobPref, charliePref, davePref));

        // 5. Seed Initial Watchlists (Crucial for AI Agent anchoring!)
        if (m1 != null && m2 != null) {
            watchlistRepository.save(new WatchlistItem(admin, m1)); // Inception
            watchlistRepository.save(new WatchlistItem(admin, m2)); // Oppenheimer
            watchlistRepository.save(new WatchlistItem(alice, m1)); // Inception
            watchlistRepository.save(new WatchlistItem(alice, m2)); // Oppenheimer
            m1.setWatchlistCount(2);
            m2.setWatchlistCount(2);
            productRepository.save(m1);
            productRepository.save(m2);
        }

        if (s2 != null) {
            watchlistRepository.save(new WatchlistItem(bob, s2)); // Breaking Bad
            s2.setWatchlistCount(1);
            productRepository.save(s2);
        }

        if (m6 != null && s5 != null) {
            watchlistRepository.save(new WatchlistItem(charlie, m6)); // Parasite
            watchlistRepository.save(new WatchlistItem(charlie, s5)); // Squid Game
            m6.setWatchlistCount(1);
            s5.setWatchlistCount(1);
            productRepository.save(m6);
            productRepository.save(s5);
        }

        // 6. Seed Historical Interactions (Ratings & Watches)
        if (m1 != null) {
            interactionRepository.save(new Interaction(alice, m1, InteractionType.WATCHED, null));
            interactionRepository.save(new Interaction(alice, m1, InteractionType.RATING, 9.5));
        }
        if (m2 != null) {
            interactionRepository.save(new Interaction(alice, m2, InteractionType.RATING, 9.0));
        }
        if (m3 != null) {
            interactionRepository.save(new Interaction(alice, m3, InteractionType.CLICK, null));
        }
        if (s1 != null) {
            interactionRepository.save(new Interaction(alice, s1, InteractionType.VIEW, null));
        }

        if (s2 != null) {
            interactionRepository.save(new Interaction(bob, s2, InteractionType.WATCHED, null));
            interactionRepository.save(new Interaction(bob, s2, InteractionType.RATING, 10.0));
        }
        if (s3 != null) {
            interactionRepository.save(new Interaction(bob, s3, InteractionType.CLICK, null));
        }
        if (m11 != null) {
            interactionRepository.save(new Interaction(bob, m11, InteractionType.VIEW, null));
        }

        if (m6 != null) {
            interactionRepository.save(new Interaction(charlie, m6, InteractionType.WATCHED, null));
            interactionRepository.save(new Interaction(charlie, m6, InteractionType.RATING, 9.0));
        }
        if (s5 != null) {
            interactionRepository.save(new Interaction(charlie, s5, InteractionType.RATING, 8.5));
        }
        if (m7 != null) {
            interactionRepository.save(new Interaction(charlie, m7, InteractionType.CLICK, null));
        }

        // Baseline Recommendation Logs
        if (m3 != null) logRepository.save(new RecommendationLog(alice, m3, 0.96, AlgorithmMode.HYBRID, "Directed by Christopher Nolan, matching titles in your watchlist"));
        if (m4 != null) logRepository.save(new RecommendationLog(alice, m4, 0.94, AlgorithmMode.HYBRID, "Directed by Christopher Nolan, matching titles in your watchlist"));
        if (s3 != null) logRepository.save(new RecommendationLog(bob, s3, 0.97, AlgorithmMode.HYBRID, "From acclaimed creator Vince Gilligan"));
        if (m7 != null) logRepository.save(new RecommendationLog(charlie, m7, 0.93, AlgorithmMode.HYBRID, "Directed by Bong Joon-ho, matching titles in your watchlist"));
    }

    private void loadCatalogFromJson() {
        try {
            ClassPathResource resource = new ClassPathResource("catalog.json");
            if (!resource.exists()) {
                return;
            }
            ObjectMapper mapper = new ObjectMapper();
            List<Map<String, Object>> items = mapper.readValue(
                    resource.getInputStream(),
                    new TypeReference<List<Map<String, Object>>>() {}
            );

            List<Product> newProducts = new ArrayList<>();
            for (Map<String, Object> map : items) {
                String title = (String) map.get("title");
                if (title == null) {
                    continue;
                }

                Optional<Product> existing = productRepository.findByTitleIgnoreCase(title);
                if (existing.isPresent()) {
                    Product p = existing.get();
                    String imageUrl = (String) map.get("imageUrl");
                    if (imageUrl != null && !imageUrl.equals(p.getImageUrl())) {
                        p.setImageUrl(imageUrl);
                        productRepository.save(p);
                    }
                    continue;
                }

                String mediaTypeStr = (String) map.getOrDefault("mediaType", "MOVIE");
                MediaType mediaType = "WEB_SERIES".equalsIgnoreCase(mediaTypeStr) ? MediaType.WEB_SERIES : MediaType.MOVIE;

                @SuppressWarnings("unchecked")
                List<String> genres = (List<String>) map.getOrDefault("genres", Collections.emptyList());
                String director = (String) map.get("director");

                @SuppressWarnings("unchecked")
                List<String> cast = (List<String>) map.getOrDefault("cast", Collections.emptyList());
                Integer releaseYear = map.get("releaseYear") != null ? ((Number) map.get("releaseYear")).intValue() : 2020;
                String era = (String) map.getOrDefault("era", "2020s");
                String country = (String) map.getOrDefault("country", "USA");
                String language = (String) map.getOrDefault("language", "English");
                String duration = (String) map.getOrDefault("duration", "120 mins");
                String description = (String) map.getOrDefault("description", "");
                Double rating = map.get("rating") != null ? ((Number) map.get("rating")).doubleValue() : 8.0;
                String imageUrl = (String) map.get("imageUrl");
                String imdbId = (String) map.get("imdbId");

                Product p = new Product(
                        title, mediaType, genres, director, cast, releaseYear, era, country,
                        language, duration, description, rating, imageUrl, imdbId
                );
                newProducts.add(p);
            }
            if (!newProducts.isEmpty()) {
                productRepository.saveAll(newProducts);
            }
        } catch (Exception e) {
            System.err.println("Warning: Could not load catalog.json: " + e.getMessage());
        }
    }
}
