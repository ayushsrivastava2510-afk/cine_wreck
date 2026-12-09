package com.guvi.recommendation.service;

import com.guvi.recommendation.dto.UserPreferenceDto;
import com.guvi.recommendation.model.User;
import com.guvi.recommendation.model.UserPreference;
import com.guvi.recommendation.repository.UserPreferenceRepository;
import com.guvi.recommendation.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;

@Service
public class PreferenceService {

    private final UserPreferenceRepository preferenceRepository;
    private final UserRepository userRepository;

    public PreferenceService(UserPreferenceRepository preferenceRepository, UserRepository userRepository) {
        this.preferenceRepository = preferenceRepository;
        this.userRepository = userRepository;
    }

    public UserPreferenceDto getPreferenceByUserId(Long userId) {
        UserPreference pref = preferenceRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User u = userRepository.findById(userId)
                            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
                    UserPreference newPref = new UserPreference(
                            u, "ALL", new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), "ANY", 7.0
                    );
                    return preferenceRepository.save(newPref);
                });

        return new UserPreferenceDto(
                userId,
                pref.getPreferredMediaType(),
                pref.getPreferredCategories(),
                pref.getPreferredEras(),
                pref.getPreferredCountries(),
                pref.getPreferredLanguages(),
                pref.getPreferredDuration(),
                pref.getMinRating()
        );
    }

    @Transactional
    public UserPreferenceDto updatePreference(Long userId, UserPreferenceDto dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        UserPreference pref = preferenceRepository.findByUserId(userId)
                .orElseGet(() -> new UserPreference(
                        user, "ALL", new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), "ANY", 7.0
                ));

        if (dto.getPreferredMediaType() != null) {
            pref.setPreferredMediaType(dto.getPreferredMediaType());
        }
        if (dto.getPreferredCategories() != null) {
            pref.setPreferredCategories(dto.getPreferredCategories());
        }
        if (dto.getPreferredEras() != null) {
            pref.setPreferredEras(dto.getPreferredEras());
        }
        if (dto.getPreferredCountries() != null) {
            pref.setPreferredCountries(dto.getPreferredCountries());
        }
        if (dto.getPreferredLanguages() != null) {
            pref.setPreferredLanguages(dto.getPreferredLanguages());
        }
        if (dto.getPreferredDuration() != null) {
            pref.setPreferredDuration(dto.getPreferredDuration());
        }
        if (dto.getMinRating() != null) {
            pref.setMinRating(dto.getMinRating());
        }
        pref.setLastUpdated(LocalDateTime.now());

        UserPreference saved = preferenceRepository.save(pref);

        return new UserPreferenceDto(
                userId,
                saved.getPreferredMediaType(),
                saved.getPreferredCategories(),
                saved.getPreferredEras(),
                saved.getPreferredCountries(),
                saved.getPreferredLanguages(),
                saved.getPreferredDuration(),
                saved.getMinRating()
        );
    }
}
