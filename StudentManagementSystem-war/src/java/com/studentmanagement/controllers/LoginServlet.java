
// ‏شرح الملف | File explanation: LoginServlet - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).
package com.studentmanagement.controllers;

import com.studentmanagement.services.UserServiceBean;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @EJB
    private UserServiceBean userService;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/login.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        String role = userService.login(username, password);

        if (role == null) {

            request.setAttribute("error",
                    "Invalid username or password.");

            request.getRequestDispatcher("/login.jsp")
                   .forward(request, response);

            return;
        }

        HttpSession oldSession = request.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession session = request.getSession(true);

        session.setAttribute("username", username);
        session.setAttribute("role", role);

        if (role.equalsIgnoreCase("Admin")) {

            response.sendRedirect(
                    request.getContextPath() + "/admin/dashboard"
            );

        } else if (role.equalsIgnoreCase("Employee")) {

            response.sendRedirect(
                    request.getContextPath() + "/employee/dashboard"
            );

        } else {

            session.invalidate();

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN
            );
        }
    }
}
