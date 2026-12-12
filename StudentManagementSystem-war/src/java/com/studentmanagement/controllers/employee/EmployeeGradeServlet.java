package com.studentmanagement.controllers.employee;

import com.studentmanagement.controllers.FlashHelper;
import com.studentmanagement.controllers.Pagination;
import com.studentmanagement.entities.Course;
import com.studentmanagement.entities.Enrollment;
import com.studentmanagement.entities.Grade;
import com.studentmanagement.entities.Student;
import com.studentmanagement.services.CourseServiceBean;
import com.studentmanagement.services.EnrollmentServiceBean;
import com.studentmanagement.services.GradeServiceBean;
import com.studentmanagement.services.StudentServiceBean;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Employee grades: view the list, add grades for a student and
 * edit a grade. The flows mirror the admin GradeServlet
 * (see com.studentmanagement.controllers.admin.GradeServlet):
 * only the Score is entered, Letter Grade and Grade Points are
 * always recalculated by GradeServiceBean. Employees never
 * delete grades — that stays with the Admin.
 */
@WebServlet("/employee/grades")
public class EmployeeGradeServlet extends HttpServlet {

    @EJB
    private GradeServiceBean gradeService;

    @EJB
    private StudentServiceBean studentService;

    @EJB
    private CourseServiceBean courseService;

    @EJB
    private EnrollmentServiceBean enrollmentService;

    private boolean isEmployee(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        return session != null
                && "Employee".equalsIgnoreCase(
                    String.valueOf(session.getAttribute("role")));
    }

    // Load students, enrollments and existing grades for Add page
    private void loadAddData(
            HttpServletRequest request,
            Integer studentId) {

        request.setAttribute(
            "students",
            studentService.getAllStudents()
        );

        if (studentId != null) {

            request.setAttribute("selectedStudentId", studentId);

            List<Enrollment> enrollments =
                gradeService.getEnrollmentsByStudentId(studentId);

            List<Grade> grades =
                gradeService.getGradesByStudentId(studentId);

            Map<Integer, Grade> gradesByEnrollment =
                new HashMap<>();

            for (Grade grade : grades) {

                int enrollmentId =
                    grade.getEnrollment().getEnrollmentId();

                gradesByEnrollment.put(enrollmentId, grade);
            }

            request.setAttribute("enrollments", enrollments);

            request.setAttribute(
                "gradesByEnrollment",
                gradesByEnrollment
            );
        }
    }

