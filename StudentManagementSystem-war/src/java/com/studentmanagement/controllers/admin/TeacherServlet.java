
package com.studentmanagement.controllers.admin;
import com.studentmanagement.controllers.FlashHelper;
import com.studentmanagement.controllers.ValidationUtil;
import com.studentmanagement.controllers.Pagination;

import com.studentmanagement.entities.Teacher;
import com.studentmanagement.entities.Department;

import com.studentmanagement.services.TeacherServiceBean;
import com.studentmanagement.services.DepartmentServiceLocal;

import jakarta.ejb.EJB;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/admin/teachers")
public class TeacherServlet extends HttpServlet {

    @EJB
    private TeacherServiceBean teacherService;

    @EJB
    private DepartmentServiceLocal departmentService;

    private boolean isAdmin(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        return session != null &&
            "Admin".equalsIgnoreCase(
                String.valueOf(session.getAttribute("role"))
            );
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if (!isAdmin(request)) {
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
                    Pagination.base(request, "/admin/teachers", q))
            );

            request.setAttribute("q", q == null ? "" : q.trim());

            request.getRequestDispatcher(
                "/WEB-INF/admin/teachers/list.jsp"
            ).forward(request, response);

        } else if (action.equals("add")) {

            request.setAttribute(
                "departments",
                departmentService.getAllDepartments()
            );

            request.getRequestDispatcher(
                "/WEB-INF/admin/teachers/add.jsp"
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
                "/WEB-INF/admin/teachers/edit.jsp"
            ).forward(request, response);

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

        if (!isAdmin(request)) {
            response.sendRedirect(
                request.getContextPath() + "/login"
            );
            return;
        }

        String action = request.getParameter("action");
        String listUrl = request.getContextPath() + "/admin/teachers";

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
                        "/WEB-INF/admin/teachers/add.jsp"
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
                        "/WEB-INF/admin/teachers/add.jsp"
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
                        "/WEB-INF/admin/teachers/add.jsp"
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
                        "/WEB-INF/admin/teachers/edit.jsp"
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
                        "/WEB-INF/admin/teachers/edit.jsp"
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

            } else if ("delete".equals(action)) {

                int id = Integer.parseInt(
                    request.getParameter("teacherId")
                );

                // The database link is RESTRICT: a teacher who
                // still teaches courses cannot be deleted.
                // Say exactly what is still linked instead of
                // a generic "Operation failed".
                long courseCount =
                    teacherService.countCoursesByTeacher(id);

                if (courseCount > 0) {

                    FlashHelper.setError(request,
                        "Cannot delete this teacher: he still "
                        + "teaches " + courseCount + " course(s). "
                        + "Reassign them to another teacher first "
                        + "(edit each course and change its teacher), "
                        + "then delete the teacher. "
                        + "— لا يمكن حذف هذا الأستاذ: ما زال يدرّس "
                        + courseCount + " كورس. غيّر أستاذ الكورسات "
                        + "أولاً من صفحة الكورسات ثم احذفه.");

                } else {

                    teacherService.deleteTeacher(id);

                    FlashHelper.setMessage(request,
                            "Teacher deleted successfully.");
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
