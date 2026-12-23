<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="com.studentmanagement.entities.Student"%>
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

    String q = (String) request.getAttribute("q");
    if (q == null) q = "";
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Students Management</title>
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

    <h2>Students Management</h2>
    <p><a class="btn" href="${pageContext.request.contextPath}/employee/students?action=add">Add Student</a></p>

    <form method="get"
          action="${pageContext.request.contextPath}/employee/students"
          class="search-bar">

        <input type="text"
               name="q"
               placeholder="Search by anything: name, ID, email, department, course, teacher, date, score..."
               value="<%= HtmlUtil.esc(q) %>">

        <button type="submit" class="btn">Search</button>

        <% if (!q.isEmpty()) { %>
            <a href="${pageContext.request.contextPath}/employee/students"
               class="btn btn-secondary">Show All</a>
        <% } %>

    </form>

    <br>

    <div class="table-card">
    <table border="1" cellpadding="8">

        <tr>
            <th>Student ID</th>
            <th>Full Name</th>
            <th>Email</th>
            <th>Phone</th>
            <th>Academic Level</th>
            <th>Action</th>
        </tr>

        <% if (students != null && !students.isEmpty()) {
            for (Student student : students) { %>

            <tr>
                <td><%= student.getStudentId() %></td>
                <td><%= HtmlUtil.esc(student.getFullName()) %></td>
                <td><%= HtmlUtil.esc(student.getEmail()) %></td>
                <td><%= HtmlUtil.esc(student.getPhone()) %></td>
                <td><%= HtmlUtil.esc(student.getAcademicLevel()) %></td>

                <td>
                    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/students?action=details&id=<%= student.getStudentId() %>">
                        Details
                    </a>
                    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/students?action=edit&id=<%= student.getStudentId() %>">
                        Edit
                    </a>
                </td>
            </tr>

        <% }
        } else { %>

            <tr>
                <td colspan="6">No Students Found</td>
            </tr>

        <% } %>

    </table>
    <%@ include file="/WEB-INF/jsp/pager.jspf" %>
    </div>

    <br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/dashboard">
        Back to Dashboard
    </a>

    </div>

</body>
</html>