    // Load one student with ALL his subjects (grouped by term)
    // and their grades, for the Details / Edit Grades page.
    // Returns false when the student does not exist.
    private boolean loadStudentDetails(
            HttpServletRequest request, int studentId) {

        Student student = studentService.getStudentById(studentId);

        if (student == null) {
            return false;
        }

        List<Enrollment> enrollments =
            gradeService.getAllEnrollmentsByStudentId(studentId);

        List<Grade> grades =
            gradeService.getGradesByStudentId(studentId);

        Map<Integer, Grade> gradesByEnrollment =
            new LinkedHashMap<>();

        for (Grade grade : grades) {
            if (grade.getEnrollment() != null) {
                gradesByEnrollment.put(
                    grade.getEnrollment().getEnrollmentId(), grade);
            }
        }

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

        request.setAttribute("student", student);
        request.setAttribute("enrollments", enrollments);
        request.setAttribute("enrollmentsByTerm", enrollmentsByTerm);
        request.setAttribute("terms", terms);
        request.setAttribute("gradesByEnrollment", gradesByEnrollment);
        request.setAttribute("averageScore",
            gradeService.calculateAverageScore(grades));
        request.setAttribute("gpa",
            gradeService.calculateGPA(grades));
        return true;
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if (!isEmployee(request)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");

        if (action == null || action.equals("list")) {

            String q = request.getParameter("q");

            // Optional filter: only the grades of one course
            // (linked from the employee courses list). In this
            // mode one row = one student in that course.
            String courseIdValue = request.getParameter("courseId");
            Course course = null;
            if (courseIdValue != null
                    && !courseIdValue.trim().isEmpty()) {
                try {
                    int courseId =
                        Integer.parseInt(courseIdValue.trim());
                    course = courseService.getCourseById(courseId);
                    if (course == null) {
                        response.sendError(
                            HttpServletResponse.SC_NOT_FOUND);
                        return;
                    }
                } catch (NumberFormatException e) {
                    response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }

                List<Grade> grades = new ArrayList<>();
                for (Grade grade : gradeService.getAllGrades()) {
                    if (grade.getEnrollment() == null
                            || grade.getEnrollment().getCourse() == null
                            || grade.getEnrollment().getCourse()
                                .getCourseId() != course.getCourseId()) {
                        continue;
                    }
                    if (q != null && !q.trim().isEmpty()
                            && (grade.getEnrollment().getStudent() == null
                                || grade.getEnrollment().getStudent()
                                    .getFullName() == null
                                || !grade.getEnrollment().getStudent()
                                    .getFullName().toLowerCase()
                                    .contains(q.trim().toLowerCase()))) {
                        continue;
                    }
                    grades.add(grade);
                }

                request.setAttribute("course", course);
                request.setAttribute("grades",
                    Pagination.apply(request, grades,
                        Pagination.base(request,
                            "/employee/grades?courseId="
                                + course.getCourseId(), q)));
                request.setAttribute("q", q == null ? "" : q.trim());

                request.getRequestDispatcher(
                        "/WEB-INF/employee/grades/list.jsp")
                        .forward(request, response);
                return;
            }

            // Default: ONE row per STUDENT (never repeated per
            // subject). Details/Edit opens all his subjects.
            List<Student> students =
                (q == null || q.trim().isEmpty())
                    ? studentService.getAllStudents()
                    : studentService.searchStudents(q);

            // studentId -> { subjects count, graded count }
            Map<Integer, int[]> counts = new LinkedHashMap<>();
            Map<Integer, Set<Integer>> coursesByStudent =
                new LinkedHashMap<>();

            for (Enrollment enrollment :
                    enrollmentService.getAllEnrollments()) {
                if (enrollment.getStudent() == null
                        || enrollment.getCourse() == null) {
                    continue;
                }
                coursesByStudent
                    .computeIfAbsent(
                        enrollment.getStudent().getStudentId(),
                        k -> new HashSet<>())
                    .add(enrollment.getCourse().getCourseId());
            }

            Map<Integer, Integer> gradedByStudent =
                new LinkedHashMap<>();

            for (Grade grade : gradeService.getAllGrades()) {
                if (grade.getEnrollment() == null
                        || grade.getEnrollment().getStudent() == null) {
                    continue;
                }
                int sid = grade.getEnrollment()
                               .getStudent().getStudentId();
                gradedByStudent.merge(sid, 1, Integer::sum);
            }

            for (Student student : students) {
                Set<Integer> courses =
                    coursesByStudent.get(student.getStudentId());
                counts.put(student.getStudentId(), new int[] {
                    courses == null ? 0 : courses.size(),
                    gradedByStudent.getOrDefault(
                        student.getStudentId(), 0)
                });
            }

            request.setAttribute("course", null);
            request.setAttribute("counts", counts);
            request.setAttribute("students",
                Pagination.apply(request, students,
                    Pagination.base(request,
                        "/employee/grades", q)));
            request.setAttribute("q", q == null ? "" : q.trim());

            request.getRequestDispatcher(
                    "/WEB-INF/employee/grades/list.jsp")
                    .forward(request, response);

        } else if (action.equals("add")) {

            Integer studentId = null;

            String studentIdValue =
                request.getParameter("studentId");

            if (studentIdValue != null &&
                !studentIdValue.trim().isEmpty()) {

                studentId = Integer.parseInt(studentIdValue);
            }

            loadAddData(request, studentId);

            request.getRequestDispatcher(
                "/WEB-INF/employee/grades/add.jsp"
            ).forward(request, response);

        } else if (action.equals("student")) {

            try {
                int studentId = Integer.parseInt(
                    request.getParameter("studentId"));

                if (!loadStudentDetails(request, studentId)) {
                    response.sendError(
                        HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                request.getRequestDispatcher(
                    "/WEB-INF/employee/grades/student.jsp"
                ).forward(request, response);

            } catch (NumberFormatException e) {
                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST);
            }

        } else if (action.equals("edit")) {

            int id = Integer.parseInt(
                request.getParameter("id")
            );

            Grade grade = gradeService.getGradeById(id);

            if (grade == null) {
                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND
                );
                return;
            }

            request.setAttribute("grade", grade);

            request.getRequestDispatcher(
                "/WEB-INF/employee/grades/edit.jsp"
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
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");

        int updateStudentId = 0;

        try {
            if ("add".equals(action)) {

                String studentIdValue =
                    request.getParameter("studentId");

                if (studentIdValue == null ||
                    studentIdValue.trim().isEmpty()) {

                    response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST
                    );
                    return;
                }

                int studentId =
                    Integer.parseInt(studentIdValue);

                String[] enrollmentIds =
                    request.getParameterValues("enrollmentId");

                List<Grade> grades = new ArrayList<>();

                // Check that submitted enrollments belong to this student
                List<Enrollment> studentEnrollments =
                    gradeService.getEnrollmentsByStudentId(studentId);

                Set<Integer> allowedEnrollmentIds =
                    new HashSet<>();

                for (Enrollment enrollment : studentEnrollments) {
                    allowedEnrollmentIds.add(
                        enrollment.getEnrollmentId()
                    );
                }

                if (enrollmentIds != null) {

                    for (String enrollmentIdValue : enrollmentIds) {

                        int enrollmentId =
                            Integer.parseInt(enrollmentIdValue);

                        if (!allowedEnrollmentIds.contains(enrollmentId)) {
                            response.sendError(
                                HttpServletResponse.SC_BAD_REQUEST
                            );
                            return;
                        }

                        // Only the Score is required from the form.
                        String score =
                            request.getParameter(
                                "score_" + enrollmentId
                            );

                        if (score == null || score.trim().isEmpty()) {
                            continue;
                        }

                        BigDecimal scoreValue =
                            new BigDecimal(score);

                        if (scoreValue.compareTo(BigDecimal.ZERO) < 0 ||
                            scoreValue.compareTo(new BigDecimal("100")) > 0) {

                            request.setAttribute(
                                "errorMessage",
                                "Score must be between 0 and 100."
                            );

                            loadAddData(request, studentId);

                            request.getRequestDispatcher(
                                "/WEB-INF/employee/grades/add.jsp"
                            ).forward(request, response);

                            return;
                        }

                        Enrollment enrollment = new Enrollment();
                        enrollment.setEnrollmentId(enrollmentId);

                        Grade grade = new Grade();
                        grade.setEnrollment(enrollment);
                        grade.setScore(scoreValue);

                        grades.add(grade);
                    }
                }

                if (!grades.isEmpty()) {
                    gradeService.saveGrades(grades);
                }

                FlashHelper.setMessage(request,
                        "Grades saved successfully. تم حفظ الدرجات بنجاح.");

                response.sendRedirect(
                    request.getContextPath()
                    + "/employee/grades?action=student&studentId="
                    + studentId
                );

            } else if ("update".equals(action)) {

                Grade grade = new Grade();

                grade.setGradeId(
                    Integer.parseInt(
                        request.getParameter("gradeId")
                    )
                );

                // Only the Score is read: Letter Grade and Grade
                // Points are recalculated by the service.
                grade.setScore(
                    new BigDecimal(
                        request.getParameter("score")
                    )
                );

                Grade oldGrade =
                    gradeService.getGradeById(grade.getGradeId());

                if (oldGrade == null) {
                    response.sendError(
                        HttpServletResponse.SC_NOT_FOUND
                    );
                    return;
                }

                if (oldGrade.getEnrollment() != null
                        && oldGrade.getEnrollment().getStudent() != null) {
                    updateStudentId = oldGrade.getEnrollment()
                        .getStudent().getStudentId();
                }

                gradeService.updateGrade(grade);

                FlashHelper.setMessage(request,
                        "Grade updated successfully. "
                        + "تم تحديث الدرجة بنجاح.");

                response.sendRedirect(
                    request.getContextPath()
                    + (updateStudentId > 0
                        ? "/employee/grades?action=student&studentId="
                            + updateStudentId
                        : "/employee/grades")
                );

            } else {

                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND
                );
            }
        } catch (NumberFormatException e) {
            if ("update".equals(action)) {
                FlashHelper.setError(request,
                        "Please enter a valid numeric Score. "
                        + "من فضلك أدخل درجة رقمية صحيحة.");
                response.sendRedirect(
                    request.getContextPath()
                    + (updateStudentId > 0
                        ? "/employee/grades?action=student&studentId="
                            + updateStudentId
                        : "/employee/grades")
                );
                return;
            }
            request.setAttribute(
                "errorMessage",
                "Please enter a valid numeric Score."
            );
            String studentIdValue =
                request.getParameter("studentId");
            Integer studentId = null;
            if (studentIdValue != null
                    && !studentIdValue.trim().isEmpty()) {
                try {
                    studentId = Integer.parseInt(studentIdValue);
                } catch (NumberFormatException ignored) {
                }
            }
            loadAddData(request, studentId);
            request.getRequestDispatcher(
                "/WEB-INF/employee/grades/add.jsp"
            ).forward(request, response);
        } catch (RuntimeException e) {
            FlashHelper.setError(request,
                    FlashHelper.validationOrFriendlyErrorMessage(e));
            response.sendRedirect(
                request.getContextPath() + "/employee/grades"
            );
        }
    }
}
