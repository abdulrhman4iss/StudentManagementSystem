package com.studentmanagement.controllers.employee;

import com.studentmanagement.entities.Student;
import com.studentmanagement.controllers.Pagination;
import com.studentmanagement.services.StudentServiceBean;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/employee/students")
public class StudentSearchServlet extends HttpServlet {

    @EJB
    private StudentServiceBean studentService;

    private boolean isEmployee(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        return session != null &&
            "Employee".equalsIgnoreCase(
                String.valueOf(session.getAttribute("role"))
            );
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if (!isEmployee(request)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");

        if ("details".equals(action)) {

            int id = Integer.parseInt(request.getParameter("id"));

            Student student = studentService.getStudentById(id);

            if (student == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            request.setAttribute("student", student);

            request.getRequestDispatcher(
                "/WEB-INF/employee/students/details.jsp"
            ).forward(request, response);

        } else {

            String q = request.getParameter("q");

            request.setAttribute(
                "students",
                Pagination.apply(request,
                    studentService.searchStudents(q),
                    Pagination.base(request, "/employee/students", q))
            );

            request.setAttribute("q", q == null ? "" : q.trim());

            request.getRequestDispatcher(
                "/WEB-INF/employee/students/list.jsp"
            ).forward(request, response);
        }
    }
}
