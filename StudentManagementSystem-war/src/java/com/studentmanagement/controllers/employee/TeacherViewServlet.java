package com.studentmanagement.controllers.employee;

import com.studentmanagement.services.TeacherServiceBean;
import com.studentmanagement.controllers.Pagination;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/employee/teachers")
public class TeacherViewServlet extends HttpServlet {

    @EJB
    private TeacherServiceBean teacherService;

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
            "teachers",
            Pagination.apply(request,
                teacherService.searchTeachers(q),
                Pagination.base(request, "/employee/teachers", q))
        );

        request.setAttribute("q", q == null ? "" : q.trim());

        request.getRequestDispatcher(
            "/WEB-INF/employee/teachers/list.jsp"
        ).forward(request, response);
    }
}
