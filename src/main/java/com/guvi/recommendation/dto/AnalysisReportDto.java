package com.guvi.recommendation.dto;

import java.util.List;
import java.util.Map;

public class AnalysisReportDto {
    private long totalRecommendationsServed;
    private long totalClicks;
    private long totalPurchases;
    private double ctrPercentage;
    private double conversionRatePercentage;
    private double precisionAtK;
    private double meanAbsoluteError;
    private long activeUsersCount;
    private long totalProductsCount;
    private Map<String, Long> interactionBreakdown;
    private Map<String, Double> categoryCtrMap;
    private Map<String, Long> categoryInteractionMap;
    private List<String> diagnosticSuggestions;

    public AnalysisReportDto() {
    }

    public long getTotalRecommendationsServed() {
        return totalRecommendationsServed;
    }

    public void setTotalRecommendationsServed(long totalRecommendationsServed) {
        this.totalRecommendationsServed = totalRecommendationsServed;
    }

    public long getTotalClicks() {
        return totalClicks;
    }

    public void setTotalClicks(long totalClicks) {
        this.totalClicks = totalClicks;
    }

    public long getTotalPurchases() {
        return totalPurchases;
    }

    public void setTotalPurchases(long totalPurchases) {
        this.totalPurchases = totalPurchases;
    }

    public double getCtrPercentage() {
        return ctrPercentage;
    }

    public void setCtrPercentage(double ctrPercentage) {
        this.ctrPercentage = ctrPercentage;
    }

    public double getConversionRatePercentage() {
        return conversionRatePercentage;
    }

    public void setConversionRatePercentage(double conversionRatePercentage) {
        this.conversionRatePercentage = conversionRatePercentage;
    }

    public double getPrecisionAtK() {
        return precisionAtK;
    }

    public void setPrecisionAtK(double precisionAtK) {
        this.precisionAtK = precisionAtK;
    }

    public double getMeanAbsoluteError() {
        return meanAbsoluteError;
    }

    public void setMeanAbsoluteError(double meanAbsoluteError) {
        this.meanAbsoluteError = meanAbsoluteError;
    }

    public long getActiveUsersCount() {
        return activeUsersCount;
    }

    public void setActiveUsersCount(long activeUsersCount) {
        this.activeUsersCount = activeUsersCount;
    }

    public long getTotalProductsCount() {
        return totalProductsCount;
    }

    public void setTotalProductsCount(long totalProductsCount) {
        this.totalProductsCount = totalProductsCount;
    }

    public Map<String, Long> getInteractionBreakdown() {
        return interactionBreakdown;
    }

    public void setInteractionBreakdown(Map<String, Long> interactionBreakdown) {
        this.interactionBreakdown = interactionBreakdown;
    }

    public Map<String, Double> getCategoryCtrMap() {
        return categoryCtrMap;
    }

    public void setCategoryCtrMap(Map<String, Double> categoryCtrMap) {
        this.categoryCtrMap = categoryCtrMap;
    }

    public Map<String, Long> getCategoryInteractionMap() {
        return categoryInteractionMap;
    }

    public void setCategoryInteractionMap(Map<String, Long> categoryInteractionMap) {
        this.categoryInteractionMap = categoryInteractionMap;
    }

    public List<String> getDiagnosticSuggestions() {
        return diagnosticSuggestions;
    }

    public void setDiagnosticSuggestions(List<String> diagnosticSuggestions) {
        this.diagnosticSuggestions = diagnosticSuggestions;
    }
}
