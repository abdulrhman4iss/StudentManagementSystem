package com.studentmanagement.controllers;
// ‏شرح الملف | File explanation: AuthFilter - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

// Doctor requirement (Security / Authorization): server-side filter
// protects /admin/* and /employee/*; visitors go to login and a
// wrong role receives 403. Permissions are not only hidden buttons.

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Server-side authorization for every protected area.
 *
 * Hiding buttons in JSP is only presentation; this filter runs
 * before any /admin/* or /employee/*
 * servlet/JSP and checks the session role set at login:
 * guests go to /login, a signed-in user of the other role gets
 * HTTP 403. Individual servlets keep their own role checks as a
 * second layer, and Employee actions stay exactly the restored
 * set (no delete/user-management/report access is added here).
 */
@WebFilter(urlPatterns = {"/admin/*", "/employee/*"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String path = request.getRequestURI()
            .substring(request.getContextPath().length());

        String required = path.startsWith("/employee/")
            ? "Employee" : "Admin";

        HttpSession session = request.getSession(false);
        Object role = session == null
            ? null : session.getAttribute("role");

        if (role == null) {
            response.sendRedirect(
                request.getContextPath() + "/login");
            return;
        }

        if (!required.equalsIgnoreCase(String.valueOf(role))) {
            response.setCharacterEncoding("UTF-8");
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                "403 - You do not have permission to open this page. "
                + "— لا تملك صلاحية فتح هذه الصفحة.");
            return;
        }

        chain.doFilter(req, res);
    }
}
