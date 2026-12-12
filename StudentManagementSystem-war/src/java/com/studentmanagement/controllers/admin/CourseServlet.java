
package com.studentmanagement.controllers.admin;
import com.studentmanagement.controllers.FlashHelper;
import com.studentmanagement.controllers.ValidationUtil;
import com.studentmanagement.controllers.Pagination;

import com.studentmanagement.entities.Course;
import com.studentmanagement.entities.Department;
import com.studentmanagement.entities.Teacher;

import com.studentmanagement.services.CourseServiceBean;
import com.studentmanagement.services.DepartmentServiceLocal;
import com.studentmanagement.services.TeacherServiceBean;

import jakarta.ejb.EJB;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/admin/courses")
public class CourseServlet extends HttpServlet {

    @EJB
    private CourseServiceBean courseService;

    @EJB
    private DepartmentServiceLocal departmentService;

    @EJB
    private TeacherServiceBean teacherService;

    private boolean isAdmin(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        return session != null &&
            "Admin".equalsIgnoreCase(
                String.valueOf(session.getAttribute("role"))
            );
    }

    private void loadLists(HttpServletRequest request) {

        request.setAttribute(
            "departments",
            departmentService.getAllDepartments()
        );

        request.setAttribute(
            "teachers",
            teacherService.getAllTeachers()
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
                "courses",
                Pagination.apply(request,
                    courseService.searchCourses(q),
                    Pagination.base(request, "/admin/courses", q))
            );

            request.setAttribute("q", q == null ? "" : q.trim());

            request.getRequestDispatcher(
                "/WEB-INF/admin/courses/list.jsp"
            ).forward(request, response);

        } else if (action.equals("add")) {

            loadLists(request);

            request.getRequestDispatcher(
                "/WEB-INF/admin/courses/add.jsp"
            ).forward(request, response);

        } else if (action.equals("edit")) {

            int id = Integer.parseInt(
                request.getParameter("id")
            );

            Course course = courseService.getCourseById(id);

            if (course == null) {
                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND
                );
                return;
            }

            request.setAttribute("course", course);

            loadLists(request);

            request.getRequestDispatcher(
                "/WEB-INF/admin/courses/edit.jsp"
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
        String listUrl = request.getContextPath() + "/admin/courses";

        try {
            if ("add".equals(action)) {

                Course course = new Course();

                course.setCourseName(
                    request.getParameter("courseName")
                );

                course.setCourseCode(
                    request.getParameter("courseCode")
                );

                int creditHours = Integer.parseInt(
                    request.getParameter("creditHours")
                );

                if (!ValidationUtil.isValidCreditHours(creditHours)) {
                    request.setAttribute("error",
                            ValidationUtil.CREDIT_HOURS_ERROR);
                    loadLists(request);
                    request.getRequestDispatcher(
                        "/WEB-INF/admin/courses/add.jsp"
                    ).forward(request, response);
                    return;
                }

                course.setCreditHours(creditHours);

                String departmentIdValue =
                    request.getParameter("departmentId");

                String teacherIdValue =
                    request.getParameter("teacherId");

                if (departmentIdValue == null
                        || departmentIdValue.trim().isEmpty()
                        || teacherIdValue == null
                        || teacherIdValue.trim().isEmpty()) {

                    request.setAttribute("error",
                        "Please select a department and a teacher "
                        + "first. If a list is empty, add a "
                        + "department from the Departments page "
                        + "or a teacher from the Teachers page. "
                        + "— اختر القسم والأستاذ أولاً، وإذا كانت "
                        + "القائمة فارغة أضف قسمًا أو أستاذًا جديدًا.");
                    loadLists(request);
                    request.getRequestDispatcher(
                        "/WEB-INF/admin/courses/add.jsp"
                    ).forward(request, response);
                    return;
                }

                int departmentId = Integer.parseInt(
                    departmentIdValue
                );

                int teacherId = Integer.parseInt(
                    teacherIdValue
                );

                Department department = new Department();
                department.setDepartmentId(departmentId);

                Teacher teacher = new Teacher();
                teacher.setTeacherId(teacherId);

                course.setDepartment(department);
                course.setTeacher(teacher);

                courseService.addCourse(course);

                FlashHelper.setMessage(request,
                        "Course added successfully.");

            } else if ("update".equals(action)) {

                int id = Integer.parseInt(
                    request.getParameter("courseId")
                );

                Course course = courseService.getCourseById(id);

                if (course == null) {
                    response.sendError(
                        HttpServletResponse.SC_NOT_FOUND
                    );
                    return;
                }

                course.setCourseName(
                    request.getParameter("courseName")
                );

                course.setCourseCode(
                    request.getParameter("courseCode")
                );

                int creditHours = Integer.parseInt(
                    request.getParameter("creditHours")
                );

                if (!ValidationUtil.isValidCreditHours(creditHours)) {
                    request.setAttribute("error",
                            ValidationUtil.CREDIT_HOURS_ERROR);
                    request.setAttribute("course", course);
                    loadLists(request);
                    request.getRequestDispatcher(
                        "/WEB-INF/admin/courses/edit.jsp"
                    ).forward(request, response);
                    return;
                }

                course.setCreditHours(creditHours);

                int departmentId = Integer.parseInt(
                    request.getParameter("departmentId")
                );

                int teacherId = Integer.parseInt(
                    request.getParameter("teacherId")
                );

                Department department = new Department();
                department.setDepartmentId(departmentId);

                Teacher teacher = new Teacher();
                teacher.setTeacherId(teacherId);

                course.setDepartment(department);
                course.setTeacher(teacher);

                courseService.updateCourse(course);

                FlashHelper.setMessage(request,
                        "Course updated successfully.");

            } else if ("delete".equals(action)) {

                int id = Integer.parseInt(
                    request.getParameter("courseId")
                );

                courseService.deleteCourse(id);

                FlashHelper.setMessage(request,
                        "Course deleted successfully.");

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
