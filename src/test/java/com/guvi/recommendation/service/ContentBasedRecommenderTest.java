package com.guvi.recommendation.service;

import com.guvi.recommendation.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ContentBasedRecommenderTest {

    private ContentBasedRecommender recommender;

    @BeforeEach
    void setUp() {
        recommender = new ContentBasedRecommender();
    }

    @Test
    void testRecommendBasedOnPreferencesAndWatchlist() {
        Product m1 = new Product(
                "Interstellar",
                MediaType.MOVIE,
                Arrays.asList("Sci-Fi", "Adventure"),
                "Christopher Nolan",
                Arrays.asList("Matthew McConaughey", "Anne Hathaway"),
                2014, "2010s", "USA", "English", "169 mins",
                "Wormhole space travel adventure.",
                8.7, "img1"
        );
        m1.setId(1L);

        Product m2 = new Product(
                "Pulp Fiction",
                MediaType.MOVIE,
                Arrays.asList("Crime", "Drama"),
                "Quentin Tarantino",
                Arrays.asList("John Travolta", "Samuel L. Jackson"),
                1994, "1990s", "USA", "English", "154 mins",
                "Crime mob stories.",
                8.9, "img2"
        );
        m2.setId(2L);

        // User preference: Sci-Fi, 2010s
        UserPreference preference = new UserPreference();
        preference.setPreferredCategories(Collections.singletonList("Sci-Fi"));
        preference.setPreferredEras(Collections.singletonList("2010s"));

        // User watchlisted Inception (directed by Christopher Nolan)
        Product inWatchlist = new Product(
                "Inception",
                MediaType.MOVIE,
                Arrays.asList("Sci-Fi", "Action"),
                "Christopher Nolan",
                Arrays.asList("Leonardo DiCaprio", "Cillian Murphy"),
                2010, "2010s", "USA", "English", "148 mins",
                "Dream inception.",
                8.8, "img3"
        );
        inWatchlist.setId(3L);

        WatchlistItem item = new WatchlistItem(new User(), inWatchlist);

        List<ContentBasedRecommender.ScoredProduct> results = recommender.recommend(
                preference,
                Collections.singletonList(item),
                Collections.emptyList(),
                Arrays.asList(m1, m2),
                Collections.emptySet()
        );

        assertNotNull(results);
        assertEquals(2, results.size());
        // m1 (Christopher Nolan, Sci-Fi) should rank significantly higher than m2
        assertEquals(1L, results.get(0).getProduct().getId());
        assertTrue(results.get(0).getScore() > results.get(1).getScore());
        assertTrue(results.get(0).getMatchReason().contains("Christopher Nolan") || results.get(0).getMatchReason().contains("Sci-Fi"));
    }

    @Test
    void testMediaVectorBuilding() {
        Product m = new Product(
                "Dark",
                MediaType.WEB_SERIES,
                Arrays.asList("Sci-Fi", "Mystery"),
                "Baran bo Odar",
                Arrays.asList("Louis Hofmann", "Oliver Masucci"),
                2017, "2010s", "Germany", "German", "3 Seasons",
                "German town time travel mystery.",
                8.7, "img"
        );
        Map<String, Double> vector = recommender.buildMediaVector(m);

        assertTrue(vector.containsKey("dir:baran bo odar"));
        assertTrue(vector.containsKey("gen:sci-fi"));
        assertTrue(vector.containsKey("era:2010s"));
        assertTrue(vector.containsKey("cnt:germany"));
        assertTrue(vector.containsKey("act:louis hofmann"));
    }

    @Test
    void testMinRatingFilter() {
        Product mLow = new Product("Low Rated Movie", MediaType.MOVIE, Collections.singletonList("Drama"), "Director", Collections.emptyList(), 2020, "2020s", "USA", "English", "120 mins", "A story", 6.5, "img", "tt001");
        mLow.setId(10L);

        Product mHigh = new Product("High Rated Movie", MediaType.MOVIE, Collections.singletonList("Drama"), "Director", Collections.emptyList(), 2020, "2020s", "USA", "English", "120 mins", "A story", 8.5, "img", "tt002");
        mHigh.setId(11L);

        UserPreference preference = new UserPreference();
        preference.setMinRating(8.0);

        List<ContentBasedRecommender.ScoredProduct> results = recommender.recommend(
                preference,
                Collections.emptyList(),
                Collections.emptyList(),
                Arrays.asList(mLow, mHigh),
                Collections.emptySet()
        );

        assertEquals(1, results.size());
        assertEquals(11L, results.get(0).getProduct().getId());
    }
}
