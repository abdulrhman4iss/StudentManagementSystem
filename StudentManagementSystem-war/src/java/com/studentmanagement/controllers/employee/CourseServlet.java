
// ‏شرح الملف | File explanation: CourseServlet - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).
package com.studentmanagement.controllers.employee;
import com.studentmanagement.controllers.FlashHelper;
import com.studentmanagement.controllers.ValidationUtil;
import com.studentmanagement.controllers.Pagination;

import com.studentmanagement.entities.Course;
import com.studentmanagement.entities.Department;
import com.studentmanagement.entities.Teacher;

import com.studentmanagement.services.CourseServiceBean;
import com.studentmanagement.services.DepartmentServiceBean;
import com.studentmanagement.services.TeacherServiceBean;

import jakarta.ejb.EJB;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/employee/courses")
public class CourseServlet extends HttpServlet {

    @EJB
    private CourseServiceBean courseService;

    @EJB
    private DepartmentServiceBean departmentService;

    @EJB
    private TeacherServiceBean teacherService;

    private boolean isEmployee(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        return session != null &&
            "Employee".equalsIgnoreCase(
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
                "courses",
                Pagination.apply(request,
                    courseService.searchCourses(q),
                    Pagination.base(request, "/employee/courses", q))
            );

            request.setAttribute("q", q == null ? "" : q.trim());
            request.setAttribute("searchDepartments", departmentService.getAllDepartments());

            request.getRequestDispatcher(
                "/WEB-INF/employee/courses/list.jsp"
            ).forward(request, response);

        } else if (action.equals("add")) {

            loadLists(request);

            request.getRequestDispatcher(
                "/WEB-INF/employee/courses/add.jsp"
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
                "/WEB-INF/employee/courses/edit.jsp"
            ).forward(request, response);

        } else if (action.equals("details")) {
            int id = Integer.parseInt(request.getParameter("id"));
            Course course = courseService.getCourseById(id);
            if (course == null) { response.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
            request.setAttribute("course", course);
            request.getRequestDispatcher("/WEB-INF/employee/courses/details.jsp").forward(request, response);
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
        String listUrl = request.getContextPath() + "/employee/courses";

        try {
            if ("add".equals(action)) {

                Course course = new Course();

                // Base name + level select: the level is stored
                // as the " (Level N)" suffix in Course_Name.
                course.setCourseName(CourseServiceBean.withLevel(
                    request.getParameter("courseName"),
                    parseLevel(request)
                ));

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
                        "/WEB-INF/employee/courses/add.jsp"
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
                        "/WEB-INF/employee/courses/add.jsp"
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

                if (courseService.courseCodeExists(
                        course.getCourseCode(), 0)) {
                    request.setAttribute("error",
                        duplicateCodeMessage(
                            course.getCourseCode()));
                    loadLists(request);
                    request.getRequestDispatcher(
                        "/WEB-INF/employee/courses/add.jsp"
                    ).forward(request, response);
                    return;
                }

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

                course.setCourseName(CourseServiceBean.withLevel(
                    request.getParameter("courseName"),
                    parseLevel(request)
                ));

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
                        "/WEB-INF/employee/courses/edit.jsp"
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

                if (courseService.courseCodeExists(
                        course.getCourseCode(), id)) {
                    request.setAttribute("error",
                        duplicateCodeMessage(
                            course.getCourseCode()));
                    request.setAttribute("course", course);
                    loadLists(request);
                    request.getRequestDispatcher(
                        "/WEB-INF/employee/courses/edit.jsp"
                    ).forward(request, response);
                    return;
                }

                courseService.updateCourse(course);

                FlashHelper.setMessage(request,
                        "Course updated successfully.");

            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        } catch (NumberFormatException e) {
            FlashHelper.setError(request,
                    "Invalid number entered. "
                    + "Please check the form values.");
        } catch (IllegalArgumentException e) {
            FlashHelper.setError(request, e.getMessage());
        } catch (RuntimeException e) {
            FlashHelper.setError(request,
                    FlashHelper.validationOrFriendlyErrorMessage(e));
        }

        response.sendRedirect(listUrl);
    }

    // Level select value (0 = no level, 1..4 = Level One..Four).
    private int parseLevel(HttpServletRequest request) {

        try {
            return Integer.parseInt(
                request.getParameter("courseLevel"));
        } catch (NumberFormatException | NullPointerException e) {
            return 0;
        }
    }

    private String duplicateCodeMessage(String code) {

        return "Course code \"" + code + "\" already exists. "
            + "Choose a different code. Nothing was saved. "
            + "\u2014 \u0631\u0645\u0632 \u0627\u0644\u0645\u0627\u062f\u0629 \"" + code
            + "\" \u0645\u0648\u062c\u0648\u062f \u0645\u0633\u0628\u0642\u064b\u0627. "
            + "\u0627\u062e\u062a\u0631 \u0631\u0645\u0632\u064b\u0627 \u0622\u062e\u0631. "
            + "\u0644\u0645 \u064a\u062a\u0645 \u062d\u0641\u0638 \u0634\u064a\u0621.";
    }
}
