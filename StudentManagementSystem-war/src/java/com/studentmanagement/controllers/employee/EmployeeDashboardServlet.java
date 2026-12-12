package com.studentmanagement.controllers.employee;

import com.studentmanagement.services.CourseServiceBean;
import com.studentmanagement.services.DepartmentServiceLocal;
import com.studentmanagement.services.EnrollmentServiceBean;
import com.studentmanagement.services.GradeServiceBean;
import com.studentmanagement.services.StudentServiceBean;
import com.studentmanagement.services.TeacherServiceBean;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/employee/dashboard")
public class EmployeeDashboardServlet extends HttpServlet {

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

    private boolean isEmployee(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        return session != null &&
            "Employee".equalsIgnoreCase(
                String.valueOf(session.getAttribute("role"))
            );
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
            "/WEB-INF/employee/dashboard.jsp"
        ).forward(request, response);
    }
}
