
// ‏شرح الملف | File explanation: EnrollmentServlet - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).
package com.studentmanagement.controllers.admin;
import com.studentmanagement.controllers.FlashHelper;
import com.studentmanagement.controllers.Pagination;

import com.studentmanagement.entities.Enrollment;
import com.studentmanagement.entities.Student;
import com.studentmanagement.entities.Course;
import com.studentmanagement.entities.Department;

import com.studentmanagement.services.EnrollmentServiceBean;
import com.studentmanagement.services.StudentServiceBean;
import com.studentmanagement.services.CourseServiceBean;
import com.studentmanagement.services.DepartmentServiceBean;

import jakarta.ejb.EJB;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Enrollments are now EDITED here, not created here.
 *
 * Adding a student with his courses happens in one place:
 * Admin -> Students -> Add Student (courses are picked there).
 *
 * This page is for:
 *   - listing enrollments (with search by student name),
 *   - registering one more course for an existing student
 *     (only courses he has NEVER taken are offered, so a
 *     course can never be taken twice),
 *   - editing an enrollment (change course / year / semester /
 *     status) and deleting one. Changing a student's department
 *     (transfer to another specialization) is done on the
 *     Student Edit page; his enrollments stay as they are
 *     unless they are edited here.
 */
@WebServlet("/admin/enrollments")
public class EnrollmentServlet extends HttpServlet {

    @EJB
    private EnrollmentServiceBean enrollmentService;

    @EJB
    private StudentServiceBean studentService;

    @EJB
    private CourseServiceBean courseService;

    @EJB
    private DepartmentServiceBean departmentService;

    private boolean isAdmin(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        return session != null &&
            "Admin".equalsIgnoreCase(
                String.valueOf(session.getAttribute("role"))
            );
    }

    // Students for the pickers.
    private void loadStudents(HttpServletRequest request) {

        request.setAttribute(
            "students",
            studentService.getAllStudents()
        );
    }

    // Register flow: 1) pick a department from the list,
    // 2) pick a student of that department from the list
    // (shown with his linked department), 3) pick new
    // course(s) of that department only.
    private void loadRegisterPage(HttpServletRequest request,
                                  Integer studentId,
                                  Integer departmentId) {
        request.setAttribute("departments",
            departmentService.getAllDepartments());
        request.setAttribute("selectedDepartmentId", departmentId);

        if (departmentId == null) {
            request.setAttribute("students",
                new ArrayList<Student>());
            return;
        }

        // Only the students linked to the chosen department.
        List<Student> deptStudents = new ArrayList<>();
        Student selected = null;
        for (Student st : studentService.getAllStudents()) {
            if (st.getDepartment() != null
                    && st.getDepartment().getDepartmentId()
                        == departmentId) {
                deptStudents.add(st);
                if (studentId != null
                        && st.getStudentId() == studentId) {
                    selected = st;
                }
            }
        }
        request.setAttribute("students", deptStudents);

        if (selected == null) {
            return;
        }
        request.setAttribute("selectedStudentId", studentId);
        request.setAttribute("selectedStudent", selected);

        List<Course> courses = new ArrayList<>();
        for (Course c :
                enrollmentService.getAvailableCourses(studentId)) {
            if (c.getDepartment() != null
                    && c.getDepartment().getDepartmentId()
                        == departmentId) {
                courses.add(c);
            }
        }
        request.setAttribute("courses", courses);
    }

