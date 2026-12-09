package com.guvi.recommendation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guvi.recommendation.dto.InteractionRequestDto;
import com.guvi.recommendation.dto.SystemSettingDto;
import com.guvi.recommendation.dto.UserPreferenceDto;
import com.guvi.recommendation.model.AlgorithmMode;
import com.guvi.recommendation.model.InteractionType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AdminAndUserApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetAndSetAdminSettings() throws Exception {
        // GET settings
        mockMvc.perform(get("/api/admin/settings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.algorithmMode").exists());

        // PUT settings
        SystemSettingDto dto = new SystemSettingDto(
                AlgorithmMode.HYBRID,
                0.60,
                0.40,
                0.15,
                8,
                3
        );

        mockMvc.perform(put("/api/admin/settings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.settings.contentWeight").value(0.60))
                .andExpect(jsonPath("$.settings.topKRecommendations").value(8));
    }

    @Test
    void testGetAdminAnalysisReport() throws Exception {
        mockMvc.perform(get("/api/admin/analysis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeUsersCount").exists())
                .andExpect(jsonPath("$.totalProductsCount").exists())
                .andExpect(jsonPath("$.diagnosticSuggestions").isArray());
    }

    @Test
    void testGetUserRecommendations() throws Exception {
        // User 2 is Alice (seeded)
        mockMvc.perform(get("/api/users/2/recommendations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void testUserPreferenceLifecycle() throws Exception {
        UserPreferenceDto dto = new UserPreferenceDto(
                2L,
                "ALL",
                Arrays.asList("Sci-Fi", "Thriller"),
                Arrays.asList("2010s", "2020s"),
                Arrays.asList("USA", "UK"),
                Collections.singletonList("English"),
                "ANY",
                8.0
        );

        mockMvc.perform(put("/api/users/2/preferences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.preferences.preferredCategories[0]").value("Sci-Fi"));
    }

    @Test
    void testWatchlistLifecycleAndAIBot() throws Exception {
        // Check watchlist
        mockMvc.perform(get("/api/users/2/watchlist"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        // Add to watchlist
        mockMvc.perform(post("/api/users/2/watchlist/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Check AI Bot Insights
        mockMvc.perform(get("/api/users/2/ai-bot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.botMessage").exists());
    }

    @Test
    void testRecordInteraction() throws Exception {
        InteractionRequestDto request = new InteractionRequestDto(
                2L,
                1L,
                InteractionType.CLICK,
                null
        );

        mockMvc.perform(post("/api/interactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void testMediaCatalogImdbAndRatingFilter() throws Exception {
        mockMvc.perform(get("/api/products").param("minRating", "9.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].rating").value(org.hamcrest.Matchers.greaterThanOrEqualTo(9.0)));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].imdbId").exists())
                .andExpect(jsonPath("$[0].imdbUrl").exists());
    }
}
