package com.studentmanagement.controllers.employee;
// ‏شرح الملف | File explanation: EmployeeEnrollmentServlet - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

import com.studentmanagement.controllers.FlashHelper;
import com.studentmanagement.controllers.Pagination;
import com.studentmanagement.entities.Course;
import com.studentmanagement.entities.Department;
import com.studentmanagement.entities.Enrollment;
import com.studentmanagement.entities.Student;
import com.studentmanagement.services.CourseServiceBean;
import com.studentmanagement.services.DepartmentServiceBean;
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
 * course, and view the students of one course. Employees never
 * edit or delete enrollments — that stays with the Admin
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

    @EJB
    private DepartmentServiceBean departmentService;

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

        if (!isEmployee(request)) {
            response.sendRedirect(
                    request.getContextPath() + "/login");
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
                    Pagination.base(request, "/employee/enrollments", q)));
            request.setAttribute("q", q == null ? "" : q.trim());

            request.getRequestDispatcher(
                    "/WEB-INF/employee/enrollments/list.jsp"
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
                "/WEB-INF/employee/enrollments/register.jsp"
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
            List<Enrollment> enrollments = new ArrayList<>();
            for (Enrollment enrollment : source) {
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
                        + "&courseId=" + courseId, q)));
            request.setAttribute("q", q == null ? "" : q.trim());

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
                        "/WEB-INF/employee/enrollments/register.jsp"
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
                            "/WEB-INF/employee/enrollments/register.jsp"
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
                            "/WEB-INF/employee/enrollments/register.jsp"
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
