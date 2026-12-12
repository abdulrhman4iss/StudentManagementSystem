package com.studentmanagement.controllers;

import com.studentmanagement.entities.Department;
import com.studentmanagement.services.DepartmentServiceLocal;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Legacy public URL (/departments). Adding a department is an
 * Admin-only write operation, so this servlet no longer serves
 * the add form to anonymous users: both GET and POST require an
 * Admin session and delegate to the admin departments flow.
 */
@WebServlet("/departments")
public class DepartmentServlet extends HttpServlet {

    @EJB
    private DepartmentServiceLocal service;

    private boolean isAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null &&
            "Admin".equalsIgnoreCase(
                String.valueOf(session.getAttribute("role")));
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        if (!isAdmin(request)) {
            response.sendRedirect(
                request.getContextPath() + "/login");
            return;
        }

        response.sendRedirect(
            request.getContextPath()
                + "/admin/departments?action=add");
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        if (!isAdmin(request)) {
            response.sendRedirect(
                request.getContextPath() + "/login");
            return;
        }

        try {
            String name = request.getParameter("departmentName");
            String description = request.getParameter("description");

            Department department = new Department();
            department.setDepartmentName(name);
            department.setDescription(description);

            service.addDepartment(department);

            FlashHelper.setMessage(request,
                    "Department added successfully.");
        } catch (RuntimeException e) {
            FlashHelper.setError(request,
                    FlashHelper.friendlyErrorMessage(e));
        }

        response.sendRedirect(
            request.getContextPath() + "/admin/departments"
        );
    }
}
