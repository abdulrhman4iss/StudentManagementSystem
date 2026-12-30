
// ‏شرح الملف | File explanation: ReportServlet - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).
package com.studentmanagement.controllers.admin;

import com.studentmanagement.entities.Enrollment;
import com.studentmanagement.controllers.Pagination;
import com.studentmanagement.entities.Student;
import com.studentmanagement.entities.Grade;
import com.studentmanagement.entities.Course;
import com.studentmanagement.services.BackgroundReportServiceBean;
import com.studentmanagement.services.GradeNotificationMDB;
import com.studentmanagement.services.CourseServiceBean;
import com.studentmanagement.services.EnrollmentServiceBean;
import com.studentmanagement.services.GradeServiceBean;
import com.studentmanagement.services.ReportServiceBean;
import com.studentmanagement.services.StudentServiceBean;
import com.studentmanagement.services.TeacherServiceBean;
import com.studentmanagement.services.DepartmentServiceBean;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

/**
 * Admin reports (read-only views of real data).
 *
 * Index:  /admin/reports
 * List:   /admin/reports?action=gpa[&q=...]
 *   FULL list of students with GPA / average summary, plus a
 *   SEARCH box (name or ID) at the top. No <select> dropdown.
 * Details: /admin/reports?action=result&studentId=ID
 *   Student info, overall GPA and average, and EVERY subject
 *   grouped by Academic Year + Semester with the score /
 *   letter grade / points of each subject.
 *
 * GPA and average are always computed by GradeServiceBean from
 * real grades (weighted by Credit Hours, 4.0 scale) and are
 * never left null.
 */
@WebServlet("/admin/reports")
public class ReportServlet extends HttpServlet {

    @EJB
    private ReportServiceBean reportService;

    @EJB
    private BackgroundReportServiceBean backgroundReportService;

    @EJB
    private GradeServiceBean gradeService;

    @EJB
    private StudentServiceBean studentService;

    @EJB
    private CourseServiceBean courseService;

    @EJB
    private EnrollmentServiceBean enrollmentService;

    @EJB
    private TeacherServiceBean teacherService;

    @EJB
    private DepartmentServiceBean departmentService;


