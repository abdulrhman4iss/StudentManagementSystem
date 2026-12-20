package com.studentmanagement.controllers.employee;

import com.studentmanagement.controllers.FlashHelper;
import com.studentmanagement.controllers.Pagination;
import com.studentmanagement.entities.Course;
import com.studentmanagement.entities.Enrollment;
import com.studentmanagement.entities.Student;
import com.studentmanagement.services.CourseServiceBean;
import com.studentmanagement.services.EnrollmentServiceBean;
import com.studentmanagement.services.StudentServiceBean;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Employee enrollments: view the list, register a student in a
 * course, edit an enrollment (course/year/semester/status) and
 * view the students of one course. Deleting enrollments stays
 * with the Admin
 * (see com.studentmanagement.controllers.admin.EnrollmentServlet).
 * The register flow mirrors the admin one: only courses the
 * student has NEVER taken are offered, and a duplicate is
 * refused with a friendly message.
 */
@WebServlet("/employee/enrollments")
public class EmployeeEnrollmentServlet extends HttpServlet {

    @EJB
    private EnrollmentServiceBean enrollmentService;

    @EJB
    private StudentServiceBean studentService;

    @EJB
    private CourseServiceBean courseService;

    private boolean isEmployee(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        return session != null &&
               "Employee".equalsIgnoreCase(
                   String.valueOf(session.getAttribute("role")));
    }

