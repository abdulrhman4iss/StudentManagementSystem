
package com.studentmanagement.controllers.admin;

import com.studentmanagement.entities.Enrollment;
import com.studentmanagement.controllers.Pagination;
import com.studentmanagement.entities.Student;
import com.studentmanagement.entities.Grade;
import com.studentmanagement.entities.Course;
import com.studentmanagement.services.CourseServiceBean;
import com.studentmanagement.services.EnrollmentServiceBean;
import com.studentmanagement.services.GradeServiceBean;
import com.studentmanagement.services.ReportServiceBean;
import com.studentmanagement.services.StudentServiceBean;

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
    private GradeServiceBean gradeService;

    @EJB
    private StudentServiceBean studentService;

    @EJB
    private CourseServiceBean courseService;

    @EJB
    private EnrollmentServiceBean enrollmentService;

    private boolean isAdmin(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        return session != null &&
            "Admin".equalsIgnoreCase(
                String.valueOf(session.getAttribute("role"))
            );
    }

    // One row of the list: GPA, average and graded-course count
    // of a student, computed once from all grades (one query).
    private void loadSummaries(HttpServletRequest request,
                               List<Student> students) {

        Map<Integer, double[]> summaries = new LinkedHashMap<>();

        List<Grade> allGrades = gradeService.getAllGrades();

        Map<Integer, List<Grade>> gradesByStudent =
            new LinkedHashMap<>();

        for (Grade grade : allGrades) {
            if (grade.getEnrollment() == null
                    || grade.getEnrollment().getStudent() == null) {
                continue;
            }
            int studentId = grade.getEnrollment()
                                 .getStudent().getStudentId();
            gradesByStudent
                .computeIfAbsent(studentId, k -> new ArrayList<>())
                .add(grade);
        }

        for (Student student : students) {
            List<Grade> grades =
                gradesByStudent.get(student.getStudentId());

            if (grades == null) {
                grades = new ArrayList<>();
            }

            double[] summary = new double[] {
                gradeService.calculateGPA(grades),
                gradeService.calculateAverageScore(grades),
                grades.size()
            };

            summaries.put(student.getStudentId(), summary);
        }

        request.setAttribute("summaries", summaries);
    }

    // Load everything the details page needs for one student.
    private void loadDetails(HttpServletRequest request, int studentId) {

        Student student =
            reportService.getStudentById(studentId);

        if (student == null) {
            return;
        }

        List<Enrollment> enrollments =
            gradeService.getAllEnrollmentsByStudentId(studentId);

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
            String term = enrollment.getAcademicYear()
                + " | " + enrollment.getSemester();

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

            request.getRequestDispatcher(
                "/WEB-INF/admin/reports/index.jsp"
            ).forward(request, response);

        } else if (action.equals("gpa")) {

            String q = request.getParameter("q");

            List<Student> students =
                (q == null || q.trim().isEmpty())
                    ? reportService.getAllStudents()
                    : studentService.searchStudents(q);

            students = Pagination.apply(request, students,
                Pagination.base(request,
                    "/admin/reports?action=gpa", q));

            request.setAttribute("students", students);
            request.setAttribute("q", q == null ? "" : q.trim());

            loadSummaries(request, students);

            request.getRequestDispatcher(
                "/WEB-INF/admin/reports/gpa.jsp"
            ).forward(request, response);

        } else if (action.equals("top")) {

            // Top 10 students by GPA (only students with at
            // least one graded course). The GPA / average of
            // every student is computed once by loadSummaries.
            List<Student> all = reportService.getAllStudents();

            loadSummaries(request, all);

            @SuppressWarnings("unchecked")
            Map<Integer, double[]> summaries =
                (Map<Integer, double[]>) request.getAttribute("summaries");

            List<Student> ranked = new ArrayList<>();
            for (Student student : all) {
                double[] summary = summaries == null
                    ? null : summaries.get(student.getStudentId());
                if (summary != null && (int) summary[2] > 0) {
                    ranked.add(student);
                }
            }

            ranked.sort((a, b) -> {
                double ga = summaries.get(a.getStudentId())[0];
                double gb = summaries.get(b.getStudentId())[0];
                return Double.compare(gb, ga);
            });

            if (ranked.size() > 10) {
                ranked = ranked.subList(0, 10);
            }

            request.setAttribute("students", ranked);

            request.getRequestDispatcher(
                "/WEB-INF/admin/reports/top.jsp"
            ).forward(request, response);

        } else if (action.equals("courses")) {

            // One row per course: enrolled count, graded count
            // and average score, from the existing services.
            List<Grade> allGrades = gradeService.getAllGrades();
            List<Enrollment> allEnrollments =
                enrollmentService.getAllEnrollments();

            List<Map<String, Object>> rows = new ArrayList<>();

            for (Course course : courseService.getAllCourses()) {

                int courseId = course.getCourseId();
                int enrolled = 0;

                for (Enrollment enrollment : allEnrollments) {
                    if (enrollment.getCourse() != null
                            && enrollment.getCourse().getCourseId()
                                == courseId) {
                        enrolled++;
                    }
                }

                int graded = 0;
                double total = 0;

                for (Grade grade : allGrades) {
                    if (grade.getEnrollment() != null
                            && grade.getEnrollment().getCourse() != null
                            && grade.getEnrollment().getCourse()
                                .getCourseId() == courseId
                            && grade.getScore() != null) {
                        graded++;
                        total += grade.getScore().doubleValue();
                    }
                }

                Map<String, Object> row = new LinkedHashMap<>();
                row.put("course", course);
                row.put("enrolled", enrolled);
                row.put("graded", graded);
                row.put("average",
                    graded == 0 ? 0 : total / graded);
                rows.add(row);
            }

            request.setAttribute("rows", rows);

            request.getRequestDispatcher(
                "/WEB-INF/admin/reports/courses.jsp"
            ).forward(request, response);

        } else if (action.equals("result")) {

            try {

                int studentId = Integer.parseInt(
                    request.getParameter("studentId")
                );

                loadDetails(request, studentId);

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
