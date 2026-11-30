package com.guvi.recommendation.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guvi.recommendation.concurrency.AsyncRecommendationEngine;
import com.guvi.recommendation.dto.RecommendationResponseDto;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Servlets & Web Integration Core:
 * Native Java Servlet extending HttpServlet.
 * Demonstrates:
 * 1. Handling HTTP GET / POST requests directly using HttpServletRequest and HttpServletResponse.
 * 2. Parsing request query parameters and headers.
 * 3. Setting HTTP status codes, response headers, and content types (application/json).
 * 4. Writing JSON payloads directly through HttpServletResponse.getWriter().
 */
public class RecommendationServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(RecommendationServlet.class);

    private final AsyncRecommendationEngine asyncEngine;
    private final ObjectMapper objectMapper;

    public RecommendationServlet(AsyncRecommendationEngine asyncEngine, ObjectMapper objectMapper) {
        this.asyncEngine = asyncEngine;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String userIdParam = req.getParameter("userId");
        String limitParam = req.getParameter("limit");

        Long userId = 2L; // Default Alice
        int limit = 6;

        if (userIdParam != null && !userIdParam.trim().isEmpty()) {
            try {
                userId = Long.parseLong(userIdParam.trim());
            } catch (NumberFormatException ignored) {
            }
        }

        if (limitParam != null && !limitParam.trim().isEmpty()) {
            try {
                limit = Integer.parseInt(limitParam.trim());
            } catch (NumberFormatException ignored) {
            }
        }

        log.info("[RecommendationServlet] Servicing GET request for userId={}, limit={}", userId, limit);

        // Execute multithreaded hybrid recommendation
        List<RecommendationResponseDto> recommendations = asyncEngine.computeHybridConcurrently(userId, limit);

        resp.setStatus(HttpServletResponse.SC_OK);
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("X-Powered-By", "CineWreck-Native-Servlet-Engine");

        try (PrintWriter writer = resp.getWriter()) {
            objectMapper.writeValue(writer, recommendations);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Delegate POST requests to doGet for flexible invocation
        doGet(req, resp);
    }
}