    private void loadStudents(HttpServletRequest request) {
        request.setAttribute(
            "students",
            studentService.getAllStudents()
        );
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if (!isEmployee(request)) {
            response.sendRedirect(
                    request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");

        if (action == null || action.equals("list")) {

            String q = request.getParameter("q");

            List<Enrollment> enrollments =
                enrollmentService.getAllEnrollments();

            if (q != null && !q.trim().isEmpty()) {
                String needle = q.trim().toLowerCase();
                List<Enrollment> filtered = new ArrayList<>();
                for (Enrollment enrollment : enrollments) {
                    if (enrollment.getStudent() != null
                            && enrollment.getStudent().getFullName() != null
                            && enrollment.getStudent().getFullName()
                                .toLowerCase().contains(needle)) {
                        filtered.add(enrollment);
                    }
                }
                enrollments = filtered;
            }

            request.setAttribute("enrollments",
                Pagination.apply(request, enrollments,
                    Pagination.base(request, "/employee/enrollments", q)));
            request.setAttribute("q", q == null ? "" : q.trim());

            request.getRequestDispatcher(
                    "/WEB-INF/employee/enrollments/list.jsp"
            ).forward(request, response);

        } else if (action.equals("register")) {

            loadStudents(request);

            Integer selectedStudentId = null;
            String studentIdValue =
                request.getParameter("studentId");

            if (studentIdValue != null &&
                !studentIdValue.trim().isEmpty()) {

                try {
                    selectedStudentId =
                        Integer.parseInt(studentIdValue);
                } catch (NumberFormatException e) {
                    response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST
                    );
                    return;
                }

                request.setAttribute("selectedStudentId",
                        selectedStudentId);

                request.setAttribute("courses",
                    enrollmentService.getAvailableCourses(
                        selectedStudentId));
            } else {
                request.setAttribute("courses",
                    courseService.getAllCourses());
            }

            request.getRequestDispatcher(
                "/WEB-INF/employee/enrollments/register.jsp"
            ).forward(request, response);

        } else if (action.equals("edit")) {

            int id;
            try {
                id = Integer.parseInt(request.getParameter("id"));
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Enrollment enrollment =
                enrollmentService.getEnrollmentById(id);

            if (enrollment == null || enrollment.getStudent() == null
                    || enrollment.getCourse() == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            List<Course> choices = new ArrayList<>();
            choices.add(enrollment.getCourse());
            choices.addAll(enrollmentService.getAvailableCourses(
                enrollment.getStudent().getStudentId()));

            request.setAttribute("enrollment", enrollment);
            request.setAttribute("courses", choices);

            request.getRequestDispatcher(
                "/WEB-INF/employee/enrollments/edit.jsp"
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

            List<Enrollment> enrollments = new ArrayList<>();
            for (Enrollment enrollment :
                    enrollmentService.getAllEnrollments()) {
                if (enrollment.getCourse() != null
                        && enrollment.getCourse().getCourseId()
                            == courseId) {
                    enrollments.add(enrollment);
                }
            }

            request.setAttribute("course", course);
            request.setAttribute("byCourse", Boolean.TRUE);
            request.setAttribute("enrollments",
                Pagination.apply(request, enrollments,
                    Pagination.base(request,
                        "/employee/enrollments?action=byCourse"
                        + "&courseId=" + courseId, null)));
            request.setAttribute("q", "");

            request.getRequestDispatcher(
                    "/WEB-INF/employee/enrollments/list.jsp"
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

        if (!isEmployee(request)) {
            response.sendRedirect(
                request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        String listUrl =
            request.getContextPath() + "/employee/enrollments";

        try {
            if ("register".equals(action)) {

                int studentId = Integer.parseInt(
                    request.getParameter("studentId")
                );

                int courseId = Integer.parseInt(
                    request.getParameter("courseId")
                );

                String academicYear =
                    request.getParameter("academicYear");

                String semester =
                    request.getParameter("semester");

                if (academicYear == null || academicYear.trim().isEmpty()
                        || semester == null || semester.trim().isEmpty()) {
                    throw new IllegalArgumentException(
                            "Academic Year and Semester are required.");
                }

                academicYear = academicYear.trim();

                // A student can never take the same course twice,
                // in any year or semester.
                if (enrollmentService.isEnrolledInCourse(
                        studentId, courseId)) {
                    request.setAttribute("error",
                            "This student is already enrolled in "
                            + "this course and cannot take it again. "
                            + "— هذا الطالب مسجّل في هذا الكورس من قبل "
                            + "ولا يمكن تسجيله فيه مرة أخرى.");
                    loadStudents(request);
                    request.setAttribute("selectedStudentId", studentId);
                    request.setAttribute("courses",
                        enrollmentService.getAvailableCourses(studentId));
                    request.getRequestDispatcher(
                        "/WEB-INF/employee/enrollments/register.jsp"
                    ).forward(request, response);
                    return;
                }

                if (enrollmentService.isAlreadyEnrolled(
                        studentId, courseId, academicYear, semester)) {
                    request.setAttribute("error",
                            "This student is already registered in this "
                            + "course for " + academicYear
                            + " (" + semester + "). "
                            + "— هذا الطالب مسجّل في هذا الكورس "
                            + "لهذا العام الدراسي والفصل.");
                    loadStudents(request);
                    request.setAttribute("selectedStudentId", studentId);
                    request.setAttribute("courses",
                        enrollmentService.getAvailableCourses(studentId));
                    request.getRequestDispatcher(
                        "/WEB-INF/employee/enrollments/register.jsp"
                    ).forward(request, response);
                    return;
                }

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

                String status = request.getParameter("enrollmentStatus");
                enrollment.setEnrollmentStatus(
                    (status == null || status.trim().isEmpty())
                        ? "Registered" : status.trim());

                enrollmentService.registerStudent(enrollment);

                FlashHelper.setMessage(request,
                        "Student registered successfully.");

            } else if ("update".equals(action)) {

                int id = Integer.parseInt(
                    request.getParameter("enrollmentId"));

                Enrollment enrollment =
                    enrollmentService.getEnrollmentById(id);

                if (enrollment == null
                        || enrollment.getStudent() == null
                        || enrollment.getCourse() == null) {
                    response.sendError(
                        HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                int courseId = Integer.parseInt(
                    request.getParameter("courseId"));
                String academicYear =
                    request.getParameter("academicYear");
                String semester = request.getParameter("semester");

                if (academicYear == null || academicYear.trim().isEmpty()
                        || semester == null || semester.trim().isEmpty()) {
                    throw new IllegalArgumentException(
                        "Academic Year and Semester are required.");
                }

                int studentId = enrollment.getStudent().getStudentId();

                if (courseId != enrollment.getCourse().getCourseId()
                        && enrollmentService.isEnrolledInCourse(
                            studentId, courseId)) {
                    request.setAttribute("error",
                        "This student is already enrolled in "
                        + "this course and cannot take it again.");
                    request.setAttribute("enrollment", enrollment);
                    List<Course> choices = new ArrayList<>();
                    choices.add(enrollment.getCourse());
                    choices.addAll(enrollmentService
                        .getAvailableCourses(studentId));
                    request.setAttribute("courses", choices);
                    request.getRequestDispatcher(
                        "/WEB-INF/employee/enrollments/edit.jsp"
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
