package com.studentmanagement.controllers.employee;

import com.studentmanagement.controllers.FlashHelper;
import com.studentmanagement.controllers.Pagination;
import com.studentmanagement.entities.Course;
import com.studentmanagement.entities.Enrollment;
import com.studentmanagement.entities.Grade;
import com.studentmanagement.services.CourseServiceBean;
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

            List<Grade> grades = gradeService.getAllGrades();

            if (q != null && !q.trim().isEmpty()) {
                String needle = q.trim().toLowerCase();
                List<Grade> filtered = new ArrayList<>();
                for (Grade grade : grades) {
                    if (grade.getEnrollment() != null
                            && grade.getEnrollment().getStudent() != null
                            && grade.getEnrollment().getStudent()
                                .getFullName() != null
                            && grade.getEnrollment().getStudent()
                                .getFullName().toLowerCase()
                                .contains(needle)) {
                        filtered.add(grade);
                    }
                }
                grades = filtered;
            }

            // Optional filter: only the grades of one course
            // (linked from the employee courses list).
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
                    List<Grade> filtered = new ArrayList<>();
                    for (Grade grade : grades) {
                        if (grade.getEnrollment() != null
                                && grade.getEnrollment().getCourse() != null
                                && grade.getEnrollment().getCourse()
                                    .getCourseId() == courseId) {
                            filtered.add(grade);
                        }
                    }
                    grades = filtered;
                } catch (NumberFormatException e) {
                    response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }
            }

            request.setAttribute("course", course);
            request.setAttribute("grades",
                Pagination.apply(request, grades,
                    Pagination.base(request,
                        course == null
                            ? "/employee/grades"
                            : "/employee/grades?courseId="
                                + course.getCourseId(), q)));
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
                        "Grades saved successfully.");

                response.sendRedirect(
                    request.getContextPath() + "/employee/grades"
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

                gradeService.updateGrade(grade);

                FlashHelper.setMessage(request,
                        "Grade updated successfully.");

                response.sendRedirect(
                    request.getContextPath() + "/employee/grades"
                );

            } else {

                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND
                );
            }
        } catch (NumberFormatException e) {
            if ("update".equals(action)) {
                FlashHelper.setError(request,
                        "Please enter a valid numeric Score.");
                response.sendRedirect(
                    request.getContextPath() + "/employee/grades"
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
