package com.studentmanagement.controllers.admin;

import com.studentmanagement.services.CourseServiceBean;
import com.studentmanagement.services.DepartmentServiceLocal;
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
    private DepartmentServiceLocal departmentService;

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
                studentService.getAllStudents().size());
        request.setAttribute("departmentCount",
                departmentService.getAllDepartments().size());
        request.setAttribute("teacherCount",
                teacherService.getAllTeachers().size());
        request.setAttribute("courseCount",
                courseService.getAllCourses().size());
        request.setAttribute("enrollmentCount",
                enrollmentService.getAllEnrollments().size());
        request.setAttribute("gradeCount",
                gradeService.getAllGrades().size());

        request.getRequestDispatcher(
            "/WEB-INF/admin/dashboard.jsp"
        ).forward(request, response);
    }
}
