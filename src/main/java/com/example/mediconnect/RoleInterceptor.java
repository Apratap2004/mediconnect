package com.example.mediconnect;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/** Blocks a page unless the visitor is logged in with the required role. */
public class RoleInterceptor implements HandlerInterceptor {
    private final String role;

    public RoleInterceptor(String role) {
        this.role = role;
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        HttpSession s = req.getSession(false);
        if (s == null || s.getAttribute("userId") == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        if (role != null && !role.equals(s.getAttribute("userRole"))) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        return true;
    }
}
