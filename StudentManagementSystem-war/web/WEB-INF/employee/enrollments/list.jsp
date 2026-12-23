<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="com.studentmanagement.entities.Enrollment"%>

<%
    if (session.getAttribute("role") == null ||
        !"Employee".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Enrollments Management</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css?v=20261223c">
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

<h1>Enrollments Management</h1>

<%
    com.studentmanagement.entities.Course byCourse =
        (com.studentmanagement.entities.Course) request.getAttribute("course");
    if (byCourse != null) {
%>
    <h3>Students of course: <%= HtmlUtil.esc(byCourse.getCourseName()) %> (<%= HtmlUtil.esc(byCourse.getCourseCode()) %>)</h3>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/enrollments">Show All Enrollments</a>
    <br><br>
<% } %>

    <a class="btn" href="${pageContext.request.contextPath}/employee/enrollments?action=register">
        Register Student
    </a>

    <br><br>

<%
    String q = (String) request.getAttribute("q");
    if (q == null) q = "";
%>

<form method="get"
      action="${pageContext.request.contextPath}/employee/enrollments"
      class="search-bar">
        <% if (byCourse != null) { %>
            <input type="hidden" name="action" value="byCourse">
            <input type="hidden" name="courseId"
                   value="<%= byCourse.getCourseId() %>">
        <% } %>

    <input type="text"
           name="q"
           placeholder="Search by anything: name, ID, email, department, course, teacher, date, score..."
           value="<%= HtmlUtil.esc(q) %>">

    <button type="submit" class="btn">Search</button>

    <% if (!q.isEmpty()) { %>
        <a href="${pageContext.request.contextPath}/employee/enrollments<%= byCourse == null ? "" : "?action=byCourse&courseId=" + byCourse.getCourseId() %>"
           class="btn btn-secondary">Show All</a>
    <% } %>

</form>

<div class="table-card">
    <table border="1" cellpadding="10">

    <tr>
        <th>Enrollment ID</th>
        <th>Student</th>
        <th>Course</th>
        <th>Academic Year</th>
        <th>Semester</th>
        <th>Enrollment Date</th>
        <th>Status</th>
    </tr>

    <%
        List<Enrollment> enrollments =
            (List<Enrollment>) request.getAttribute("enrollments");

        if (enrollments != null && !enrollments.isEmpty()) {
            for (Enrollment enrollment : enrollments) {
    %>

    <tr>
        <td><%= enrollment.getEnrollmentId() %></td>

        <td>
            <%= enrollment.getStudent() != null ? HtmlUtil.esc(enrollment.getStudent().getFullName()) : "" %>
        </td>

        <td>
            <%= enrollment.getCourse() != null ? HtmlUtil.esc(enrollment.getCourse().getCourseName()) : "" %>
        </td>

        <td><%= HtmlUtil.esc(enrollment.getAcademicYear()) %></td>

        <td><%= HtmlUtil.esc(enrollment.getSemester()) %></td>

        <td><%= enrollment.getEnrollmentDate() %></td>

        <td><%= HtmlUtil.esc(enrollment.getEnrollmentStatus()) %></td>
    </tr>

    <%
            }
        } else {
    %>

    <tr>
        <td colspan="7">No Enrollments Found</td>
    </tr>

    <% } %>

</table>
<%@ include file="/WEB-INF/jsp/pager.jspf" %>
    </div>

<br>

<a class="btn btn-secondary" href="<%= request.getContextPath() %>/employee/dashboard">
    Back to Dashboard
</a>

    </div>

</body>
</html>
