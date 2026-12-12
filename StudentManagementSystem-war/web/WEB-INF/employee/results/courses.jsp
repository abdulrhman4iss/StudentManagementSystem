<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="com.studentmanagement.entities.Course"%>
<%
    if (session.getAttribute("role") == null ||
        !"Employee".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    // rows: { course, enrolled, graded, average }
    List<Map<String, Object>> rows =
        (List<Map<String, Object>>) request.getAttribute("rows");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Course Reports</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">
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

    <h2>Course Reports</h2>

    <p class="page-header">
        One row per course: how many students are enrolled, how
        many have grades, and the average score of the course.
    </p>

    <div class="table-card">
    <table border="1" cellpadding="10">

        <tr>
            <th>Course Code</th>
            <th>Course Name</th>
            <th>Teacher</th>
            <th>Department</th>
            <th>Enrolled Students</th>
            <th>Graded Students</th>
            <th>Average Score</th>
            <th>Actions</th>
        </tr>

        <%
            if (rows != null && !rows.isEmpty()) {
                for (Map<String, Object> row : rows) {
                    Course course = (Course) row.get("course");
                    int enrolled = ((Number) row.get("enrolled")).intValue();
                    int graded = ((Number) row.get("graded")).intValue();
                    double average = ((Number) row.get("average")).doubleValue();
        %>

        <tr>
            <td><%= HtmlUtil.esc(course.getCourseCode()) %></td>
            <td><%= HtmlUtil.esc(course.getCourseName()) %></td>
            <td><%= course.getTeacher() == null ? "—" : HtmlUtil.esc(course.getTeacher().getFullName()) %></td>
            <td><%= course.getDepartment() == null ? "—" : HtmlUtil.esc(course.getDepartment().getDepartmentName()) %></td>
            <td><%= enrolled %></td>
            <td><%= graded %></td>
            <td><%= graded == 0 ? "—" : String.format(java.util.Locale.US, "%.2f", average) + " %" %></td>
            <td>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/enrollments?action=byCourse&courseId=<%= course.getCourseId() %>">
                    Students
                </a>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/grades?courseId=<%= course.getCourseId() %>">
                    Grades
                </a>
            </td>
        </tr>

        <%
                }
            } else {
        %>

        <tr>
            <td colspan="8" class="empty-state">No Courses Found</td>
        </tr>

        <%
            }
        %>

    </table>
    </div>

    <br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/dashboard">
        Back to Dashboard
    </a>

    </div>

</body>
</html>
