
package com.studentmanagement.controllers.admin;
import com.studentmanagement.controllers.FlashHelper;
import com.studentmanagement.controllers.Pagination;
import com.studentmanagement.controllers.ValidationUtil;

import com.studentmanagement.entities.Course;
import com.studentmanagement.entities.Department;
import com.studentmanagement.entities.Teacher;
import com.studentmanagement.services.CourseServiceBean;
import com.studentmanagement.services.DepartmentServiceLocal;
import com.studentmanagement.services.StudentServiceBean;
import com.studentmanagement.services.TeacherServiceBean;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/admin/departments")
public class DepartmentServlet extends HttpServlet {

    @EJB
    private DepartmentServiceLocal departmentService;

    @EJB
    private StudentServiceBean studentService;

    @EJB
    private TeacherServiceBean teacherService;

    @EJB
    private CourseServiceBean courseService;

    private boolean isAdmin(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        return session != null &&
            "Admin".equalsIgnoreCase(
                String.valueOf(session.getAttribute("role")));
    }

    // Data for the Add Department page: teachers for the
    // course rows (each course needs its teacher).
    private void loadAddData(HttpServletRequest request) {

        request.setAttribute(
            "teachers", teacherService.getAllTeachers());
    }

    // Data for the Edit Department page: the department, its
    // current courses (مواد القسم) and teachers for new rows.
    private void loadEditData(HttpServletRequest request,
                              Department department) {

        request.setAttribute("department", department);
        request.setAttribute("courses",
            courseService.getCoursesByDepartmentId(
                department.getDepartmentId()));
        request.setAttribute(
            "teachers", teacherService.getAllTeachers());
    }

    // Keep what the user typed when the form is shown again
    // after a validation error.
    private void keepSubmittedRows(HttpServletRequest request) {

        request.setAttribute("formCourseNames",
            request.getParameterValues("courseName"));
        request.setAttribute("formCourseCodes",
            request.getParameterValues("courseCode"));
        request.setAttribute("formCreditHours",
            request.getParameterValues("creditHours"));
        request.setAttribute("formTeacherIds",
            request.getParameterValues("teacherId"));
        request.setAttribute("formCourseLevels",
            request.getParameterValues("courseLevel"));
    }

    /**
     * Read the dynamic course rows of the department form.
     * Fully empty rows are skipped (zero courses is allowed).
     * A half-filled row is refused with a bilingual message.
     * The level select becomes the " (Level N)" name suffix.
     */
    private List<Course> parseCourseRows(
            HttpServletRequest request) {

        String[] names = request.getParameterValues("courseName");
        String[] codes = request.getParameterValues("courseCode");
        String[] hours = request.getParameterValues("creditHours");
        String[] teacherIds =
            request.getParameterValues("teacherId");
        String[] levels =
            request.getParameterValues("courseLevel");

        List<Course> courses = new ArrayList<>();

        if (names == null) {
            return courses;
        }

        for (int i = 0; i < names.length; i++) {

            String name = valueAt(names, i);
            String code = valueAt(codes, i);
            String hourValue = valueAt(hours, i);
            String teacherValue = valueAt(teacherIds, i);
            String levelValue = valueAt(levels, i);

            if (name.isEmpty() && code.isEmpty()
                    && hourValue.isEmpty()
                    && teacherValue.isEmpty()) {
                continue;
            }

            if (name.isEmpty() || code.isEmpty()
                    || hourValue.isEmpty()
                    || teacherValue.isEmpty()) {
                throw new IllegalArgumentException(
                    "Complete every course row (name, code, "
                    + "credit hours and teacher), or remove "
                    + "the empty row. Nothing was saved. "
                    + "— أكمل كل صف مادة (الاسم والرمز "
                    + "والساعات والأستاذ)، أو احذف الصف "
                    + "الفارغ. لم يتم حفظ شيء.");
            }

            int creditHours;

            try {
                creditHours = Integer.parseInt(hourValue);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                    ValidationUtil.CREDIT_HOURS_ERROR);
            }

            if (!ValidationUtil.isValidCreditHours(creditHours)) {
                throw new IllegalArgumentException(
                    ValidationUtil.CREDIT_HOURS_ERROR);
            }

            int level = 0;

            try {
                level = Integer.parseInt(levelValue);
            } catch (NumberFormatException ignored) {
                level = 0;
            }

            Course course = new Course();
            course.setCourseName(
                CourseServiceBean.withLevel(name, level));
            course.setCourseCode(code);
            course.setCreditHours(creditHours);

            Teacher teacher = new Teacher();
            teacher.setTeacherId(Integer.parseInt(teacherValue));
            course.setTeacher(teacher);

            courses.add(course);
        }

