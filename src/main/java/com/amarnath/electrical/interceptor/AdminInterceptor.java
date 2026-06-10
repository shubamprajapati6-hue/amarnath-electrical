package com.amarnath.electrical.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        boolean loggedIn = (session != null && session.getAttribute("adminUser") != null);

        String uri = request.getRequestURI();

        if (!loggedIn) {
            if (uri.startsWith("/api/admin/")) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized access. Please login.");
                return false;
            }
            response.sendRedirect("/login.html");
            return false;
        }

        return true;
    }
}
