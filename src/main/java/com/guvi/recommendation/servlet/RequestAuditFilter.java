package com.guvi.recommendation.servlet;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Servlet filter that adds CORS headers and logs request execution time.
 */
public class RequestAuditFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RequestAuditFilter.class);

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("RequestAuditFilter initialized.");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpReq = (HttpServletRequest) request;
        HttpServletResponse httpResp = (HttpServletResponse) response;

        long startTime = System.currentTimeMillis();

        // Attach standard CORS & Security headers
        httpResp.setHeader("Access-Control-Allow-Origin", "*");
        httpResp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        httpResp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization, X-Requested-With");
        httpResp.setHeader("X-Audit-Filter", "Active");

        if ("OPTIONS".equalsIgnoreCase(httpReq.getMethod())) {
            httpResp.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        try {
            // Pass along filter chain
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            log.info("[Servlet Filter] {} {} completed in {} ms with status {}",
                    httpReq.getMethod(), httpReq.getRequestURI(), duration, httpResp.getStatus());
        }
    }

    @Override
    public void destroy() {
        log.info("RequestAuditFilter destroyed.");
    }
}
