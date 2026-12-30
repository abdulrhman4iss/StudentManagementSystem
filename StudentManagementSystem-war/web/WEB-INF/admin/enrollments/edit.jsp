<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="com.studentmanagement.entities.Enrollment"%>
<%@page import="com.studentmanagement.entities.Course"%>
<%-- شرح الصفحة | Page explanation: enrollments/edit - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    Enrollment enrollment =
        (Enrollment) request.getAttribute("enrollment");

    List<Course> courses =
        (List<Course>) request.getAttribute("courses");

    if (enrollment == null) {
        response.sendRedirect(request.getContextPath() + "/admin/enrollments");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Edit Enrollment</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css?v=20261230a">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/notifications-print.css?v=20261230e">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
    <a class="notification-bell" href="${pageContext.request.contextPath}/admin/notifications" title="Grade notifications">&#128276;<% int gradeNotificationCount = com.studentmanagement.services.GradeNotificationMDB.getNotifications().size(); if (gradeNotificationCount > 0) { %><span class="notification-badge"><%= gradeNotificationCount %></span><% } %></a>

    <label class="theme-switch" title="تبديل الوضع الداكن / الفاتح"><input type="checkbox" class="theme-toggle"><span class="theme-knob"></span><span class="theme-label">☀️</span></label>
    <script>(function(){try{var s=localStorage.getItem('sms-theme');var c=document.querySelector('.theme-toggle');if(!c)return;if(s==='light'){c.checked=true;}c.addEventListener('change',function(){try{localStorage.setItem('sms-theme',c.checked?'light':'dark');}catch(e){}});}catch(e){}})();</script>
    <div class="brand"><span class="brand-mark">&gt;_ issa</span></div>
    <div class="container">

    <h2>Edit Enrollment</h2>

    <p class="page-header">
        Student:
        <strong><%= enrollment.getStudent() == null ? "—" : HtmlUtil.esc(enrollment.getStudent().getFullName()) %></strong>
        (ID: <%= enrollment.getStudent().getStudentId() %>)
    </p>

    <% if (request.getAttribute("error") != null) { %>
        <p class="alert alert-danger"><%= HtmlUtil.esc((String) request.getAttribute("error")) %></p>
    <% } %>

    <form action="${pageContext.request.contextPath}/admin/enrollments"
          method="post">

        <input type="hidden" name="action" value="update">

        <input type="hidden" name="enrollmentId"
               value="<%= enrollment.getEnrollmentId() %>">

        <label>Course:</label>

        <select name="courseId" required>

            <%
                if (courses != null) {
                    for (Course course : courses) {
            %>

                <option value="<%= course.getCourseId() %>"
                    <%= course.getCourseId() == enrollment.getCourse().getCourseId()
                        ? "selected" : "" %>>
                    <%= HtmlUtil.esc(course.getCourseName()) %>
                    (<%= HtmlUtil.esc(course.getCourseCode()) %>)
                    — <%= course.getTeacher() == null ? "No teacher assigned" : HtmlUtil.esc(course.getTeacher().getFullName()) %>
                </option>

            <%
                    }
                }
            %>

        </select>

        <p class="alert alert-warning">
            Only courses this student has never taken are listed
            (plus his current course). A student can never take
            the same course twice.
        </p>

        <br>

        <label>Academic Year:</label>

        <input type="text"
               name="academicYear"
               value="<%= HtmlUtil.esc(enrollment.getAcademicYear()) %>"
               required>

        <br><br>


        <label>Enrollment Status:</label>

        <select name="enrollmentStatus" required>

            <option value="Registered"
                <%= "Registered".equals(enrollment.getEnrollmentStatus())
                    ? "selected" : "" %>>Registered</option>

            <option value="Active"
                <%= "Active".equals(enrollment.getEnrollmentStatus())
                    ? "selected" : "" %>>Active</option>

            <option value="Completed"
                <%= "Completed".equals(enrollment.getEnrollmentStatus())
                    ? "selected" : "" %>>Completed</option>

            <option value="Withdrawn"
                <%= "Withdrawn".equals(enrollment.getEnrollmentStatus())
                    ? "selected" : "" %>>Withdrawn</option>

        </select>

        <br><br>

        <button class="btn btn-update" type="submit">Update Enrollment</button>

        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/enrollments">
            Cancel
        </a>

    </form>

    </div>

</body>
</html>
