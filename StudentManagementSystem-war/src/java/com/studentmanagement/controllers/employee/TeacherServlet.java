
// ‏شرح الملف | File explanation: TeacherServlet - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).
package com.studentmanagement.controllers.employee;
import com.studentmanagement.controllers.FlashHelper;
import com.studentmanagement.controllers.ValidationUtil;
import com.studentmanagement.controllers.Pagination;

import com.studentmanagement.entities.Teacher;
import com.studentmanagement.entities.Department;

import com.studentmanagement.services.TeacherServiceBean;
import com.studentmanagement.services.DepartmentServiceBean;
import com.studentmanagement.services.CourseServiceBean;

import jakarta.ejb.EJB;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/employee/teachers")
public class TeacherServlet extends HttpServlet {

    @EJB
    private TeacherServiceBean teacherService;

    @EJB
    private DepartmentServiceBean departmentService;

    @EJB
    private CourseServiceBean courseService;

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
            response.sendRedirect(
                request.getContextPath() + "/login"
            );
            return;
        }

        String action = request.getParameter("action");

        if (action == null || action.equals("list")) {

            String q = request.getParameter("q");

            request.setAttribute(
                "teachers",
                Pagination.apply(request,
                    teacherService.searchTeachers(q),
                    Pagination.base(request, "/employee/teachers", q))
            );

            request.setAttribute("q", q == null ? "" : q.trim());
            request.setAttribute("searchDepartments", departmentService.getAllDepartments());

            request.getRequestDispatcher(
                "/WEB-INF/employee/teachers/list.jsp"
            ).forward(request, response);

        } else if (action.equals("add")) {

            request.setAttribute(
                "departments",
                departmentService.getAllDepartments()
            );

            request.getRequestDispatcher(
                "/WEB-INF/employee/teachers/add.jsp"
            ).forward(request, response);

        } else if (action.equals("edit")) {

            int id = Integer.parseInt(
                request.getParameter("id")
            );

            Teacher teacher =
                teacherService.getTeacherById(id);

            if (teacher == null) {
                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND
                );
                return;
            }

            request.setAttribute("teacher", teacher);

            request.setAttribute(
                "departments",
                departmentService.getAllDepartments()
            );

            request.getRequestDispatcher(
                "/WEB-INF/employee/teachers/edit.jsp"
            ).forward(request, response);

        } else if (action.equals("details")) {
            int id = Integer.parseInt(request.getParameter("id"));
            Teacher teacher = teacherService.getTeacherById(id);
            if (teacher == null) { response.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
            request.setAttribute("teacher", teacher);
            java.util.List<com.studentmanagement.entities.Course> mine = new java.util.ArrayList<>();
            for (com.studentmanagement.entities.Course c : courseService.getAllCourses()) {
                if (c.getTeacher() != null && c.getTeacher().getTeacherId() == id) mine.add(c);
            }
            request.setAttribute("courses", mine);
            request.getRequestDispatcher("/WEB-INF/employee/teachers/details.jsp").forward(request, response);
        } else {

            response.sendError(
                HttpServletResponse.SC_NOT_FOUND
            );
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        if (!isEmployee(request)) {
            response.sendRedirect(
                request.getContextPath() + "/login"
            );
            return;
        }

        String action = request.getParameter("action");
        String listUrl = request.getContextPath() + "/employee/teachers";

        try {
            if ("add".equals(action)) {

                Teacher teacher = new Teacher();

                teacher.setFullName(
                    request.getParameter("fullName")
                );

                teacher.setEmail(
                    request.getParameter("email")
                );

                teacher.setPhone(
                    request.getParameter("phone")
                );

                teacher.setAddress(
                    request.getParameter("address")
                );

                if (!ValidationUtil.isValidEmail(teacher.getEmail())) {
                    request.setAttribute("error",
                            ValidationUtil.EMAIL_ERROR);
                    request.setAttribute(
                        "departments",
                        departmentService.getAllDepartments()
                    );
                    request.getRequestDispatcher(
                        "/WEB-INF/employee/teachers/add.jsp"
                    ).forward(request, response);
                    return;
                }

                if (!ValidationUtil.isValidPhone(teacher.getPhone())) {
                    request.setAttribute("error",
                            ValidationUtil.PHONE_ERROR);
                    request.setAttribute(
                        "departments",
                        departmentService.getAllDepartments()
                    );
                    request.getRequestDispatcher(
                        "/WEB-INF/employee/teachers/add.jsp"
                    ).forward(request, response);
                    return;
                }

                String departmentIdValue =
                    request.getParameter("departmentId");

                if (departmentIdValue == null
                        || departmentIdValue.trim().isEmpty()) {

                    request.setAttribute("error",
                        "Please select a department first. "
                        + "If the list is empty, add a department "
                        + "from the Departments page. "
                        + "— اختر القسم أولاً، وإذا كانت القائمة "
                        + "فارغة أضف قسمًا جديدًا من صفحة الأقسام.");
                    request.setAttribute(
                        "departments",
                        departmentService.getAllDepartments()
                    );
                    request.getRequestDispatcher(
                        "/WEB-INF/employee/teachers/add.jsp"
                    ).forward(request, response);
                    return;
                }

                int departmentId = Integer.parseInt(
                    departmentIdValue
                );

                Department department = new Department();
                department.setDepartmentId(departmentId);

                teacher.setDepartment(department);

                teacherService.addTeacher(teacher);

                FlashHelper.setMessage(request,
                        "Teacher added successfully.");

            } else if ("update".equals(action)) {

                int id = Integer.parseInt(
                    request.getParameter("teacherId")
                );

                Teacher teacher =
                    teacherService.getTeacherById(id);

                if (teacher == null) {
                    response.sendError(
                        HttpServletResponse.SC_NOT_FOUND
                    );
                    return;
                }

                teacher.setFullName(
                    request.getParameter("fullName")
                );

                teacher.setEmail(
                    request.getParameter("email")
                );

                teacher.setPhone(
                    request.getParameter("phone")
                );

                teacher.setAddress(
                    request.getParameter("address")
                );

                if (!ValidationUtil.isValidEmail(teacher.getEmail())) {
                    request.setAttribute("error",
                            ValidationUtil.EMAIL_ERROR);
                    request.setAttribute("teacher", teacher);
                    request.setAttribute(
                        "departments",
                        departmentService.getAllDepartments()
                    );
                    request.getRequestDispatcher(
                        "/WEB-INF/employee/teachers/edit.jsp"
                    ).forward(request, response);
                    return;
                }

                if (!ValidationUtil.isValidPhone(teacher.getPhone())) {
                    request.setAttribute("error",
                            ValidationUtil.PHONE_ERROR);
                    request.setAttribute("teacher", teacher);
                    request.setAttribute(
                        "departments",
                        departmentService.getAllDepartments()
                    );
                    request.getRequestDispatcher(
                        "/WEB-INF/employee/teachers/edit.jsp"
                    ).forward(request, response);
                    return;
                }

                int departmentId = Integer.parseInt(
                    request.getParameter("departmentId")
                );

                Department department = new Department();
                department.setDepartmentId(departmentId);

                teacher.setDepartment(department);

                teacherService.updateTeacher(teacher);

                FlashHelper.setMessage(request,
                        "Teacher updated successfully.");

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
