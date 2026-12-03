package com.jakartaderoll.config;

import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// Vérifie qu'un joueur est connecté avant d'accéder aux pages protégées et à l'API.
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        // getSession(false) : ne crée pas de session si elle n'existe pas encore
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("playerId") != null) {
            return true;
        }

        if (request.getRequestURI().startsWith("/api/")) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED); // 401 pour l'API
        } else {
            response.sendRedirect("/login"); // redirection pour les pages
        }
        return false;
    }
}
