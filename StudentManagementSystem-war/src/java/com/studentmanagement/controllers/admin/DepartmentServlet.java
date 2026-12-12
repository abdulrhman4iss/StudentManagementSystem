
package com.studentmanagement.controllers.admin;
import com.studentmanagement.controllers.FlashHelper;
import com.studentmanagement.controllers.Pagination;

import com.studentmanagement.entities.Department;
import com.studentmanagement.services.DepartmentServiceLocal;
import com.studentmanagement.services.StudentServiceBean;
import com.studentmanagement.services.TeacherServiceBean;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/admin/departments")
public class DepartmentServlet extends HttpServlet {

    @EJB
    private DepartmentServiceLocal departmentService;

    @EJB
    private StudentServiceBean studentService;

    @EJB
    private TeacherServiceBean teacherService;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            !"Admin".equalsIgnoreCase(
                String.valueOf(session.getAttribute("role")))) {

            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");

        if (action == null || action.equals("list")) {

            String q = request.getParameter("q");

            request.setAttribute(
                "departments",
                Pagination.apply(request,
                    departmentService.searchDepartments(q),
                    Pagination.base(request, "/admin/departments", q))
            );

            request.setAttribute("q", q == null ? "" : q.trim());

            request.getRequestDispatcher(
                "/WEB-INF/admin/departments/list.jsp"
            ).forward(request, response);

        } else if (action.equals("add")) {

            request.getRequestDispatcher(
                "/WEB-INF/admin/departments/add.jsp"
            ).forward(request, response);

        } else if (action.equals("edit")) {

            int id = Integer.parseInt(request.getParameter("id"));

            Department department =
                departmentService.getDepartmentById(id);

            if (department == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            request.setAttribute("department", department);

            request.getRequestDispatcher(
                "/WEB-INF/admin/departments/edit.jsp"
            ).forward(request, response);

        } else if (action.equals("details")) {

            int id = Integer.parseInt(request.getParameter("id"));

            Department department =
                departmentService.getDepartmentById(id);

            if (department == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            request.setAttribute("department", department);
            request.setAttribute("students",
                studentService.getStudentsByDepartmentId(id));
            request.setAttribute("teachers",
                teacherService.getTeachersByDepartmentId(id));

            request.getRequestDispatcher(
                "/WEB-INF/admin/departments/details.jsp"
            ).forward(request, response);

        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null ||
            !"Admin".equalsIgnoreCase(
                String.valueOf(session.getAttribute("role")))) {

            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        String listUrl = request.getContextPath() + "/admin/departments";

        try {
            if ("add".equals(action)) {

                Department department = new Department();

                department.setDepartmentName(
                    request.getParameter("departmentName")
                );

                department.setDescription(
                    request.getParameter("description")
                );

                departmentService.addDepartment(department);

                FlashHelper.setMessage(request,
                        "Department added successfully.");

            } else if ("update".equals(action)) {

                int id = Integer.parseInt(request.getParameter("departmentId"));

                departmentService.updateDepartment(
                    id,
                    request.getParameter("departmentName"),
                    request.getParameter("description")
                );

                FlashHelper.setMessage(request,
                        "Department updated successfully.");

            } else if ("delete".equals(action)) {

                int id = Integer.parseInt(request.getParameter("departmentId"));

                // The database links are all RESTRICT: a department
                // with students, teachers or courses cannot be
                // deleted. Say exactly what is still linked
                // instead of a generic "Operation failed".
                int[] linked = departmentService.countLinked(id);

                if (linked[0] > 0 || linked[1] > 0
                        || linked[2] > 0) {

                    FlashHelper.setError(request,
                        "Cannot delete this department: it still has "
                        + linked[0] + " student(s), "
                        + linked[1] + " teacher(s) and "
                        + linked[2] + " course(s). Delete them first, "
                        + "then delete the department. "
                        + "— لا يمكن حذف هذا القسم: ما زال مرتبطًا بـ "
                        + linked[0] + " طالب، "
                        + linked[1] + " أستاذ، "
                        + linked[2] + " كورس. احذفهم أولاً ثم احذف القسم.");

                } else {

                    departmentService.deleteDepartment(id);

                    FlashHelper.setMessage(request,
                            "Department deleted successfully.");
                }

            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        } catch (NumberFormatException e) {
            FlashHelper.setError(request,
                    "Invalid number entered. "
                    + "Please check the form values.");
        } catch (RuntimeException e) {
            FlashHelper.setError(request,
                    FlashHelper.validationOrFriendlyErrorMessage(e));
        }

        response.sendRedirect(listUrl);
    }
}