        return courses;
    }

    private String valueAt(String[] values, int index) {

        if (values == null || index >= values.length
                || values[index] == null) {
            return "";
        }

        return values[index].trim();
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

            loadAddData(request);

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

            loadEditData(request, department);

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
            request.setAttribute("courses",
                courseService.getCoursesByDepartmentId(id));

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

        if (!isAdmin(request)) {
            response.sendRedirect(
                request.getContextPath() + "/login");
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

                // The department AND its courses (مواده),
                // grouped by level, in one transaction.
                List<Course> courses;

                try {
                    courses = parseCourseRows(request);
                    departmentService.addDepartmentWithCourses(
                        department, courses);
                } catch (IllegalArgumentException e) {
                    request.setAttribute("error", e.getMessage());
                    request.setAttribute("formDepartmentName",
                        request.getParameter("departmentName"));
                    request.setAttribute("formDescription",
                        request.getParameter("description"));
                    keepSubmittedRows(request);
                    loadAddData(request);
                    request.getRequestDispatcher(
                        "/WEB-INF/admin/departments/add.jsp"
                    ).forward(request, response);
                    return;
                }

                FlashHelper.setMessage(request,
                        courses.isEmpty()
                            ? "Department added successfully."
                            : "Department added successfully with "
                              + courses.size() + " course(s). "
                              + "— تمت إضافة القسم مع "
                              + courses.size() + " مادة.");

            } else if ("update".equals(action)) {

                int id = Integer.parseInt(
                    request.getParameter("departmentId"));

                Department department =
                    departmentService.getDepartmentById(id);

                if (department == null) {
                    response.sendError(
                        HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                List<Course> newCourses;

                try {
                    newCourses = parseCourseRows(request);
                    departmentService.updateDepartmentWithCourses(
                        id,
                        request.getParameter("departmentName"),
                        request.getParameter("description"),
                        newCourses);
                } catch (IllegalArgumentException e) {
                    request.setAttribute("error", e.getMessage());
                    keepSubmittedRows(request);
                    loadEditData(request, department);
                    request.getRequestDispatcher(
                        "/WEB-INF/admin/departments/edit.jsp"
                    ).forward(request, response);
                    return;
                }

                FlashHelper.setMessage(request,
                        newCourses.isEmpty()
                            ? "Department updated successfully."
                            : "Department updated successfully, "
                              + newCourses.size()
                              + " course(s) added. "
                              + "— تم تحديث القسم وإضافة "
                              + newCourses.size() + " مادة.");

            } else if ("deleteCourse".equals(action)) {

                int departmentId = Integer.parseInt(
                    request.getParameter("departmentId"));
                int courseId = Integer.parseInt(
                    request.getParameter("courseId"));

                try {
                    courseService.deleteCourseIfFree(courseId);
                    FlashHelper.setMessage(request,
                        "Course deleted successfully. "
                        + "— تم حذف المادة.");
                } catch (IllegalArgumentException e) {
                    FlashHelper.setError(request, e.getMessage());
                }

                response.sendRedirect(listUrl
                    + "?action=edit&id=" + departmentId);
                return;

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
