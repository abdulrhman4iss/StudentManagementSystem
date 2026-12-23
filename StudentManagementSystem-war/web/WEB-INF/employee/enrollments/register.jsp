<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="com.studentmanagement.entities.Student"%>
<%@page import="com.studentmanagement.entities.Course"%>
<%
    if (session.getAttribute("role") == null ||
        !"Employee".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    List<Student> students =
        (List<Student>) request.getAttribute("students");

    List<Course> courses =
        (List<Course>) request.getAttribute("courses");

    Integer selectedStudentId =
        (Integer) request.getAttribute("selectedStudentId");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Register Student</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css?v=20261223d">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
    <label class="theme-switch" title="تبديل الوضع الداكن / الفاتح"><input type="checkbox" class="theme-toggle"><span class="theme-knob"></span><span class="theme-label">☀️</span></label>
    <script>(function(){try{var s=localStorage.getItem('sms-theme');var c=document.querySelector('.theme-toggle');if(!c)return;if(s==='light'){c.checked=true;}c.addEventListener('change',function(){try{localStorage.setItem('sms-theme',c.checked?'light':'dark');}catch(e){}});}catch(e){}})();</script>
    <div class="brand"><span class="brand-mark">&gt;_ issa</span></div>
    <div class="container">
<% String flashMessage = com.studentmanagement.controllers.FlashHelper.takeMessage(request); if (flashMessage != null) { %>
    <p class="alert alert-success"><%= HtmlUtil.esc(flashMessage) %></p>
<% } String flashError = com.studentmanagement.controllers.FlashHelper.takeError(request); if (flashError != null) { %>
    <p class="alert alert-danger"><%= HtmlUtil.esc(flashError) %></p>
<% } %>


    <h2>Register Student in Course</h2>

    <p class="page-header">
        Add one more course for an existing student.
        Only the courses he has NEVER taken are shown here —
        a student can never take the same course twice.
        New students get their courses on the Add Student page.
    </p>

    <% if (request.getAttribute("error") != null) { %>
        <p class="alert alert-danger"><%= HtmlUtil.esc((String) request.getAttribute("error")) %></p>
    <% } %>

    <form action="${pageContext.request.contextPath}/employee/enrollments"
          method="get">

        <input type="hidden" name="action" value="register">

        <label>Student:</label>

        <select name="studentId"
                onchange="this.form.submit()"
                required>

            <option value="">-- Select Student --</option>

            <%
                if (students != null) {
                    for (Student student : students) {
            %>

                <option value="<%= student.getStudentId() %>"
                    <%= selectedStudentId != null &&
                         selectedStudentId == student.getStudentId()
                         ? "selected" : "" %>>
                    <%= HtmlUtil.esc(student.getFullName()) %>
                    (ID: <%= student.getStudentId() %>)
                </option>

            <%
                    }
                }
            %>

        </select>

    </form>

    <br>

    <% if (selectedStudentId != null) { %>

    <form action="${pageContext.request.contextPath}/employee/enrollments"
          method="post">

        <input type="hidden" name="action" value="register">

        <input type="hidden" name="studentId"
               value="<%= selectedStudentId %>">

        <label>Course:</label>

        <select name="courseId" required>

            <option value="">-- Select Course --</option>

            <%
                if (courses != null) {
                    for (Course course : courses) {
            %>

                <option value="<%= course.getCourseId() %>">
                    <%= HtmlUtil.esc(course.getCourseName()) %>
                    (<%= HtmlUtil.esc(course.getCourseCode()) %>)
                    — <%= course.getTeacher() == null ? "No teacher assigned" : HtmlUtil.esc(course.getTeacher().getFullName()) %>
                </option>

            <%
                    }
                }
            %>

        </select>

        <% if (courses == null || courses.isEmpty()) { %>
            <p class="alert alert-warning">
                This student is already enrolled in every course.
                There is nothing left to register.
            </p>
        <% } %>

        <br><br>

        <label>Academic Year:</label>

        <input type="text"
               name="academicYear"
               placeholder="2026-2027"
               required>

        <br><br>

        <label>Semester:</label>

        <select name="semester" required>

            <option value="">-- Select Semester --</option>

            <option value="First">First Semester</option>

            <option value="Second">Second Semester</option>

            <option value="Summer">Summer Semester</option>

        </select>

        <br><br>

        <label>Enrollment Status:</label>

        <select name="enrollmentStatus" required>

            <option value="Registered" selected>Registered</option>

            <option value="Active">Active</option>

            <option value="Completed">Completed</option>

            <option value="Withdrawn">Withdrawn</option>

        </select>

        <br><br>

        <button class="btn" type="submit">Register Student</button>

        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/enrollments">
            Cancel
        </a>

    </form>

    <% } else { %>

    <p>Pick a student first to see the courses he can still take.</p>

    <% } %>

    </div>

</body>
</html>
