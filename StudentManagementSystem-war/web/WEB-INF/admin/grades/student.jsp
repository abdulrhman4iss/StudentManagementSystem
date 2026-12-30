<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="com.studentmanagement.entities.Student"%>
<%@page import="com.studentmanagement.entities.Enrollment"%>
<%@page import="com.studentmanagement.entities.Grade"%>
<%-- شرح الصفحة | Page explanation: grades/student - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    Student student =
        (Student) request.getAttribute("student");

    List<Enrollment> enrollments =
        (List<Enrollment>) request.getAttribute("enrollments");

    Map<Integer, Grade> gradesByEnrollment =
        (Map<Integer, Grade>) request.getAttribute("gradesByEnrollment");

    double averageScore =
        request.getAttribute("averageScore") == null
        ? 0
        : ((Number) request.getAttribute("averageScore")).doubleValue();

    double gpa =
        request.getAttribute("gpa") == null
        ? 0
        : ((Number) request.getAttribute("gpa")).doubleValue();

    int gradedCount = 0;

    if (enrollments != null && gradesByEnrollment != null) {
        for (Enrollment enrollment : enrollments) {
            if (gradesByEnrollment.containsKey(
                    enrollment.getEnrollmentId())) {
                gradedCount++;
            }
        }
    }

    int totalCourses =
        enrollments == null ? 0 : enrollments.size();
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Student Academic Report</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css?v=20261230a">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/notifications-print.css?v=20261230g">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
    <a class="notification-bell" href="${pageContext.request.contextPath}/admin/notifications" title="Grade notifications">&#128276;<% int gradeNotificationCount = com.studentmanagement.services.GradeNotificationMDB.getNotifications().size(); if (gradeNotificationCount > 0) { %><span class="notification-badge"><%= gradeNotificationCount %></span><% } %></a>

    <label class="theme-switch" title="تبديل الوضع الداكن / الفاتح"><input type="checkbox" class="theme-toggle"><span class="theme-knob"></span><span class="theme-label">☀️</span></label>
    <script>(function(){try{var s=localStorage.getItem('sms-theme');var c=document.querySelector('.theme-toggle');if(!c)return;if(s==='light'){c.checked=true;}c.addEventListener('change',function(){try{localStorage.setItem('sms-theme',c.checked?'light':'dark');}catch(e){}});}catch(e){}})();</script>
    <div class="brand"><span class="brand-mark">&gt;_ issa</span></div>
    <div class="container">

<% String flashMessage = com.studentmanagement.controllers.FlashHelper.takeMessage(request); if (flashMessage != null) { %>
    <p class="alert alert-success"><%= HtmlUtil.esc(flashMessage) %></p>
<% } String flashError = com.studentmanagement.controllers.FlashHelper.takeError(request); if (flashError != null) { %>
    <p class="alert alert-danger"><%= HtmlUtil.esc(flashError) %></p>
<% } %>

    <h2>Student Academic Report</h2>

    <h3>Student Information</h3>

    <div class="table-card">
    <table border="1" cellpadding="8">

        <tr>
            <th>Student ID</th>
            <td><%= student.getStudentId() %></td>
        </tr>

        <tr>
            <th>Full Name</th>
            <td><%= HtmlUtil.esc(student.getFullName()) %></td>
        </tr>

        <tr>
            <th>Email</th>
            <td><%= HtmlUtil.esc(student.getEmail()) %></td>
        </tr>

        <tr>
            <th>Academic Level</th>
            <td><%= HtmlUtil.esc(student.getAcademicLevel()) %></td>
        </tr>

        <tr>
            <th>Department</th>
            <td>
                <%= student.getDepartment() == null ? "Not Assigned" : HtmlUtil.esc(student.getDepartment().getDepartmentName()) %>
            </td>
        </tr>

    </table>
    </div>

    <br>

    <h3>Courses and Results</h3>

    <div class="table-card">
    <table border="1" cellpadding="8">

        <tr>
            <th>No.</th>
            <th>Course Name</th>
            <th>Course Code</th>
            <th>Teacher</th>
            <th>Credit Hours</th>
            <th>Score</th>
            <th>Letter Grade</th>
            <th>Grade Points</th>
            <th>Action</th>
        </tr>

        <%
            if (enrollments != null && !enrollments.isEmpty()) {

                int number = 1;

                for (Enrollment enrollment : enrollments) {

                    int enrollmentId =
                        enrollment.getEnrollmentId();

                    Grade grade =
                        gradesByEnrollment == null
                        ? null
                        : gradesByEnrollment.get(enrollmentId);
        %>

        <tr>

            <td><%= number++ %></td>

            <td>
                <%= enrollment.getCourse() == null ? "—" : HtmlUtil.esc(enrollment.getCourse().getCourseName()) %>
            </td>

            <td>
                <%= enrollment.getCourse() == null ? "—" : HtmlUtil.esc(enrollment.getCourse().getCourseCode()) %>
            </td>

            <td>
                <%= enrollment.getCourse() == null || enrollment.getCourse().getTeacher() == null ? "—" : HtmlUtil.esc(enrollment.getCourse().getTeacher().getFullName()) %>
            </td>

            <td>
                <%= enrollment.getCourse().getCreditHours() %>
            </td>

            <td>
                <%= grade == null || grade.getScore() == null
                    ? "Not Graded"
                    : grade.getScore() %>
            </td>

            <td>
                <%= grade == null || grade.getLetterGrade() == null ? "-" : HtmlUtil.esc(grade.getLetterGrade()) %>
            </td>

            <td>
                <%= grade == null || grade.getGradePoints() == null
                    ? "-"
                    : grade.getGradePoints() %>
            </td>

            <td>
                <%
                    if (grade != null) {
                %>
                    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/grades?action=edit&id=<%= grade.getGradeId() %>">
                        Edit Grade
                    </a>
                <%
                    } else {
                %>
                    Not Entered
                <%
                    }
                %>
            </td>

        </tr>

        <%
                }

            } else {
        %>

        <tr>
            <td colspan="9">
                This student has no registered courses.
            </td>
        </tr>

        <%
            }
        %>

    </table>
    </div>

    <br>

    <h3>Academic Summary</h3>

    <div class="table-card">
    <table border="1" cellpadding="8">

        <tr>
            <th>Total Registered Courses</th>
            <td><%= totalCourses %></td>
        </tr>

        <tr>
            <th>Courses with Grades</th>
            <td><%= gradedCount %></td>
        </tr>

        <tr>
            <th>Average Score</th>
            <td><%= String.format(java.util.Locale.US, "%.2f", averageScore) %> / 100</td>
        </tr>

        <tr>
            <th>GPA</th>
            <td><%= String.format(java.util.Locale.US, "%.2f", gpa) %> / 4.00</td>
        </tr>

    </table>
    </div>

    <br>

    <a class="btn" href="${pageContext.request.contextPath}/admin/grades?action=add&studentId=<%= student.getStudentId() %>">
        Add or Update Student Grades
    </a>

    <br><br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/grades">
        Back to Grades List
    </a>

    </div>

</body>
</html>