    // Search inside the comprehensive report sections:
    // teacher rows and enrollment rows match the same
    // search word as the student / course sections.
    private boolean matches(String q, Object... values) {
        if (q == null || q.trim().isEmpty()) {
            return true;
        }
        String needle = q.trim().toLowerCase();
        for (Object value : values) {
            if (value != null && String.valueOf(value)
                    .toLowerCase().contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private List<ReportServiceBean.TeacherRow> filterTeacherRows(
            List<ReportServiceBean.TeacherRow> rows, String q) {
        List<ReportServiceBean.TeacherRow> filtered =
            new ArrayList<>();
        for (ReportServiceBean.TeacherRow row : rows) {
            if (matches(q, row.teacher.getTeacherId(),
                    row.teacher.getFullName(),
                    row.teacher.getEmail(),
                    row.teacher.getPhone(),
                    row.teacher.getDepartment() == null ? null
                        : row.teacher.getDepartment()
                            .getDepartmentName(),
                    row.courses, row.enrolled, row.graded,
                    String.format("%.2f", row.average))) {
                filtered.add(row);
            }
        }
        return filtered;
    }

    private List<Enrollment> filterEnrollments(
            List<Enrollment> enrollments, String q) {
        List<Enrollment> filtered = new ArrayList<>();
        for (Enrollment enrollment : enrollments) {
            if (matches(q, enrollment.getEnrollmentId(),
                    enrollment.getStudent() == null ? null
                        : enrollment.getStudent().getFullName(),
                    enrollment.getCourse() == null ? null
                        : enrollment.getCourse().getCourseName(),
                    enrollment.getCourse() == null ? null
                        : enrollment.getCourse().getCourseCode(),
                    enrollment.getCourse() == null
                        || enrollment.getCourse().getTeacher() == null
                        ? null
                        : enrollment.getCourse().getTeacher()
                            .getFullName(),
                    enrollment.getAcademicYear(),
                    enrollment.getEnrollmentStatus(),
                    enrollment.getGrade() == null ? null
                        : enrollment.getGrade().getScore(),
                    enrollment.getGrade() == null ? null
                        : enrollment.getGrade().getLetterGrade())) {
                filtered.add(enrollment);
            }
        }
        return filtered;
    }

    private boolean isAdmin(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        return session != null &&
            "Admin".equalsIgnoreCase(
                String.valueOf(session.getAttribute("role"))
            );
    }

    // Put aggregate report rows into the attributes the JSP
    // already reads: students + summaries {GPA, average, graded}.
    private void putStudentRows(HttpServletRequest request,
            List<ReportServiceBean.StudentRow> rows) {
        List<Student> students = new ArrayList<>();
        Map<Integer, double[]> summaries = new LinkedHashMap<>();
        for (ReportServiceBean.StudentRow row : rows) {
            students.add(row.student);
            summaries.put(row.student.getStudentId(),
                new double[] {row.gpa, row.average, row.graded,
                    row.highest, row.lowest});
        }
        request.setAttribute("students", students);
        request.setAttribute("summaries", summaries);
    }

    // Course aggregate rows -> the row maps the JSP reads.
    private List<Map<String, Object>> courseRowMaps(String q) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (ReportServiceBean.CourseRow row
                : reportService.courseReport(q)) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("course", row.course);
            map.put("enrolled", (int) row.enrolled);
            map.put("graded", (int) row.graded);
            map.put("average", row.average);
            map.put("highest", row.highest);
            map.put("lowest", row.lowest);
            rows.add(map);
        }
        return rows;
    }

    // Keep only the enrollments the search word matches
    // (course, teacher, year, semester, date, score...),
    // reusing the same JPQL search as the list pages.
    private List<Enrollment> filterByQuery(
            List<Enrollment> enrollments, String q) {
        if (q == null || q.trim().isEmpty()) {
            return enrollments;
        }
        java.util.Set<Integer> matching = new java.util.HashSet<>();
        for (Enrollment enrollment
                : enrollmentService.searchEnrollments(q)) {
            matching.add(enrollment.getEnrollmentId());
        }
        for (Grade grade : gradeService.searchGrades(q)) {
            if (grade.getEnrollment() != null) {
                matching.add(
                    grade.getEnrollment().getEnrollmentId());
            }
        }
        List<Enrollment> filtered = new ArrayList<>();
        for (Enrollment enrollment : enrollments) {
            if (matching.contains(enrollment.getEnrollmentId())) {
                filtered.add(enrollment);
            }
        }
        return filtered;
    }

    // Load everything the details page needs for one student.
    private void loadDetails(HttpServletRequest request, int studentId,
                             String q) {

        Student student =
            reportService.getStudentById(studentId);

        if (student == null) {
            return;
        }

        List<Enrollment> enrollments = filterByQuery(
            gradeService.getAllEnrollmentsByStudentId(studentId), q);

        List<Grade> grades =
            reportService.getGradesByStudentId(studentId);

        Map<Integer, Grade> gradesByEnrollment =
            new LinkedHashMap<>();

        for (Grade grade : grades) {
            if (grade.getEnrollment() == null) {
                continue;
            }
            gradesByEnrollment.put(
                grade.getEnrollment().getEnrollmentId(), grade);
        }

        // Group enrollments by term, in order.
        Map<String, List<Enrollment>> enrollmentsByTerm =
            new LinkedHashMap<>();
        List<String> terms = new ArrayList<>();

        for (Enrollment enrollment : enrollments) {
            String term = enrollment.getAcademicYear();

            if (!enrollmentsByTerm.containsKey(term)) {
                enrollmentsByTerm.put(term, new ArrayList<>());
                terms.add(term);
            }

            enrollmentsByTerm.get(term).add(enrollment);
        }

        // GPA / average per term, from the grades of that term.
        Map<String, double[]> termSummaries = new LinkedHashMap<>();

        for (String term : terms) {
            List<Grade> termGrades = new ArrayList<>();

            for (Enrollment enrollment : enrollmentsByTerm.get(term)) {
                Grade grade = gradesByEnrollment.get(
                    enrollment.getEnrollmentId());
                if (grade != null) {
                    termGrades.add(grade);
                }
            }

            termSummaries.put(term, new double[] {
                gradeService.calculateGPA(termGrades),
                gradeService.calculateAverageScore(termGrades),
                termGrades.size()
            });
        }

        request.setAttribute("student", student);
        request.setAttribute("enrollments", enrollments);
        request.setAttribute("grades", grades);
        request.setAttribute("gradesByEnrollment", gradesByEnrollment);
        request.setAttribute("enrollmentsByTerm", enrollmentsByTerm);
        request.setAttribute("terms", terms);
        request.setAttribute("termSummaries", termSummaries);
        request.setAttribute("gpa",
                gradeService.calculateGPA(grades));
        request.setAttribute("average",
                gradeService.calculateAverageScore(grades));
    }

    // Weekly assignment demo: show the background task state
    // (not started / running / done + result) on the index page.
    @SuppressWarnings("unchecked")
    private void exposeAsyncState(HttpServletRequest request) {
        request.setAttribute("gradeNotifications",
            GradeNotificationMDB.getNotifications());
        HttpSession session = request.getSession(false);
        Future<String> future = session == null ? null
            : (Future<String>) session.getAttribute("asyncReportFuture");
        if (future == null) {
            request.setAttribute("asyncState", "idle");
            return;
        }
        if (!future.isDone()) {
            request.setAttribute("asyncState", "running");
            return;
        }
        try {
            request.setAttribute("asyncState", "done");
            request.setAttribute("asyncResult", future.get());
        } catch (Exception ex) {
            request.setAttribute("asyncState", "done");
            request.setAttribute("asyncResult",
                "Background task failed: " + ex.getMessage());
        }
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

        if (action == null || action.equals("index")) {

            String q = request.getParameter("q");
            request.setAttribute("q", q == null ? "" : q.trim());
            exposeAsyncState(request);

            request.getRequestDispatcher(
                "/WEB-INF/admin/reports/index.jsp"
            ).forward(request, response);

        } else if (action.equals("asyncStart")) {

            // Start the @Asynchronous EJB task and return at once:
            // the Future comes back immediately, the work itself
            // runs in the background (about 5 seconds).
            long startedAt = System.currentTimeMillis();
            Future<String> future =
                backgroundReportService.generateComprehensiveReportAsync();
            long waitedMs = System.currentTimeMillis() - startedAt;
            request.getSession().setAttribute(
                "asyncReportFuture", future);
            request.setAttribute("q", "");
            request.setAttribute("asyncWaitedMs", waitedMs);
            exposeAsyncState(request);

            request.getRequestDispatcher(
                "/WEB-INF/admin/reports/index.jsp"
            ).forward(request, response);

        } else if (action.equals("asyncStatus")) {

            // Check the Future without blocking: running or done.
            request.setAttribute("q", "");
            exposeAsyncState(request);

            request.getRequestDispatcher(
                "/WEB-INF/admin/reports/index.jsp"
            ).forward(request, response);


        } else if (action.equals("all")) {

            // Comprehensive report: GPA / students, teachers,
            // courses and enrollments in one printable page.
            String q = request.getParameter("q");

            request.setAttribute("studentCount",
                studentService.countStudents());
            request.setAttribute("departmentCount",
                departmentService.countDepartments());
            request.setAttribute("teacherCount",
                teacherService.countTeachers());
            request.setAttribute("courseCount",
                courseService.countCourses());
            request.setAttribute("enrollmentCount",
                enrollmentService.countEnrollments());
            request.setAttribute("gradeCount",
                gradeService.countGrades());

            request.setAttribute("studentRows",
                reportService.studentReport(q, false, false, 0, 0));
            request.setAttribute("teacherRows",
                filterTeacherRows(reportService.teacherReport(), q));
            request.setAttribute("courseRows", courseRowMaps(q));
            request.setAttribute("enrollments",
                filterEnrollments(
                    reportService.enrollmentReport(), q));
            request.setAttribute("q", q == null ? "" : q.trim());

            request.getRequestDispatcher(
                "/WEB-INF/admin/reports/all.jsp"
            ).forward(request, response);

        } else if (action.equals("gpa")) {

            // Search by anything (name, ID, email, department,
            // course, teacher, date, score, GPA, average...)
            // with JPQL joins + aggregates + GROUP BY, and
            // pagination inside the query itself.
            String q = request.getParameter("q");

            long total = reportService.countStudentReport(q, false);
            int page = Pagination.pageNumber(request, total);

            putStudentRows(request, reportService.studentReport(
                q, false, false,
                (page - 1) * Pagination.PAGE_SIZE,
                Pagination.PAGE_SIZE));
            Pagination.expose(request, page, total,
                Pagination.base(request,
                    "/admin/reports?action=gpa", q));
            request.setAttribute("q", q == null ? "" : q.trim());

            request.getRequestDispatcher(
                "/WEB-INF/admin/reports/gpa.jsp"
            ).forward(request, response);

        } else if (action.equals("top")) {

            // Top 10 by GPA: HAVING keeps only graded students,
            // ORDER BY the computed GPA, max 10 rows - and the
            // same search-by-anything box filters them.
            String q = request.getParameter("q");
            String dept = request.getParameter("department");
            String limitParam = request.getParameter("limit");
            int limit = 10;
            try { limit = Integer.parseInt(limitParam); } catch (Exception ignored) { }
            if (limit != 1 && limit != 3 && limit != 5 && limit != 10) limit = 10;
            String effectiveQ = q == null ? "" : q.trim();
            if (dept != null && !dept.trim().isEmpty()) effectiveQ = (effectiveQ + " " + dept.trim()).trim();
            putStudentRows(request, reportService.studentReport(
                effectiveQ, true, true, 0, limit));
            request.setAttribute("q", q == null ? "" : q.trim());
            request.setAttribute("department", dept == null ? "" : dept.trim());
            request.setAttribute("limit", limit);
            request.setAttribute("departments", departmentService.getAllDepartments());

            request.getRequestDispatcher(
                "/WEB-INF/admin/reports/top.jsp"
            ).forward(request, response);

        } else if (action.equals("courses")) {

            // One aggregate row per course (enrolled / graded /
            // average) with search by anything, paginated.
            String q = request.getParameter("q");

            List<Map<String, Object>> rows = courseRowMaps(q);

            request.setAttribute("rows",
                Pagination.apply(request, rows,
                    Pagination.base(request,
                        "/admin/reports?action=courses", q)));
            request.setAttribute("q", q == null ? "" : q.trim());

            request.getRequestDispatcher(
                "/WEB-INF/admin/reports/courses.jsp"
            ).forward(request, response);

        } else if (action.equals("result")) {

            try {

                int studentId = Integer.parseInt(
                    request.getParameter("studentId")
                );

                String q = request.getParameter("q");
                request.setAttribute("q", q == null ? "" : q.trim());
                loadDetails(request, studentId, q);

                if (request.getAttribute("student") == null) {
                    response.sendError(
                        HttpServletResponse.SC_NOT_FOUND
                    );
                    return;
                }

                request.getRequestDispatcher(
                    "/WEB-INF/admin/reports/results.jsp"
                ).forward(request, response);

            } catch (NumberFormatException ex) {

                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST
                );
            }

        } else {

            response.sendError(
                HttpServletResponse.SC_NOT_FOUND
            );
        }
    }
}
