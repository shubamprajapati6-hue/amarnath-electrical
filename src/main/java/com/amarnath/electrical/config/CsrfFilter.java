package com.amarnath.electrical.config;

import jakarta.servlet.*;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class CsrfFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(CsrfFilter.class);
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String method = httpRequest.getMethod();
        String uri = httpRequest.getRequestURI();

        // Get or create session
        HttpSession session = httpRequest.getSession(true);
        String sessionToken = (String) session.getAttribute("CSRF_TOKEN");

        if (sessionToken == null) {
            // Generate a secure random CSRF token
            byte[] tokenBytes = new byte[24];
            secureRandom.nextBytes(tokenBytes);
            sessionToken = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
            session.setAttribute("CSRF_TOKEN", sessionToken);
        }

        // Expose CSRF token in a non-HttpOnly cookie for the client javascript to read
        // Re-set it on GET requests to ensure validity
        if ("GET".equalsIgnoreCase(method)) {
            Cookie csrfCookie = new Cookie("XSRF-TOKEN", sessionToken);
            csrfCookie.setPath("/");
            csrfCookie.setHttpOnly(false); // JS needs to read it
            csrfCookie.setSecure(httpRequest.isSecure());
            httpResponse.addCookie(csrfCookie);
        }

        // Validate CSRF token for state-changing requests
        if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method)) {
            String requestToken = httpRequest.getHeader("X-CSRF-TOKEN");
            
            if (requestToken == null || !sessionToken.equals(requestToken)) {
                logger.warn("CSRF validation failed for URI: {}, Method: {}. Header token: {}, Session token: {}", 
                        uri, method, requestToken, sessionToken);
                
                httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
                httpResponse.setContentType("text/plain");
                httpResponse.getWriter().write("⚠️ CSRF token mismatch or missing. Please refresh the page.");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}
