<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="com.studentmanagement.entities.Student"%>
<%
    if (session.getAttribute("role") == null ||
        !"Employee".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    Student student =
        (Student) request.getAttribute("student");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Student Details</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css?v=20261223b">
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


    <h2>Student Details</h2>

    <div class="table-card">
    <table border="1" cellpadding="10">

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
            <th>Phone</th>
            <td><%= HtmlUtil.esc(student.getPhone()) %></td>
        </tr>

        <tr>
            <th>Address</th>
            <td><%= HtmlUtil.esc(student.getAddress()) %></td>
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

    <a class="btn" href="${pageContext.request.contextPath}/employee/students?action=edit&id=<%= student.getStudentId() %>">
        Edit Student — تعديل
    </a>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/students">
        Back to Students
    </a>

    <br><br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/dashboard">
        Back to Dashboard
    </a>

    </div>

</body>
</html>
