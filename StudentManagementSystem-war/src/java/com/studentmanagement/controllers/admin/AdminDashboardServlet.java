package com.studentmanagement.controllers.admin;
// ‏شرح الملف | File explanation: AdminDashboardServlet - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

import com.studentmanagement.services.CourseServiceBean;
import com.studentmanagement.services.DepartmentServiceBean;
import com.studentmanagement.services.EnrollmentServiceBean;
import com.studentmanagement.services.GradeServiceBean;
import com.studentmanagement.services.StudentServiceBean;
import com.studentmanagement.services.TeacherServiceBean;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    @EJB
    private StudentServiceBean studentService;

    @EJB
    private DepartmentServiceBean departmentService;

    @EJB
    private TeacherServiceBean teacherService;

    @EJB
    private CourseServiceBean courseService;

    @EJB
    private EnrollmentServiceBean enrollmentService;

    @EJB
    private GradeServiceBean gradeService;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("role") == null) {
            response.sendRedirect(
                request.getContextPath() + "/login"
            );
            return;
        }

        String role = session.getAttribute("role").toString();

        if (!role.equalsIgnoreCase("Admin")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // Real counts from the database for the stat cards.
        // No invented numbers: every value is counted live.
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

        request.getRequestDispatcher(
            "/WEB-INF/admin/dashboard.jsp"
        ).forward(request, response);
    }
}
