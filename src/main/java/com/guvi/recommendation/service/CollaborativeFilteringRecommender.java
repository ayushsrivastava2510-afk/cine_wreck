package com.guvi.recommendation.service;

import com.guvi.recommendation.model.Interaction;
import com.guvi.recommendation.model.Product;
import com.guvi.recommendation.model.User;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CollaborativeFilteringRecommender {

    public static class ScoredProduct {
        private final Product product;
        private final double score; // 0.0 to 1.0
        private final String matchReason;

        public ScoredProduct(Product product, double score, String matchReason) {
            this.product = product;
            this.score = score;
            this.matchReason = matchReason;
        }

        public Product getProduct() {
            return product;
        }

        public double getScore() {
            return score;
        }

        public String getMatchReason() {
            return matchReason;
        }
    }

    /**
     * Recommends products using User-based Collaborative Filtering.
     */
    public List<ScoredProduct> recommend(Long targetUserId,
                                         List<Interaction> allInteractions,
                                         List<Product> allProducts,
                                         Set<Long> alreadyInteractedProductIds,
                                         int topKNeighbors) {
        // 1. Build User-Item Rating Matrix: Map<UserId, Map<ProductId, Double>>
        Map<Long, Map<Long, Double>> userItemMatrix = new HashMap<>();
        Map<Long, Product> productMap = new HashMap<>();
        for (Product p : allProducts) {
            productMap.put(p.getId(), p);
        }

        for (Interaction interaction : allInteractions) {
            if (interaction.getUser() == null || interaction.getProduct() == null) continue;
            Long uid = interaction.getUser().getId();
            Long pid = interaction.getProduct().getId();

            double rating = 3.0; // default implicit score
            if (interaction.getType() != null) {
                switch (interaction.getType()) {
                    case RATING:
                        rating = interaction.getRatingValue() != null ? interaction.getRatingValue() : 3.5;
                        break;
                    case PURCHASE:
                        rating = 5.0;
                        break;
                    case CLICK:
                        rating = 4.0;
                        break;
                    case VIEW:
                        rating = 3.0;
                        break;
                }
            }

            userItemMatrix.computeIfAbsent(uid, k -> new HashMap<>())
                    .merge(pid, rating, Math::max);
        }

        Map<Long, Double> targetRatings = userItemMatrix.getOrDefault(targetUserId, Collections.emptyMap());

        // If target user has no interactions, return empty so hybrid can fallback cleanly
        if (targetRatings.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. Compute similarity between target user and all other users
        Map<Long, Double> userSimilarities = new HashMap<>();
        for (Map.Entry<Long, Map<Long, Double>> entry : userItemMatrix.entrySet()) {
            Long otherUserId = entry.getKey();
            if (otherUserId.equals(targetUserId)) continue;

            double sim = computeUserSimilarity(targetRatings, entry.getValue());
            if (sim > 0.1) { // positive correlation
                userSimilarities.put(otherUserId, sim);
            }
        }

        // Sort neighbors by similarity descending
        List<Map.Entry<Long, Double>> sortedNeighbors = new ArrayList<>(userSimilarities.entrySet());
        sortedNeighbors.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        if (sortedNeighbors.size() > topKNeighbors) {
            sortedNeighbors = sortedNeighbors.subList(0, topKNeighbors);
        }

        // 3. Predict rating for unconsumed items
        Map<Long, Double> productScoreSum = new HashMap<>();
        Map<Long, Double> productSimSum = new HashMap<>();

        for (Map.Entry<Long, Double> neighbor : sortedNeighbors) {
            Long neighborId = neighbor.getKey();
            double sim = neighbor.getValue();
            Map<Long, Double> neighborRatings = userItemMatrix.get(neighborId);

            for (Map.Entry<Long, Double> itemRating : neighborRatings.entrySet()) {
                Long pid = itemRating.getKey();
                if (alreadyInteractedProductIds.contains(pid)) continue;

                double r = itemRating.getValue();
                productScoreSum.put(pid, productScoreSum.getOrDefault(pid, 0.0) + (sim * r));
                productSimSum.put(pid, productSimSum.getOrDefault(pid, 0.0) + sim);
            }
        }

        List<ScoredProduct> recommendations = new ArrayList<>();
        for (Map.Entry<Long, Double> entry : productScoreSum.entrySet()) {
            Long pid = entry.getKey();
            double totalSim = productSimSum.get(pid);
            if (totalSim <= 0) continue;

            double predictedRating = entry.getValue() / totalSim; // typically 1.0 to 5.0
            double normalizedScore = Math.min(1.0, Math.max(0.0, predictedRating / 5.0));

            Product product = productMap.get(pid);
            if (product != null) {
                int matchPercent = (int) Math.round(normalizedScore * 100);
                String reason = "Highly rated (" + String.format("%.1f", predictedRating) + "★) by " +
                        sortedNeighbors.size() + " users with similar tastes";
                recommendations.add(new ScoredProduct(product, normalizedScore, reason));
            }
        }

        recommendations.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
        return recommendations;
    }

    private double computeUserSimilarity(Map<Long, Double> userA, Map<Long, Double> userB) {
        Set<Long> commonItems = new HashSet<>(userA.keySet());
        commonItems.retainAll(userB.keySet());

        if (commonItems.isEmpty()) return 0.0;

        // Cosine similarity over ratings
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (Long itemId : commonItems) {
            double rA = userA.get(itemId);
            double rB = userB.get(itemId);
            dotProduct += rA * rB;
        }

        for (Long itemId : userA.keySet()) {
            double rA = userA.get(itemId);
            normA += rA * rA;
        }

        for (Long itemId : userB.keySet()) {
            double rB = userB.get(itemId);
            normB += rB * rB;
        }

        if (normA == 0 || normB == 0) return 0.0;
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
