package com.guvi.recommendation.controller;

import com.guvi.recommendation.dto.AnalysisReportDto;
import com.guvi.recommendation.dto.SystemSettingDto;
import com.guvi.recommendation.dto.UserSummaryDto;
import com.guvi.recommendation.model.SystemSetting;
import com.guvi.recommendation.model.User;
import com.guvi.recommendation.model.UserPreference;
import com.guvi.recommendation.repository.InteractionRepository;
import com.guvi.recommendation.repository.SystemSettingRepository;
import com.guvi.recommendation.repository.UserPreferenceRepository;
import com.guvi.recommendation.repository.UserRepository;
import com.guvi.recommendation.service.EffectivenessAnalysisService;
import com.guvi.recommendation.service.HybridRecommenderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminApiController {

    private final SystemSettingRepository settingRepository;
    private final HybridRecommenderService hybridRecommenderService;
    private final EffectivenessAnalysisService analysisService;
    private final UserRepository userRepository;
    private final UserPreferenceRepository preferenceRepository;
    private final InteractionRepository interactionRepository;

    public AdminApiController(SystemSettingRepository settingRepository,
                              HybridRecommenderService hybridRecommenderService,
                              EffectivenessAnalysisService analysisService,
                              UserRepository userRepository,
                              UserPreferenceRepository preferenceRepository,
                              InteractionRepository interactionRepository) {
        this.settingRepository = settingRepository;
        this.hybridRecommenderService = hybridRecommenderService;
        this.analysisService = analysisService;
        this.userRepository = userRepository;
        this.preferenceRepository = preferenceRepository;
        this.interactionRepository = interactionRepository;
    }

    /**
     * Admin Functionality: System Settings Management - Retrieve current settings
     */
    @GetMapping("/settings")
    public ResponseEntity<SystemSetting> getSettings() {
        return ResponseEntity.ok(hybridRecommenderService.getEffectiveSettings());
    }

    /**
     * Admin Functionality: System Settings Management - Update parameters
     * Input: Settings (recommendation criteria, algorithm parameters)
     * Output: Confirmation of successful setting updates
     */
    @PutMapping("/settings")
    public ResponseEntity<Map<String, Object>> updateSettings(@RequestBody SystemSettingDto dto) {
        SystemSetting current = hybridRecommenderService.getEffectiveSettings();

        if (dto.getAlgorithmMode() != null) {
            current.setAlgorithmMode(dto.getAlgorithmMode());
        }
        if (dto.getContentWeight() != null) {
            current.setContentWeight(dto.getContentWeight());
        }
        if (dto.getCollaborativeWeight() != null) {
            current.setCollaborativeWeight(dto.getCollaborativeWeight());
        }
        if (dto.getSimilarityThreshold() != null) {
            current.setSimilarityThreshold(dto.getSimilarityThreshold());
        }
        if (dto.getTopKRecommendations() != null) {
            current.setTopKRecommendations(dto.getTopKRecommendations());
        }
        if (dto.getMinInteractionsRequired() != null) {
            current.setMinInteractionsRequired(dto.getMinInteractionsRequired());
        }
        current.setLastUpdated(LocalDateTime.now());

        SystemSetting saved = settingRepository.save(current);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "System settings and algorithm parameters successfully updated!");
        response.put("settings", saved);

        return ResponseEntity.ok(response);
    }

    /**
     * Admin Functionality: Recommendation Effectiveness Analysis
     * Input: Recommendation data
     * Output: Performance reports and statistics
     */
    @GetMapping("/analysis")
    public ResponseEntity<AnalysisReportDto> getRecommendationAnalysis() {
        AnalysisReportDto report = analysisService.generateAnalysisReport();
        return ResponseEntity.ok(report);
    }

    /**
     * Admin Functionality: User Profiles Management
     */
    @GetMapping("/users")
    public ResponseEntity<List<UserSummaryDto>> getUserProfiles() {
        List<User> users = userRepository.findAll();
        List<UserSummaryDto> summaries = new ArrayList<>();

        for (User u : users) {
            UserPreference pref = preferenceRepository.findByUserId(u.getId()).orElse(null);
            long interactionCount = interactionRepository.findByUserId(u.getId()).size();

            summaries.add(new UserSummaryDto(
                    u.getId(),
                    u.getName(),
                    u.getEmail(),
                    u.getRole(),
                    u.getAvatarUrl(),
                    pref != null ? pref.getPreferredCategories() : Collections.emptyList(),
                    pref != null ? pref.getPreferredTags() : Collections.emptyList(),
                    interactionCount
            ));
        }

        return ResponseEntity.ok(summaries);
    }
}
