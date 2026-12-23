<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="com.studentmanagement.entities.Student"%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    Student student = (Student) request.getAttribute("student");

    if (student == null) {
        response.sendError(404);
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Student Details</title>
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


    <h1>Student Details</h1>

    <div class="details-list">

    <p><strong>Student ID:</strong>
        <%= student.getStudentId() %>
    </p>

    <p><strong>Full Name:</strong>
        <%= HtmlUtil.esc(student.getFullName()) %>
    </p>

    <p><strong>Email:</strong>
        <%= HtmlUtil.esc(student.getEmail()) %>
    </p>

    <p><strong>Phone:</strong>
        <%= HtmlUtil.esc(student.getPhone()) %>
    </p>

    <p><strong>Address:</strong>
        <%= HtmlUtil.esc(student.getAddress()) %>
    </p>

    <p><strong>Academic Level:</strong>
        <%= HtmlUtil.esc(student.getAcademicLevel()) %>
    </p>

    <p><strong>Department:</strong>
        <%= student.getDepartment() == null ? "—" : HtmlUtil.esc(student.getDepartment().getDepartmentName()) %>
    </p>

    </div>

    <br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/students">
        Back to Students
    </a>

    </div>

</body>
</html>
