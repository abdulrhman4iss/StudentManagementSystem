package com.studentmanagement.controllers.employee;
// ‏شرح الملف | File explanation: EmployeeDashboardServlet - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

import com.studentmanagement.services.CourseServiceBean;
import com.studentmanagement.services.DepartmentServiceBean;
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
    private DepartmentServiceBean departmentService;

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
            "/WEB-INF/employee/dashboard.jsp"
        ).forward(request, response);
    }
}