    private Integer parseId(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return Integer.parseInt(value.trim());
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

            // Search by anything: student, course, teacher,
            // department, year, semester, status, date, score.
            List<Enrollment> enrollments =
                (q == null || q.trim().isEmpty())
                    ? enrollmentService.getAllEnrollments()
                    : enrollmentService.searchEnrollments(q);

            request.setAttribute("enrollments",
            Pagination.apply(request, enrollments,
                Pagination.base(request, "/admin/enrollments", q)));
            request.setAttribute("q", q == null ? "" : q.trim());

            request.getRequestDispatcher(
                "/WEB-INF/admin/enrollments/list.jsp"
            ).forward(request, response);

        } else if (action.equals("register")) {

            try {
                loadRegisterPage(request,
                    parseId(request.getParameter("studentId")),
                    parseId(request.getParameter("departmentId")));
            } catch (NumberFormatException e) {
                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            request.getRequestDispatcher(
                "/WEB-INF/admin/enrollments/register.jsp"
            ).forward(request, response);

        } else if (action.equals("edit")) {

            int id;
            try {
                id = Integer.parseInt(request.getParameter("id"));
            } catch (NumberFormatException e) {
                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Enrollment enrollment =
                enrollmentService.getEnrollmentById(id);

            if (enrollment == null
                    || enrollment.getStudent() == null
                    || enrollment.getCourse() == null) {
                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            // Current course plus courses never taken before.
            List<Course> choices = new ArrayList<>();
            choices.add(enrollment.getCourse());
            choices.addAll(enrollmentService.getAvailableCourses(
                enrollment.getStudent().getStudentId()));

            request.setAttribute("enrollment", enrollment);
            request.setAttribute("courses", choices);
            request.getRequestDispatcher(
                "/WEB-INF/admin/enrollments/edit.jsp"
            ).forward(request, response);

        } else if (action.equals("byCourse")) {

            int courseId;
            try {
                courseId = Integer.parseInt(
                    request.getParameter("courseId"));
            } catch (NumberFormatException e) {
                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Course course = courseService.getCourseById(courseId);

            if (course == null) {
                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            String q = request.getParameter("q");
            List<Enrollment> source =
                (q == null || q.trim().isEmpty())
                    ? enrollmentService.getAllEnrollments()
                    : enrollmentService.searchEnrollments(q);
            List<Enrollment> byCourse = new ArrayList<>();
            for (Enrollment enrollment : source) {
                if (enrollment.getCourse() != null
                        && enrollment.getCourse().getCourseId()
                            == courseId) {
                    byCourse.add(enrollment);
                }
            }

            request.setAttribute("course", course);
            request.setAttribute("byCourse", Boolean.TRUE);
            request.setAttribute("enrollments",
                Pagination.apply(request, byCourse,
                    Pagination.base(request,
                        "/admin/enrollments?action=byCourse"
                        + "&courseId=" + courseId, q)));
            request.setAttribute("q", q == null ? "" : q.trim());

            request.getRequestDispatcher(
                "/WEB-INF/admin/enrollments/list.jsp"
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
        String listUrl =
            request.getContextPath() + "/admin/enrollments";

        try {
            if ("register".equals(action)) {

                int studentId = Integer.parseInt(
                    request.getParameter("studentId")
                );

                Integer departmentId = parseId(
                    request.getParameter("departmentId"));

                String[] courseValues =
                    request.getParameterValues("courseIds");
                if (courseValues == null
                        || courseValues.length == 0) {
                    String single =
                        request.getParameter("courseId");
                    courseValues = single == null
                        ? new String[0] : new String[] {single};
                }

                String academicYear =
                    request.getParameter("academicYear");

                // Semester is not shown in the UI; the DB
                // column stays with a fixed internal value.
                String semester = "First";

                if (academicYear == null || academicYear.trim().isEmpty()) {
                    throw new IllegalArgumentException(
                            "Academic Year is required.");
                }
                academicYear = academicYear.trim();

                if (courseValues.length == 0) {
                    request.setAttribute("error",
                        "Choose at least one course. "
                        + "— اختر كورسًا واحدًا على الأقل.");
                    loadRegisterPage(request, studentId,
                        departmentId);
                    request.getRequestDispatcher(
                        "/WEB-INF/admin/enrollments/register.jsp"
                    ).forward(request, response);
                    return;
                }

                // Validate every chosen course first: it must
                // belong to the chosen department and the
                // student must never have taken it before.
                List<Integer> courseIds = new ArrayList<>();
                for (String value : courseValues) {
                    int courseId = Integer.parseInt(value);
                    Course course =
                        courseService.getCourseById(courseId);

                    if (course == null) {
                        throw new IllegalArgumentException(
                            "Course not found.");
                    }
                    if (departmentId != null
                            && (course.getDepartment() == null
                                || course.getDepartment()
                                    .getDepartmentId()
                                    != departmentId)) {
                        request.setAttribute("error",
                            "Course " + course.getCourseName()
                            + " does not belong to the chosen "
                            + "department. — هذا الكورس لا يتبع "
                            + "القسم المختار.");
                        loadRegisterPage(request, studentId,
                            departmentId);
                        request.getRequestDispatcher(
                            "/WEB-INF/admin/enrollments/register.jsp"
                        ).forward(request, response);
                        return;
                    }
                    if (enrollmentService.isEnrolledInCourse(
                            studentId, courseId)) {
                        request.setAttribute("error",
                            "This student is already enrolled in "
                            + course.getCourseName()
                            + " and cannot take it again. "
                            + "— هذا الطالب مسجّل في هذا الكورس "
                            + "من قبل.");
                        loadRegisterPage(request, studentId,
                            departmentId);
                        request.getRequestDispatcher(
                            "/WEB-INF/admin/enrollments/register.jsp"
                        ).forward(request, response);
                        return;
                    }
                    if (!courseIds.contains(courseId)) {
                        courseIds.add(courseId);
                    }
                }

                String status = request.getParameter("enrollmentStatus");
                for (int courseId : courseIds) {
                    Enrollment enrollment = new Enrollment();

                    Student student = new Student();
                    student.setStudentId(studentId);

                    Course course = new Course();
                    course.setCourseId(courseId);

                    enrollment.setStudent(student);
                    enrollment.setCourse(course);
                    enrollment.setAcademicYear(academicYear);
                    enrollment.setSemester(semester);
                    enrollment.setEnrollmentDate(new Date());
                    enrollment.setEnrollmentStatus(
                        (status == null || status.trim().isEmpty())
                            ? "Registered" : status.trim());

                    enrollmentService.registerStudent(enrollment);
                }

                FlashHelper.setMessage(request,
                        "Student registered successfully in "
                        + courseIds.size() + " course(s).");

            } else if ("update".equals(action)) {

                int id = Integer.parseInt(
                    request.getParameter("enrollmentId")
                );

                Enrollment enrollment =
                    enrollmentService.getEnrollmentById(id);

                if (enrollment == null
                        || enrollment.getStudent() == null
                        || enrollment.getCourse() == null) {
                    response.sendError(
                        HttpServletResponse.SC_NOT_FOUND
                    );
                    return;
                }

                int courseId = Integer.parseInt(
                    request.getParameter("courseId")
                );

                String academicYear =
                    request.getParameter("academicYear");
                // Semester is not shown in the UI; the DB
                // column stays with a fixed internal value.
                String semester = "First";

                if (academicYear == null || academicYear.trim().isEmpty()) {
                    throw new IllegalArgumentException(
                            "Academic Year is required.");
                }

                int studentId =
                    enrollment.getStudent().getStudentId();

                // Changing to a course the student already takes
                // (other than this enrollment's own course) is
                // not allowed.
                if (courseId != enrollment.getCourse().getCourseId()
                        && enrollmentService.isEnrolledInCourse(
                            studentId, courseId)) {
                    request.setAttribute("error",
                            "This student is already enrolled in "
                            + "this course and cannot take it again.");
                    request.setAttribute("enrollment", enrollment);
                    List<Course> available = enrollmentService
                        .getAvailableCourses(studentId);
                    List<Course> choices = new ArrayList<>();
                    choices.add(enrollment.getCourse());
                    choices.addAll(available);
                    request.setAttribute("courses", choices);
                    request.getRequestDispatcher(
                        "/WEB-INF/admin/enrollments/edit.jsp"
                    ).forward(request, response);
                    return;
                }

                Course course = new Course();
                course.setCourseId(courseId);

                enrollment.setCourse(course);
                enrollment.setAcademicYear(academicYear.trim());
                enrollment.setSemester(semester.trim());

                String status = request.getParameter("enrollmentStatus");
                enrollment.setEnrollmentStatus(
                    (status == null || status.trim().isEmpty())
                        ? "Registered" : status.trim());

                enrollmentService.updateEnrollment(enrollment);

                FlashHelper.setMessage(request,
                        "Enrollment updated successfully.");

            } else if ("delete".equals(action)) {

                int id = Integer.parseInt(
                    request.getParameter("enrollmentId")
                );

                enrollmentService.deleteEnrollment(id);

                FlashHelper.setMessage(request,
                        "Enrollment deleted successfully. "
                        + "Its grade (if any) was removed as well.");

            } else {
                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND
                );
                return;
            }
        } catch (NumberFormatException e) {
            FlashHelper.setError(request,
                    "Please select a valid Student and Course.");
        } catch (IllegalArgumentException e) {
            FlashHelper.setError(request, e.getMessage());
        } catch (RuntimeException e) {
            FlashHelper.setError(request,
                    FlashHelper.validationOrFriendlyErrorMessage(e));
        }

        response.sendRedirect(listUrl);
    }
}
