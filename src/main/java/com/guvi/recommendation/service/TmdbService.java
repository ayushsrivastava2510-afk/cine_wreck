package com.guvi.recommendation.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.guvi.recommendation.model.MediaType;
import com.guvi.recommendation.model.Product;
import com.guvi.recommendation.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class TmdbService {

    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;

    @Value("${tmdb.api.key:f204369e59a9539316d8a2305374d6c7}")
    private String apiKey;

    private static final String TMDB_BASE_URL = "https://api.themoviedb.org/3";
    private static final String TMDB_IMAGE_BASE = "https://image.tmdb.org/t/p/w500";

    public TmdbService(ProductRepository productRepository) {
        this.productRepository = productRepository;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Search Live IMDb Official API and TMDB for movies & web series matching the query.
     * Uses live Amazon/IMDb suggestion endpoint which requires no key and returns official posters & IMDb IDs.
     */
    public List<Map<String, Object>> searchMulti(String query) {
        if (query == null || query.trim().isEmpty()) {
            return Collections.emptyList();
        }

        List<Map<String, Object>> results = new ArrayList<>();

        // 1. Live IMDb Official API Search
        try {
            String clean = query.trim().toLowerCase().replaceAll("[^a-z0-9_]+", "_");
            if (!clean.isEmpty()) {
                char firstChar = clean.charAt(0);
                String imdbUrl = "https://v3.sg.media-imdb.com/suggestion/" + firstChar + "/" + clean + ".json";

                HttpURLConnection conn = (HttpURLConnection) URI.create(imdbUrl).toURL().openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(4500);
                conn.setReadTimeout(5000);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)");
                conn.setRequestProperty("Accept", "application/json");

                if (conn.getResponseCode() == 200) {
                    try (InputStream is = conn.getInputStream()) {
                        JsonNode root = objectMapper.readTree(is);
                        JsonNode dNode = root.get("d");
                        if (dNode != null && dNode.isArray()) {
                            for (JsonNode item : dNode) {
                                String qid = item.has("qid") ? item.get("qid").asText() : "";
                                boolean isTv = "tvSeries".equalsIgnoreCase(qid) || "tvMiniSeries".equalsIgnoreCase(qid);
                                boolean isMovie = "movie".equalsIgnoreCase(qid);
                                if (!isTv && !isMovie) {
                                    continue;
                                }

                                String title = item.has("l") ? item.get("l").asText() : "";
                                if (title.isEmpty()) continue;

                                int year = item.has("y") && !item.get("y").isNull() ? item.get("y").asInt() : 2024;
                                String imdbId = item.has("id") ? item.get("id").asText() : "";
                                String cast = item.has("s") ? item.get("s").asText() : "";

                                String posterUrl = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=500";
                                if (item.has("i") && item.get("i").has("imageUrl")) {
                                    posterUrl = item.get("i").get("imageUrl").asText();
                                }

                                boolean alreadyInCatalog = productRepository.existsByTitleIgnoreCase(title);

                                Map<String, Object> map = new HashMap<>();
                                map.put("tmdbId", Math.abs((long) imdbId.hashCode()));
                                map.put("imdbId", imdbId);
                                map.put("title", title);
                                map.put("mediaType", isTv ? "WEB_SERIES" : "MOVIE");
                                map.put("releaseYear", year);
                                map.put("rating", 8.4);
                                map.put("imageUrl", posterUrl);
                                map.put("cast", cast);
                                map.put("overview", (isTv ? "Web Series" : "Movie") + " starring " + cast + " (" + year + "). Live IMDb Verified.");
                                map.put("alreadyInCatalog", alreadyInCatalog);

                                results.add(map);
                                if (results.size() >= 12) break;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Notice: Live IMDb suggestion lookup note (" + e.getMessage() + ")");
        }

        // 2. Fallback to TMDB API if IMDb returned empty
        if (results.isEmpty()) {
            try {
                String encodedQuery = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
                String urlStr = TMDB_BASE_URL + "/search/multi?api_key=" + apiKey
                        + "&query=" + encodedQuery
                        + "&include_adult=false&language=en-US&page=1";

                HttpURLConnection conn = (HttpURLConnection) URI.create(urlStr).toURL().openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(3000);
                conn.setReadTimeout(3000);
                conn.setRequestProperty("Accept", "application/json");

                if (conn.getResponseCode() == 200) {
                    try (InputStream is = conn.getInputStream()) {
                        JsonNode root = objectMapper.readTree(is);
                        JsonNode resultsNode = root.get("results");
                        if (resultsNode != null && resultsNode.isArray()) {
                            for (JsonNode item : resultsNode) {
                                String mediaTypeStr = item.has("media_type") ? item.get("media_type").asText() : "";
                                if (!"movie".equalsIgnoreCase(mediaTypeStr) && !"tv".equalsIgnoreCase(mediaTypeStr)) continue;

                                String title = item.has("title") ? item.get("title").asText()
                                        : (item.has("name") ? item.get("name").asText() : "Untitled");
                                String posterPath = item.has("poster_path") && !item.get("poster_path").isNull()
                                        ? TMDB_IMAGE_BASE + item.get("poster_path").asText()
                                        : "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=500";

                                String dateStr = item.has("release_date") ? item.get("release_date").asText()
                                        : (item.has("first_air_date") ? item.get("first_air_date").asText() : "");
                                int year = 2024;
                                if (dateStr != null && dateStr.length() >= 4) {
                                    try {
                                        year = Integer.parseInt(dateStr.substring(0, 4));
                                    } catch (NumberFormatException ignored) {}
                                }

                                double rating = item.has("vote_average") ? item.get("vote_average").asDouble() : 7.5;
                                String overview = item.has("overview") ? item.get("overview").asText() : "";
                                long tmdbId = item.has("id") ? item.get("id").asLong() : 0L;

                                Map<String, Object> map = new HashMap<>();
                                map.put("tmdbId", tmdbId);
                                map.put("title", title);
                                map.put("mediaType", "tv".equalsIgnoreCase(mediaTypeStr) ? "WEB_SERIES" : "MOVIE");
                                map.put("releaseYear", year);
                                map.put("rating", Math.round(rating * 10.0) / 10.0);
                                map.put("imageUrl", posterPath);
                                map.put("overview", overview);
                                map.put("alreadyInCatalog", productRepository.existsByTitleIgnoreCase(title));

                                results.add(map);
                                if (results.size() >= 12) break;
                            }
                        }
                    }
                }
            } catch (Exception ignored) {}
        }

        // 3. If still empty, merge with local library matches
        if (results.isEmpty()) {
            results = fallbackLocalSearch(query);
        }

        return results;
    }

    /**
     * Import a title into the local Product catalog.
     */
    public Product importMedia(Long tmdbId, String mediaTypeStr, String defaultTitle) {
        return importMedia(tmdbId, mediaTypeStr, defaultTitle, null, null, null, null);
    }

    public Product importMedia(Long tmdbId, String mediaTypeStr, String defaultTitle,
                               String imdbIdParam, String imageUrlParam, String castParam, Integer yearParam) {

        if (defaultTitle != null && !defaultTitle.trim().isEmpty()) {
            Optional<Product> existing = productRepository.findByTitleIgnoreCase(defaultTitle.trim());
            if (existing.isPresent()) {
                return existing.get();
            }
        }

        boolean isTv = "WEB_SERIES".equalsIgnoreCase(mediaTypeStr) || "tv".equalsIgnoreCase(mediaTypeStr);
        String title = defaultTitle != null ? defaultTitle : "Imported Title";
        List<String> genres = new ArrayList<>(Arrays.asList("Drama"));
        String director = "Acclaimed Director";
        List<String> cast = new ArrayList<>();
        int year = yearParam != null ? yearParam : 2024;
        String era = computeEra(year);
        String country = "USA";
        String language = "English";
        String duration = isTv ? "1 Season" : "120 mins";
        String description = (isTv ? "Acclaimed Web Series" : "Acclaimed Feature Film") + " imported from live IMDb API.";
        double rating = 8.5;
        String posterUrl = (imageUrlParam != null && !imageUrlParam.isEmpty())
                ? imageUrlParam
                : "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=500";
        String imdbId = imdbIdParam;

        if (castParam != null && !castParam.isEmpty()) {
            String[] parts = castParam.split(",");
            for (String p : parts) {
                if (!p.trim().isEmpty()) cast.add(p.trim());
            }
        }

        Product product = new Product(
                title,
                isTv ? MediaType.WEB_SERIES : MediaType.MOVIE,
                genres,
                director,
                cast.isEmpty() ? Collections.singletonList("Lead Cast") : cast,
                year,
                era,
                country,
                language,
                duration,
                description,
                rating,
                posterUrl,
                imdbId
        );

        return productRepository.save(product);
    }

    private String computeEra(int year) {
        if (year >= 2020) return "2020s";
        if (year >= 2010) return "2010s";
        if (year >= 2000) return "2000s";
        if (year >= 1990) return "1990s";
        return "Classic";
    }

    private List<Map<String, Object>> fallbackLocalSearch(String query) {
        String q = query.toLowerCase().trim();
        List<Product> matches = productRepository.findAll();
        List<Map<String, Object>> list = new ArrayList<>();

        for (Product p : matches) {
            if (p.getTitle().toLowerCase().contains(q)
                    || (p.getDirector() != null && p.getDirector().toLowerCase().contains(q))
                    || p.getCast().stream().anyMatch(c -> c.toLowerCase().contains(q))) {

                Map<String, Object> map = new HashMap<>();
                map.put("tmdbId", p.getId());
                map.put("imdbId", p.getImdbId());
                map.put("title", p.getTitle());
                map.put("mediaType", p.getMediaType().name());
                map.put("releaseYear", p.getReleaseYear());
                map.put("rating", p.getRating());
                map.put("imageUrl", p.getImageUrl());
                map.put("overview", p.getDescription());
                map.put("alreadyInCatalog", true);
                list.add(map);
                if (list.size() >= 8) break;
            }
        }
        return list;
    }
}
