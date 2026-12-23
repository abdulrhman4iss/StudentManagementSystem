<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="com.studentmanagement.entities.Department"%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    Department department =
        (Department) request.getAttribute("department");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Edit Department</title>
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


    <h1>Edit Department</h1>

    <% if (request.getAttribute("error") != null) { %>
        <p class="alert alert-danger">
            <%= HtmlUtil.esc((String) request.getAttribute("error")) %>
        </p>
    <% } %>

    <form action="${pageContext.request.contextPath}/admin/departments"
          method="post">

        <input type="hidden" name="action" value="update">

        <input type="hidden" name="departmentId"
               value="<%= department.getDepartmentId() %>">

        <div class="form-card">
            <h3>Department Details</h3>

            <label>Department Name:</label>

            <input type="text"
                   name="departmentName"
                   value="<%= HtmlUtil.esc(department.getDepartmentName()) %>"
                   required>

            <br><br>

            <label>Description:</label>

            <textarea name="description"><%= HtmlUtil.esc(department.getDescription()) %></textarea>
        </div>

        <br>

        <h3>Add New Courses — إضافة مواد جديدة</h3>

        <%@ include file="/WEB-INF/jsp/course-rows.jspf" %>

        <br>

        <button class="btn btn-update" type="submit">Update Department</button>

    </form>

    <br>

    <%
        // Current courses of this department, grouped by level,
        // each with a Delete button (refused when enrollments
        // or grades are linked to the course).
        request.setAttribute("courseDeleteDepartmentId",
            department.getDepartmentId());
    %>
    <%@ include file="/WEB-INF/jsp/department-courses.jspf" %>

    <br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/departments">
        Back to Departments
    </a>

    </div>

</body>
</html>
