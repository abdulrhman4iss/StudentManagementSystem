package com.studentmanagement.controllers.admin;
// ‏شرح الملف | File explanation: NotificationServlet - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

import com.studentmanagement.services.GradeNotificationMDB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/admin/notifications")
public class NotificationServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("notifications", GradeNotificationMDB.getNotifications());
        request.getRequestDispatcher("/WEB-INF/admin/notifications.jsp").forward(request, response);
    }
}
