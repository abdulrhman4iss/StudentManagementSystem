package com.studentmanagement.controllers.employee;
// ‏شرح الملف | File explanation: ResultServlet - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

import com.studentmanagement.entities.Course;
import com.studentmanagement.entities.Enrollment;
import com.studentmanagement.controllers.Pagination;
import com.studentmanagement.entities.Student;
import com.studentmanagement.entities.Grade;
import com.studentmanagement.services.CourseServiceBean;
import com.studentmanagement.services.EnrollmentServiceBean;
import com.studentmanagement.services.StudentServiceBean;
import com.studentmanagement.services.GradeServiceBean;
import com.studentmanagement.services.ReportServiceBean;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Employee results (read-only).
 *
 * List: /employee/results
 *   Shows the FULL list of students with their GPA / average
 *   summary, plus a SEARCH box (name or ID) at the top.
 *   No <select> dropdown: with 1000 students a dropdown is
 *   unusable.
 *
 * Details: /employee/results?action=details&studentId=ID
 *   Shows the student, his overall GPA and average, and EVERY
 *   subject grouped by Academic Year + Semester, with the
 *   score / letter grade / points of each subject.
 *
 * GPA and average are always computed by GradeServiceBean from
 * real grades (weighted by Credit Hours, 4.0 scale) and are
 * never left null.
 */
@WebServlet("/employee/results")
public class ResultServlet extends HttpServlet {

    @EJB
    private StudentServiceBean studentService;

    @EJB
    private GradeServiceBean gradeService;

    @EJB
    private CourseServiceBean courseService;

    @EJB
    private EnrollmentServiceBean enrollmentService;

    @EJB
    private ReportServiceBean reportService;

    private boolean isEmployee(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        return session != null
                && "Employee".equalsIgnoreCase(
                    String.valueOf(session.getAttribute("role")));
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

        Student student = studentService.getStudentById(studentId);

        if (student == null) {
            return;
        }

        List<Enrollment> enrollments = filterByQuery(
            gradeService.getAllEnrollmentsByStudentId(studentId), q);

        List<Grade> grades =
            gradeService.getGradesByStudentId(studentId);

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

        request.setAttribute("selectedStudent", student);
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

        if ("courses".equals(action)) {

            // One aggregate row per course (enrolled / graded /
            // average) with search by anything, paginated -
            // the same JPQL report query as the admin side.
            String q = request.getParameter("q");

            List<Map<String, Object>> rows = courseRowMaps(q);

            request.setAttribute("rows",
                Pagination.apply(request, rows,
                    Pagination.base(request,
                        "/employee/results?action=courses", q)));
            request.setAttribute("q", q == null ? "" : q.trim());

            request.getRequestDispatcher(
                "/WEB-INF/employee/results/courses.jsp"
            ).forward(request, response);
            return;
        }

        if ("details".equals(action)) {

            try {
                int studentId = Integer.parseInt(
                    request.getParameter("studentId"));

                String q = request.getParameter("q");
                request.setAttribute("q", q == null ? "" : q.trim());
                loadDetails(request, studentId, q);

                if (request.getAttribute("selectedStudent") == null) {
                    response.sendError(
                        HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                request.getRequestDispatcher(
                    "/WEB-INF/employee/results/gpa.jsp"
                ).forward(request, response);
                return;

            } catch (NumberFormatException e) {
                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
        }

        // List + search by anything (name, ID, email,
        // department, course, teacher, date, score, GPA,
        // average...) with JPQL joins + aggregates + GROUP BY
        // and pagination inside the query itself.
        String q = request.getParameter("q");

        long total = reportService.countStudentReport(q, false);
        int page = Pagination.pageNumber(request, total);

        putStudentRows(request, reportService.studentReport(
            q, false, false,
            (page - 1) * Pagination.PAGE_SIZE,
            Pagination.PAGE_SIZE));
        Pagination.expose(request, page, total,
            Pagination.base(request, "/employee/results", q));
        request.setAttribute("q", q == null ? "" : q.trim());

        request.getRequestDispatcher(
            "/WEB-INF/employee/results/list.jsp"
        ).forward(request, response);
    }
}
