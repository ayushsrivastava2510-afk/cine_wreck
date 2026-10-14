package com.guvi.recommendation.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guvi.recommendation.jdbc.JdbcMediaDao;
import com.guvi.recommendation.model.Product;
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
 * Native Java Servlet integrating with raw JDBC DAO layer.
 * Demonstrates Servlet + JDBC end-to-end integration.
 */
public class MediaCatalogServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(MediaCatalogServlet.class);

    private final JdbcMediaDao jdbcMediaDao;
    private final ObjectMapper objectMapper;

    public MediaCatalogServlet(JdbcMediaDao jdbcMediaDao, ObjectMapper objectMapper) {
        this.jdbcMediaDao = jdbcMediaDao;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String minRatingParam = req.getParameter("minRating");
        double minRating = 0.0;

        if (minRatingParam != null && !minRatingParam.trim().isEmpty()) {
            try {
                minRating = Double.parseDouble(minRatingParam.trim());
            } catch (NumberFormatException ignored) {
            }
        }

        log.info("[MediaCatalogServlet] Servicing GET request with minRating={}", minRating);

        List<Product> mediaList;
        if (minRating > 0) {
            mediaList = jdbcMediaDao.findByMinRating(minRating);
        } else {
            mediaList = jdbcMediaDao.findAll();
        }

        resp.setStatus(HttpServletResponse.SC_OK);
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("X-Served-By", "MediaCatalog-Servlet");

        try (PrintWriter writer = resp.getWriter()) {
            objectMapper.writeValue(writer, mediaList);
        }
    }
}
