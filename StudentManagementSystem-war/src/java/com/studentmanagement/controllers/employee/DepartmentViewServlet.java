package com.studentmanagement.controllers.employee;
// ‏شرح الملف | File explanation: DepartmentViewServlet - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

import com.studentmanagement.services.CourseServiceBean;
import com.studentmanagement.services.DepartmentServiceBean;
import com.studentmanagement.services.StudentServiceBean;
import com.studentmanagement.services.TeacherServiceBean;
import com.studentmanagement.controllers.Pagination;
import com.studentmanagement.controllers.FlashHelper;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/employee/departments")
public class DepartmentViewServlet extends HttpServlet {

    @EJB
    private DepartmentServiceBean departmentService;

    @EJB
    private StudentServiceBean studentService;

    @EJB
    private TeacherServiceBean teacherService;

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

        String action = request.getParameter("action");

        if ("edit".equals(action)) {
            int id;
            try { id = Integer.parseInt(request.getParameter("id")); }
            catch (NumberFormatException e) { response.sendError(HttpServletResponse.SC_BAD_REQUEST); return; }
            com.studentmanagement.entities.Department department =
                departmentService.getDepartmentById(id);
            if (department == null) { response.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
            request.setAttribute("department", department);
            request.getRequestDispatcher("/WEB-INF/employee/departments/edit.jsp").forward(request, response);
            return;
        }

        if ("details".equals(action)) {

            int id;
            try {
                id = Integer.parseInt(request.getParameter("id"));
            } catch (NumberFormatException e) {
                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            com.studentmanagement.entities.Department department =
                departmentService.getDepartmentById(id);

            if (department == null) {
                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            request.setAttribute("department", department);
            request.setAttribute("students",
                studentService.getStudentsByDepartmentId(id));
            request.setAttribute("teachers",
                teacherService.getTeachersByDepartmentId(id));
            request.setAttribute("courses",
                courseService.getCoursesByDepartmentId(id));

            request.getRequestDispatcher(
                "/WEB-INF/employee/departments/details.jsp"
            ).forward(request, response);
            return;
        }

        String q = request.getParameter("q");

        request.setAttribute(
            "departments",
            Pagination.apply(request,
                departmentService.searchDepartments(q),
                Pagination.base(request, "/employee/departments", q))
        );

        request.setAttribute("q", q == null ? "" : q.trim());

        request.getRequestDispatcher(
            "/WEB-INF/employee/departments/list.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        if (session == null ||
            !"Employee".equalsIgnoreCase(
                String.valueOf(session.getAttribute("role")))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        // Employee may edit a department's name/description.
        // Adding/deleting departments stays with the Admin.
        if (!"update".equals(request.getParameter("action"))) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            int id = Integer.parseInt(request.getParameter("departmentId"));
            String name = request.getParameter("departmentName");
            if (name == null || name.trim().isEmpty()) {
                FlashHelper.setError(request, "Department name is required.");
            } else {
                departmentService.updateDepartment(id, name.trim(),
                    request.getParameter("description"));
                FlashHelper.setMessage(request, "Department updated successfully.");
            }
        } catch (NumberFormatException e) {
            FlashHelper.setError(request, "Invalid department.");
        } catch (RuntimeException e) {
            FlashHelper.setError(request,
                FlashHelper.validationOrFriendlyErrorMessage(e));
        }
        response.sendRedirect(request.getContextPath() + "/employee/departments");
    }
}
