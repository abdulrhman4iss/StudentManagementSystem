package com.studentmanagement.controllers.employee;

import com.studentmanagement.services.CourseServiceBean;
import com.studentmanagement.controllers.Pagination;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/employee/courses")
public class CourseViewServlet extends HttpServlet {

    @EJB
    private CourseServiceBean courseService;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            !"Employee".equalsIgnoreCase(
                String.valueOf(session.getAttribute("role")))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String q = request.getParameter("q");

        request.setAttribute(
            "courses",
            Pagination.apply(request,
                courseService.searchCourses(q),
                Pagination.base(request, "/employee/courses", q))
        );

        request.setAttribute("q", q == null ? "" : q.trim());

        request.getRequestDispatcher(
            "/WEB-INF/employee/courses/list.jsp"
        ).forward(request, response);
    }
}
