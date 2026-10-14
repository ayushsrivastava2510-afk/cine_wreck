package com.guvi.recommendation.service;

import com.guvi.recommendation.model.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ContentBasedRecommender {

    private static final Set<String> STOPWORDS = new HashSet<>(Arrays.asList(
            "a", "about", "above", "after", "again", "against", "all", "am", "an", "and", "any", "are", "aren't",
            "as", "at", "be", "because", "been", "before", "being", "below", "between", "both", "but", "by",
            "can", "can't", "cannot", "could", "couldn't", "did", "didn't", "do", "does", "doesn't", "doing",
            "don't", "down", "during", "each", "few", "for", "from", "further", "had", "hadn't", "has", "hasn't",
            "have", "haven't", "having", "he", "he'd", "he'll", "he's", "her", "here", "here's", "hers", "herself",
            "him", "himself", "his", "how", "how's", "i", "i'd", "i'll", "i'm", "i've", "if", "in", "into", "is",
            "isn't", "it", "it's", "its", "itself", "let's", "me", "more", "most", "mustn't", "my", "myself",
            "no", "nor", "not", "of", "off", "on", "once", "only", "or", "other", "ought", "our", "ours",
            "ourselves", "out", "over", "own", "same", "shan't", "she", "she'd", "she'll", "she's", "should",
            "shouldn't", "so", "some", "such", "than", "that", "that's", "the", "their", "theirs", "them",
            "themselves", "then", "there", "there's", "these", "they", "they'd", "they'll", "they're", "they've",
            "this", "those", "through", "to", "too", "under", "until", "up", "very", "was", "wasn't", "we", "we'd",
            "we'll", "we're", "we've", "were", "weren't", "what", "what's", "when", "when's", "where", "where's",
            "which", "while", "who", "who's", "whom", "why", "why's", "with", "won't", "would", "wouldn't", "you",
            "you'd", "you'll", "you're", "you've", "your", "yours", "yourself", "yourselves", "film", "movie",
            "series", "story", "life", "lives", "also", "when", "into", "their", "with", "from"
    ));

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
     * Recommends movies & web series based on user preferences, watchlist, cast, director, and past interactions.
     */
    public List<ScoredProduct> recommend(UserPreference preference,
                                         List<WatchlistItem> userWatchlist,
                                         List<Interaction> userInteractions,
                                         List<Product> allProducts,
                                         Set<Long> excludedProductIds) {
        
        // Sets of directors, actors, genres, and storyline keywords anchored by Watchlist additions
        Set<String> watchlistDirectors = new HashSet<>();
        Set<String> watchlistActors = new HashSet<>();
        Set<String> watchlistGenres = new HashSet<>();
        Set<String> watchlistTitles = new HashSet<>();
        Set<String> watchlistPlotKeywords = new HashSet<>();
        Map<String, String> dirToWlTitle = new HashMap<>();
        Map<String, String> actToWlTitle = new HashMap<>();
        Map<String, String> genToWlTitle = new HashMap<>();
        Map<String, String> wordToWlTitle = new HashMap<>();
        Map<String, Integer> genreFrequency = new HashMap<>();

        if (userWatchlist != null) {
            for (WatchlistItem item : userWatchlist) {
                Product p = item.getMediaItem();
                if (p == null) continue;
                watchlistTitles.add(p.getTitle());
                if (p.getDirector() != null && !p.getDirector().trim().isEmpty()) {
                    String d = p.getDirector().trim().toLowerCase();
                    watchlistDirectors.add(d);
                    dirToWlTitle.putIfAbsent(d, p.getTitle());
                }
                if (p.getCast() != null) {
                    for (String actor : p.getCast()) {
                        String a = actor.trim().toLowerCase();
                        watchlistActors.add(a);
                        actToWlTitle.putIfAbsent(a, p.getTitle());
                    }
                }
                if (p.getGenres() != null) {
                    for (String g : p.getGenres()) {
                        String gen = g.trim().toLowerCase();
                        watchlistGenres.add(gen);
                        genToWlTitle.putIfAbsent(gen, p.getTitle());
                        genreFrequency.put(gen, genreFrequency.getOrDefault(gen, 0) + 1);
                    }
                }
                if (p.getDescription() != null) {
                    String[] words = p.getDescription().toLowerCase().split("\\W+");
                    for (String w : words) {
                        if (w.length() > 3 && !STOPWORDS.contains(w)) {
                            watchlistPlotKeywords.add(w);
                            wordToWlTitle.putIfAbsent(w, p.getTitle());
                        }
                    }
                }
            }
        }

        // 1. Build Multi-Factor User Profile Vector
        Map<String, Double> userProfileVector = new HashMap<>();

        // Add Watchlist anchors with highest priority weights
        for (String dir : watchlistDirectors) {
            addTermWeight(userProfileVector, "dir:" + dir, 5.5);
        }
        for (String act : watchlistActors) {
            addTermWeight(userProfileVector, "act:" + act, 4.2);
        }
        for (Map.Entry<String, Integer> entry : genreFrequency.entrySet()) {
            addTermWeight(userProfileVector, "gen:" + entry.getKey(), 3.5 * entry.getValue());
        }
        for (String w : watchlistPlotKeywords) {
            addTermWeight(userProfileVector, "word:" + w, 2.5);
        }

        // Add explicit preference dropdown criteria
        if (preference != null) {
            if (preference.getPreferredCategories() != null) {
                for (String cat : preference.getPreferredCategories()) {
                    if (cat != null && !cat.trim().isEmpty() && !cat.equalsIgnoreCase("ALL")) {
                        addTermWeight(userProfileVector, "gen:" + cat.trim().toLowerCase(), 4.0);
                    }
                }
            }
            if (preference.getPreferredEras() != null) {
                for (String era : preference.getPreferredEras()) {
                    if (era != null && !era.trim().isEmpty() && !era.equalsIgnoreCase("ALL")) {
                        addTermWeight(userProfileVector, "era:" + era.trim().toLowerCase(), 2.8);
                    }
                }
            }
            if (preference.getPreferredCountries() != null) {
                for (String country : preference.getPreferredCountries()) {
                    if (country != null && !country.trim().isEmpty() && !country.equalsIgnoreCase("ALL")) {
                        addTermWeight(userProfileVector, "cnt:" + country.trim().toLowerCase(), 2.5);
                    }
                }
            }
            if (preference.getPreferredLanguages() != null) {
                for (String lang : preference.getPreferredLanguages()) {
                    if (lang != null && !lang.trim().isEmpty() && !lang.equalsIgnoreCase("ALL")) {
                        addTermWeight(userProfileVector, "lng:" + lang.trim().toLowerCase(), 2.5);
                    }
                }
            }
            if (preference.getPreferredDuration() != null && !preference.getPreferredDuration().equalsIgnoreCase("ANY")) {
                addTermWeight(userProfileVector, "dur:" + preference.getPreferredDuration().toLowerCase(), 2.0);
            }
        }

        // Add past watched and high-rated items
        if (userInteractions != null) {
            for (Interaction interaction : userInteractions) {
                Product p = interaction.getProduct();
                if (p == null) continue;

                double interactionWeight = 1.0;
                if (interaction.getType() == InteractionType.RATING) {
                    double r = interaction.getRatingValue() != null ? interaction.getRatingValue() : 7.0;
                    interactionWeight = (r / 10.0) * 3.0; // Up to 3.0 weight
                } else if (interaction.getType() == InteractionType.WATCHED) {
                    interactionWeight = 2.5;
                } else if (interaction.getType() == InteractionType.CLICK) {
                    interactionWeight = 1.2;
                }

                if (p.getDirector() != null) {
                    addTermWeight(userProfileVector, "dir:" + p.getDirector().toLowerCase(), interactionWeight * 1.5);
                }
                if (p.getCast() != null) {
                    for (String actor : p.getCast()) {
                        addTermWeight(userProfileVector, "act:" + actor.toLowerCase(), interactionWeight * 1.2);
                    }
                }
                if (p.getGenres() != null) {
                    for (String g : p.getGenres()) {
                        addTermWeight(userProfileVector, "gen:" + g.toLowerCase(), interactionWeight);
                    }
                }
            }
        }

        List<ScoredProduct> scoredList = new ArrayList<>();

        for (Product media : allProducts) {
            if (excludedProductIds != null && excludedProductIds.contains(media.getId())) {
                continue;
            }

            // Check MediaType Filter (MOVIE vs WEB_SERIES)
            if (preference != null && preference.getPreferredMediaType() != null
                    && !preference.getPreferredMediaType().equalsIgnoreCase("ALL")) {
                if (!media.getMediaType().name().equalsIgnoreCase(preference.getPreferredMediaType())) {
                    continue; // Skip non-matching media type
                }
            }

            // Check Minimum IMDb Rating Filter
            if (preference != null && preference.getMinRating() != null && preference.getMinRating() > 0) {
                if (media.getRating() != null && media.getRating() < preference.getMinRating()) {
                    continue; // Skip titles below user's minimum IMDb rating preference
                }
            }

            // Build Media Feature Vector
            Map<String, Double> mediaVector = buildMediaVector(media);

            // Compute Cosine Similarity
            double similarity = computeCosineSimilarity(userProfileVector, mediaVector);

            // Direct Director and Actor boost
            double directBoost = 0.0;
            String matchedDirector = null;
            List<String> matchedActors = new ArrayList<>();
            List<String> matchedPlotWords = new ArrayList<>();

            if (media.getDirector() != null && watchlistDirectors.contains(media.getDirector().toLowerCase())) {
                directBoost += 0.35;
                matchedDirector = media.getDirector();
            }

            if (media.getCast() != null) {
                for (String act : media.getCast()) {
                    if (watchlistActors.contains(act.toLowerCase())) {
                        directBoost += 0.20;
                        matchedActors.add(act);
                    }
                }
            }

            if (media.getDescription() != null) {
                String[] words = media.getDescription().toLowerCase().split("\\W+");
                for (String w : words) {
                    if (w.length() > 3 && !STOPWORDS.contains(w) && watchlistPlotKeywords.contains(w)) {
                        matchedPlotWords.add(w);
                    }
                }
                if (!matchedPlotWords.isEmpty()) {
                    directBoost += Math.min(0.25, matchedPlotWords.size() * 0.08);
                }
            }

            // High IMDb rating boost
            double ratingBoost = (media.getRating() != null ? media.getRating() : 8.0) / 10.0 * 0.15;
            double finalScore = Math.min(0.99, Math.max(0.40, similarity * 0.65 + directBoost + ratingBoost));

            // Generate contextual AI reasoning
            String reason = buildCinemaExplanation(media, matchedDirector, matchedActors, matchedPlotWords, watchlistTitles, userProfileVector,
                    dirToWlTitle, actToWlTitle, genToWlTitle, wordToWlTitle);

            scoredList.add(new ScoredProduct(media, finalScore, reason));
        }

        scoredList.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
        return scoredList;
    }

    public Map<String, Double> buildMediaVector(Product media) {
        Map<String, Double> vector = new HashMap<>();

        if (media.getDirector() != null) {
            addTermWeight(vector, "dir:" + media.getDirector().toLowerCase(), 4.0);
        }
        if (media.getCast() != null) {
            for (String actor : media.getCast()) {
                addTermWeight(vector, "act:" + actor.toLowerCase(), 2.8);
            }
        }
        if (media.getGenres() != null) {
            for (String g : media.getGenres()) {
                addTermWeight(vector, "gen:" + g.toLowerCase(), 2.5);
            }
        }
        if (media.getEra() != null) {
            addTermWeight(vector, "era:" + media.getEra().toLowerCase(), 1.8);
        }
        if (media.getCountry() != null) {
            addTermWeight(vector, "cnt:" + media.getCountry().toLowerCase(), 1.6);
        }
        if (media.getLanguage() != null) {
            addTermWeight(vector, "lng:" + media.getLanguage().toLowerCase(), 1.6);
        }

        // Duration category
        if (media.getDuration() != null) {
            String dur = media.getDuration().toLowerCase();
            if (dur.contains("season")) {
                addTermWeight(vector, "dur:long", 1.5);
            } else {
                int mins = parseMinutes(media.getDuration());
                if (mins < 100) addTermWeight(vector, "dur:short", 1.5);
                else if (mins <= 140) addTermWeight(vector, "dur:medium", 1.5);
                else addTermWeight(vector, "dur:long", 1.5);
            }
        }

        // Plot keywords
        if (media.getDescription() != null) {
            String[] words = media.getDescription().toLowerCase().split("\\W+");
            for (String w : words) {
                if (w.length() > 4) {
                    addTermWeight(vector, "word:" + w, 0.4);
                }
            }
        }

        return vector;
    }

    private int parseMinutes(String dur) {
        try {
            String num = dur.replaceAll("[^0-9]", "");
            return num.isEmpty() ? 120 : Integer.parseInt(num);
        } catch (Exception e) {
            return 120;
        }
    }

    private double computeCosineSimilarity(Map<String, Double> vecA, Map<String, Double> vecB) {
        if (vecA.isEmpty() || vecB.isEmpty()) return 0.0;

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (double v : vecA.values()) normA += v * v;
        for (Map.Entry<String, Double> entry : vecB.entrySet()) {
            double vB = entry.getValue();
            normB += vB * vB;
            if (vecA.containsKey(entry.getKey())) {
                dotProduct += vecA.get(entry.getKey()) * vB;
            }
        }

        if (normA == 0 || normB == 0) return 0.0;
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private void addTermWeight(Map<String, Double> map, String term, double weight) {
        map.put(term, map.getOrDefault(term, 0.0) + weight);
    }

    private String buildCinemaExplanation(Product media, String matchedDirector, List<String> matchedActors,
                                          List<String> matchedPlotWords, Set<String> watchlistTitles, Map<String, Double> userVector,
                                          Map<String, String> dirToWlTitle, Map<String, String> actToWlTitle,
                                          Map<String, String> genToWlTitle, Map<String, String> wordToWlTitle) {
        if (matchedDirector != null) {
            String ref = dirToWlTitle.get(matchedDirector.toLowerCase());
            return ref != null
                    ? "Director Match: Directed by " + matchedDirector + " (similar to '" + ref + "' in your watchlist)"
                    : "Directed by " + matchedDirector + ", matching directors in your watchlist";
        }
        if (matchedActors != null && !matchedActors.isEmpty()) {
            String actor = matchedActors.get(0);
            String ref = actToWlTitle.get(actor.toLowerCase());
            return ref != null
                    ? "Star Cast Match: Features " + actor + " (similar to '" + ref + "' in your watchlist)"
                    : "Features " + actor + ", from your watchlist & favorite cast";
        }
        if (matchedPlotWords != null && matchedPlotWords.size() >= 2) {
            String kw = matchedPlotWords.get(0);
            String ref = wordToWlTitle.get(kw.toLowerCase());
            String themeStr = matchedPlotWords.get(0) + " & " + matchedPlotWords.get(1);
            return ref != null
                    ? "Storyline Synergy: Shares '" + themeStr + "' themes with '" + ref + "' in your watchlist"
                    : "Storyline Synergy: Features narrative themes of " + themeStr;
        }
        if (media.getGenres() != null && !media.getGenres().isEmpty()) {
            for (String g : media.getGenres()) {
                String ref = genToWlTitle.get(g.toLowerCase());
                if (ref != null) {
                    return "Genre Synergy: Shared " + g + " style (matches '" + ref + "' in your watchlist)";
                }
            }
        }
        if (matchedPlotWords != null && !matchedPlotWords.isEmpty()) {
            String kw = matchedPlotWords.get(0);
            String ref = wordToWlTitle.get(kw.toLowerCase());
            return ref != null
                    ? "Storyline Echo: Narrative resembles '" + ref + "' (" + kw + " themes)"
                    : "Storyline Echo: Features '" + kw + "' elements matching your watchlist";
        }
        if (media.getDirector() != null && userVector.containsKey("dir:" + media.getDirector().toLowerCase())) {
            return "From acclaimed director " + media.getDirector();
        }
        if (media.getGenres() != null && !media.getGenres().isEmpty()) {
            for (String g : media.getGenres()) {
                if (userVector.containsKey("gen:" + g.toLowerCase())) {
                    return "Matches your interest in " + g + " (" + media.getEra() + ", " + media.getCountry() + ")";
                }
            }
        }
        return "Critically acclaimed " + (media.getMediaType() == MediaType.MOVIE ? "movie" : "series") +
                " (" + media.getRating() + "★ IMDb) with high audience engagement";
    }
}
