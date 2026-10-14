package com.guvi.recommendation.dto;

import com.guvi.recommendation.model.UserRole;
import java.util.List;

public class UserSummaryDto {
    private Long id;
    private String name;
    private String email;
    private UserRole role;
    private String avatarUrl;
    private List<String> preferredCategories;
    private List<String> preferredTags;
    private long interactionCount;

    public UserSummaryDto() {
    }

    public UserSummaryDto(Long id, String name, String email, UserRole role, String avatarUrl,
                          List<String> preferredCategories, List<String> preferredTags, long interactionCount) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.avatarUrl = avatarUrl;
        this.preferredCategories = preferredCategories;
        this.preferredTags = preferredTags;
        this.interactionCount = interactionCount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public List<String> getPreferredCategories() {
        return preferredCategories;
    }

    public void setPreferredCategories(List<String> preferredCategories) {
        this.preferredCategories = preferredCategories;
    }

    public List<String> getPreferredTags() {
        return preferredTags;
    }

    public void setPreferredTags(List<String> preferredTags) {
        this.preferredTags = preferredTags;
    }

    public long getInteractionCount() {
        return interactionCount;
    }

    public void setInteractionCount(long interactionCount) {
        this.interactionCount = interactionCount;
    }
}
