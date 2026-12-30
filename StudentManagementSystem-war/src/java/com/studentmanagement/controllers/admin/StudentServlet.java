
// ‏شرح الملف | File explanation: StudentServlet - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).
package com.studentmanagement.controllers.admin;
import com.studentmanagement.controllers.FlashHelper;
import com.studentmanagement.controllers.ValidationUtil;
import com.studentmanagement.controllers.Pagination;

import com.studentmanagement.entities.Student;
import com.studentmanagement.entities.Department;
import com.studentmanagement.services.StudentServiceBean;
import com.studentmanagement.services.DepartmentServiceBean;
import com.studentmanagement.services.CourseServiceBean;
import com.studentmanagement.services.EnrollmentServiceBean;
import com.studentmanagement.services.GradeServiceBean;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/admin/students")
public class StudentServlet extends HttpServlet {

    @EJB
    private StudentServiceBean studentService;

    @EJB
    private DepartmentServiceBean departmentService;

    @EJB
    private CourseServiceBean courseService;

    @EJB
    private EnrollmentServiceBean enrollmentService;

    @EJB
    private GradeServiceBean gradeService;

    // Data for the Add Student page: departments + every course
    // (each with its teacher and department, for the checkboxes).
    private void loadAddData(HttpServletRequest request) {

        request.setAttribute(
            "departments",
            departmentService.getAllDepartments()
        );

        request.setAttribute(
            "courses",
            courseService.getAllCourses()
        );
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            !"Admin".equalsIgnoreCase(
                String.valueOf(session.getAttribute("role")))) {

            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");

        if (action == null || action.equals("list")) {

            String q = request.getParameter("q");

            request.setAttribute(
                "students",
                Pagination.apply(request,
                    studentService.searchStudents(q),
                    Pagination.base(request, "/admin/students", q))
            );

            request.setAttribute("q", q == null ? "" : q.trim());
            request.setAttribute("searchDepartments", departmentService.getAllDepartments());

            request.getRequestDispatcher(
                "/WEB-INF/admin/students/list.jsp"
            ).forward(request, response);

        } else if (action.equals("add")) {

            // One place: student details + department + courses.
            loadAddData(request);

            request.getRequestDispatcher(
                "/WEB-INF/admin/students/add.jsp"
            ).forward(request, response);

        } else if (action.equals("details")) {

            int id = Integer.parseInt(request.getParameter("id"));

            Student student = studentService.getStudentById(id);

            if (student == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            request.setAttribute("student", student);

            // Department is on the student; also load every course
            // he is enrolled in, with its grade when recorded.
            request.setAttribute(
                "enrollments",
                enrollmentService.getEnrollmentsByStudentId(id)
            );

            request.setAttribute(
                "grades",
                gradeService.getGradesByStudentId(id)
            );

            request.getRequestDispatcher(
                "/WEB-INF/admin/students/details.jsp"
            ).forward(request, response);

        } else if (action.equals("edit")) {

            int id = Integer.parseInt(request.getParameter("id"));

            Student student = studentService.getStudentById(id);

            if (student == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            request.setAttribute("student", student);

            request.setAttribute(
                "departments",
                departmentService.getAllDepartments()
            );

            request.getRequestDispatcher(
                "/WEB-INF/admin/students/edit.jsp"
            ).forward(request, response);

        } else {

            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null ||
            !"Admin".equalsIgnoreCase(
                String.valueOf(session.getAttribute("role")))) {

            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        String listUrl = request.getContextPath() + "/admin/students";

        try {
            if ("add".equals(action)) {

                Student student = new Student();

                student.setFullName(request.getParameter("fullName"));
                student.setEmail(request.getParameter("email"));
                student.setPhone(request.getParameter("phone"));
                student.setAddress(request.getParameter("address"));
                student.setAcademicLevel(request.getParameter("academicLevel"));

                if (!ValidationUtil.isValidEmail(student.getEmail())) {
                    request.setAttribute("error",
                            ValidationUtil.EMAIL_ERROR);
                    loadAddData(request);
                    request.getRequestDispatcher(
                        "/WEB-INF/admin/students/add.jsp"
                    ).forward(request, response);
                    return;
                }

                if (!ValidationUtil.isValidStudentPhone(student.getPhone())) {
                    request.setAttribute("error",
                            ValidationUtil.STUDENT_PHONE_ERROR);
                    loadAddData(request);
                    request.getRequestDispatcher(
                        "/WEB-INF/admin/students/add.jsp"
                    ).forward(request, response);
                    return;
                }

                String departmentIdValue =
                    request.getParameter("departmentId");

                if (departmentIdValue == null
                        || departmentIdValue.trim().isEmpty()) {

                    request.setAttribute("error",
                        "Please select a department first. "
                        + "If the list is empty, add a department "
                        + "from the Departments page. "
                        + "— اختر القسم أولاً، وإذا كانت القائمة "
                        + "فارغة أضف قسمًا جديدًا من صفحة الأقسام.");
                    loadAddData(request);
                    request.getRequestDispatcher(
                        "/WEB-INF/admin/students/add.jsp"
                    ).forward(request, response);
                    return;
                }

                int departmentId = Integer.parseInt(
                    departmentIdValue
                );

                Department department = new Department();
                department.setDepartmentId(departmentId);

                student.setDepartment(department);

                // Courses picked on the same page (checkboxes).
                String[] courseIdValues =
                    request.getParameterValues("courseId");

                List<Integer> courseIds = new ArrayList<>();

                if (courseIdValues != null) {
                    for (String value : courseIdValues) {
                        courseIds.add(Integer.parseInt(value));
                    }
                }

                String academicYear =
                    request.getParameter("academicYear");
                // Semester hidden from UI; fixed internal value.
                String semester = "First";

                if (!courseIds.isEmpty() &&
                    (academicYear == null || academicYear.trim().isEmpty())) {

                    request.setAttribute("error",
                        "Academic Year is required "
                        + "when courses are selected.");
                    loadAddData(request);
                    request.getRequestDispatcher(
                        "/WEB-INF/admin/students/add.jsp"
                    ).forward(request, response);
                    return;
                }

                // Only courses of the chosen department may be
                // picked (مواد قسمه فقط): the page filters the
                // checkboxes, and the server checks again so a
                // course from another department can never slip
                // in. Duplicates are dropped.
                List<Integer> checkedCourseIds = new ArrayList<>();

                for (Integer courseId : courseIds) {

                    if (checkedCourseIds.contains(courseId)) {
                        continue;
                    }

                    com.studentmanagement.entities.Course picked =
                        courseService.getCourseById(courseId);

                    if (picked == null
                            || picked.getDepartment() == null
                            || picked.getDepartment()
                                   .getDepartmentId()
                               != departmentId) {

                        request.setAttribute("error",
                            "A selected course does not belong "
                            + "to the chosen department. Choose "
                            + "only courses of the student's "
                            + "department. "
                            + "\u2014 \u0625\u062d\u062f\u0649 \u0627\u0644\u0645\u0648\u0627\u062f \u0627\u0644\u0645\u062d\u062f\u062f\u0629 "
                            + "\u0644\u0627 \u062a\u0646\u062a\u0645\u064a \u0625\u0644\u0649 \u0627\u0644\u0642\u0633\u0645 "
                            + "\u0627\u0644\u0645\u062e\u062a\u0627\u0631 \u2014 \u0627\u062e\u062a\u0631 \u0641\u0642\u0637 "
                            + "\u0645\u0648\u0627\u062f \u0642\u0633\u0645 \u0627\u0644\u0637\u0627\u0644\u0628.");
                        loadAddData(request);
                        request.getRequestDispatcher(
                            "/WEB-INF/admin/students/add.jsp"
                        ).forward(request, response);
                        return;
                    }

                    checkedCourseIds.add(courseId);
                }

                courseIds = checkedCourseIds;

                // One transaction: the student AND his enrollments
                // (date = today, status = "Registered").
                studentService.addStudentWithCourses(
                    student, courseIds, academicYear, semester);

                FlashHelper.setMessage(request,
                        courseIds.isEmpty()
                            ? "Student added successfully."
                            : "Student added successfully with "
                              + courseIds.size()
                              + " course(s).");

            } else if ("update".equals(action)) {

                int id = Integer.parseInt(
                    request.getParameter("studentId")
                );

                Student student = studentService.getStudentById(id);

                if (student == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                student.setFullName(request.getParameter("fullName"));
                student.setEmail(request.getParameter("email"));
                student.setPhone(request.getParameter("phone"));
                student.setAddress(request.getParameter("address"));
                student.setAcademicLevel(request.getParameter("academicLevel"));

                if (!ValidationUtil.isValidEmail(student.getEmail())) {
                    request.setAttribute("error",
                            ValidationUtil.EMAIL_ERROR);
                    request.setAttribute("student", student);
                    request.setAttribute(
                        "departments",
                        departmentService.getAllDepartments()
                    );
                    request.getRequestDispatcher(
                        "/WEB-INF/admin/students/edit.jsp"
                    ).forward(request, response);
                    return;
                }

                if (!ValidationUtil.isValidStudentPhone(student.getPhone())) {
                    request.setAttribute("error",
                            ValidationUtil.STUDENT_PHONE_ERROR);
                    request.setAttribute("student", student);
                    request.setAttribute(
                        "departments",
                        departmentService.getAllDepartments()
                    );
                    request.getRequestDispatcher(
                        "/WEB-INF/admin/students/edit.jsp"
                    ).forward(request, response);
                    return;
                }

                int departmentId = Integer.parseInt(
                    request.getParameter("departmentId")
                );

                Department department = new Department();
                department.setDepartmentId(departmentId);

                // Changing the department here IS the transfer:
                // the student moves to the new department, his
                // existing enrollments stay as they are.
                student.setDepartment(department);

                studentService.updateStudent(student);

                FlashHelper.setMessage(request,
                        "Student updated successfully.");

            } else if ("delete".equals(action)) {

                int id = Integer.parseInt(
                    request.getParameter("studentId")
                );

                studentService.deleteStudent(id);

                FlashHelper.setMessage(request,
                        "Student deleted successfully. "
                        + "\u2014 \u062a\u0645 \u062d\u0630\u0641 \u0627\u0644\u0637\u0627\u0644\u0628 \u0628\u0646\u062c\u0627\u062d.");

            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        } catch (NumberFormatException e) {
            FlashHelper.setError(request,
                    "Invalid number entered. "
                    + "Please check the form values.");
        } catch (IllegalArgumentException e) {
            FlashHelper.setError(request, e.getMessage());
        } catch (RuntimeException e) {
            FlashHelper.setError(request,
                    FlashHelper.validationOrFriendlyErrorMessage(e));
        }

        response.sendRedirect(listUrl);
    }
}
