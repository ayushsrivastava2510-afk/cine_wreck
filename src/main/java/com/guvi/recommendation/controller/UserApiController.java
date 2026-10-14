package com.guvi.recommendation.controller;

import com.guvi.recommendation.dto.InteractionRequestDto;
import com.guvi.recommendation.dto.RecommendationResponseDto;
import com.guvi.recommendation.dto.UserPreferenceDto;
import com.guvi.recommendation.model.*;
import com.guvi.recommendation.repository.InteractionRepository;
import com.guvi.recommendation.repository.ProductRepository;
import com.guvi.recommendation.repository.RecommendationLogRepository;
import com.guvi.recommendation.repository.UserRepository;
import com.guvi.recommendation.service.HybridRecommenderService;
import com.guvi.recommendation.service.PreferenceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class UserApiController {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final InteractionRepository interactionRepository;
    private final RecommendationLogRepository logRepository;
    private final HybridRecommenderService recommenderService;
    private final PreferenceService preferenceService;

    public UserApiController(UserRepository userRepository,
                             ProductRepository productRepository,
                             InteractionRepository interactionRepository,
                             RecommendationLogRepository logRepository,
                             HybridRecommenderService recommenderService,
                             PreferenceService preferenceService) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.interactionRepository = interactionRepository;
        this.logRepository = logRepository;
        this.recommenderService = recommenderService;
        this.preferenceService = preferenceService;
    }

    /**
     * Retrieve all available user personas for demo switcher
     */
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    /**
     * User Authentication & Profile Registration
     * Input: Full Name and Email ID
     * Output: Authenticated user entity, creating a new profile if not previously registered
     */
    @PostMapping("/auth/signin")
    public ResponseEntity<Map<String, Object>> signIn(@RequestBody Map<String, String> payload) {
        String name = payload.get("name");
        String email = payload.get("email");

        if (email == null || email.trim().isEmpty()) {
            Map<String, Object> err = new HashMap<>();
            err.put("success", false);
            err.put("error", "Email ID is required");
            return ResponseEntity.badRequest().body(err);
        }

        String cleanEmail = email.trim().toLowerCase();
        Optional<User> existingUser = userRepository.findByEmail(cleanEmail);

        Map<String, Object> response = new HashMap<>();

        if (existingUser.isPresent()) {
            User user = existingUser.get();
            if (name != null && !name.trim().isEmpty() && !name.trim().equalsIgnoreCase(user.getName())) {
                user.setName(name.trim());
            }
            user.setRole(UserRole.ADMIN);
            userRepository.save(user);
            response.put("success", true);
            response.put("isNewUser", false);
            response.put("user", user);
            response.put("message", "Welcome back, Admin " + user.getName() + "!");
            return ResponseEntity.ok(response);
        } else {
            String fullName = (name != null && !name.trim().isEmpty()) ? name.trim() : cleanEmail.split("@")[0];
            String avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150";
            User newUser = new User(fullName, cleanEmail, UserRole.ADMIN, avatarUrl);
            newUser = userRepository.save(newUser);

            // Create initial preference profile
            preferenceService.updatePreference(newUser.getId(), new UserPreferenceDto(
                    newUser.getId(), "ALL", Collections.emptyList(),
                    Collections.emptyList(), Collections.emptyList(),
                    Collections.emptyList(), "ANY", 0.0
            ));

            response.put("success", true);
            response.put("isNewUser", true);
            response.put("user", newUser);
            response.put("message", "Welcome Admin " + newUser.getName() + "! Your administrator profile & personal watchlist are ready.");
            return ResponseEntity.ok(response);
        }
    }

    /**
     * User Functionality: Personalized Recommendations
     * Input: User behavior and preferences (via userId)
     * Output: Suggested products or content with match score and reasoning
     */
    @GetMapping("/users/{userId}/recommendations")
    public ResponseEntity<List<RecommendationResponseDto>> getPersonalizedRecommendations(
            @PathVariable Long userId,
            @RequestParam(required = false, defaultValue = "35") Integer limit) {
        List<RecommendationResponseDto> recommendations = recommenderService.getPersonalizedRecommendations(userId, limit != null ? limit : 35);
        return ResponseEntity.ok(recommendations);
    }

    /**
     * User Functionality: Preference Management - Retrieve current preferences
     */
    @GetMapping("/users/{userId}/preferences")
    public ResponseEntity<UserPreferenceDto> getUserPreferences(@PathVariable Long userId) {
        UserPreferenceDto dto = preferenceService.getPreferenceByUserId(userId);
        return ResponseEntity.ok(dto);
    }

    /**
     * User Functionality: Preference Management - Update preferences
     * Input: User preferences
     * Output: Confirmation of preference updates
     */
    @PutMapping("/users/{userId}/preferences")
    public ResponseEntity<Map<String, Object>> updateUserPreferences(@PathVariable Long userId,
                                                                     @RequestBody UserPreferenceDto dto) {
        UserPreferenceDto updated = preferenceService.updatePreference(userId, dto);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User preferences successfully updated! Recommendations have been updated to reflect your new criteria.");
        response.put("preferences", updated);

        return ResponseEntity.ok(response);
    }

    /**
     * Track user interactions (VIEW, CLICK, RATING, PURCHASE) in real time
     */
    @PostMapping("/interactions")
    public ResponseEntity<Map<String, Object>> recordInteraction(@RequestBody InteractionRequestDto request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + request.getUserId()));
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + request.getProductId()));

        Interaction interaction = new Interaction(
                user,
                product,
                request.getInteractionType(),
                request.getRatingValue()
        );
        interactionRepository.save(interaction);

        // Update product statistics
        if (request.getInteractionType() == InteractionType.CLICK) {
            product.setClickCount(product.getClickCount() + 1);
            productRepository.save(product);
        } else if (request.getInteractionType() == InteractionType.PURCHASE) {
            product.setPurchaseCount(product.getPurchaseCount() + 1);
            productRepository.save(product);
        } else if (request.getInteractionType() == InteractionType.RATING && request.getRatingValue() != null) {
            int currentCount = product.getRatingCount() != null ? product.getRatingCount() : 0;
            double currentAvg = product.getRating() != null ? product.getRating() : 4.0;
            double newAvg = ((currentAvg * currentCount) + request.getRatingValue()) / (currentCount + 1);
            product.setRating(Math.round(newAvg * 10.0) / 10.0);
            product.setRatingCount(currentCount + 1);
            productRepository.save(product);
        }

        // Mark recommendation log as clicked/purchased if applicable
        List<RecommendationLog> userLogs = logRepository.findByUserId(user.getId());
        for (RecommendationLog log : userLogs) {
            if (log.getProduct().getId().equals(product.getId())) {
                if (request.getInteractionType() == InteractionType.CLICK) {
                    log.setClicked(true);
                } else if (request.getInteractionType() == InteractionType.PURCHASE) {
                    log.setPurchased(true);
                }
                logRepository.save(log);
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Interaction recorded: " + request.getInteractionType());
        response.put("productId", product.getId());

        return ResponseEntity.ok(response);
    }
}
