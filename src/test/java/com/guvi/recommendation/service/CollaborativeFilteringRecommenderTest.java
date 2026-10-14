package com.guvi.recommendation.service;

import com.guvi.recommendation.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class CollaborativeFilteringRecommenderTest {

    private CollaborativeFilteringRecommender recommender;

    @BeforeEach
    void setUp() {
        recommender = new CollaborativeFilteringRecommender();
    }

    @Test
    void testCollaborativeRecommendationWithPeerRatings() {
        User user1 = new User("Alice", "alice@test.com", UserRole.USER, null);
        user1.setId(1L);
        User user2 = new User("Bob", "bob@test.com", UserRole.USER, null);
        user2.setId(2L);

        Product m1 = new Product(
                "Inception", MediaType.MOVIE, Collections.singletonList("Sci-Fi"),
                "Christopher Nolan", Collections.singletonList("Leonardo DiCaprio"),
                2010, "2010s", "USA", "English", "148 mins", "Dream", 8.8, null
        );
        m1.setId(10L);

        Product m2 = new Product(
                "Breaking Bad", MediaType.WEB_SERIES, Collections.singletonList("Crime"),
                "Vince Gilligan", Collections.singletonList("Bryan Cranston"),
                2008, "2000s", "USA", "English", "5 Seasons", "Meth", 9.5, null
        );
        m2.setId(20L);

        // Both user1 and user2 rated m1 with 5.0
        Interaction i1 = new Interaction(user1, m1, InteractionType.RATING, 5.0);
        Interaction i2 = new Interaction(user2, m1, InteractionType.RATING, 5.0);

        // user2 also rated m2 with 5.0
        Interaction i3 = new Interaction(user2, m2, InteractionType.RATING, 5.0);

        List<Interaction> interactions = Arrays.asList(i1, i2, i3);
        List<Product> products = Arrays.asList(m1, m2);

        // Recommend for user1 (who has not interacted with m2 yet)
        List<CollaborativeFilteringRecommender.ScoredProduct> recs = recommender.recommend(
                1L,
                interactions,
                products,
                Collections.singleton(10L), // already interacted with m1
                5
        );

        assertNotNull(recs);
        assertFalse(recs.isEmpty());
        assertEquals(20L, recs.get(0).getProduct().getId());
        assertTrue(recs.get(0).getScore() > 0.5);
    }
}
