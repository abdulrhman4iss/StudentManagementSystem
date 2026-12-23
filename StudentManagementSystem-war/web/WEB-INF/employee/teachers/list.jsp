<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="com.studentmanagement.entities.Teacher"%>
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
    <title>Teachers</title>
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

    <h1>Teachers Management</h1>
    <p><a class="btn" href="${pageContext.request.contextPath}/employee/teachers?action=add">Add Teacher</a></p>

    <%
        String q = (String) request.getAttribute("q");
        if (q == null) q = "";
    %>

    <form method="get"
          action="${pageContext.request.contextPath}/employee/teachers"
          class="search-bar">

        <input type="text"
               name="q"
               placeholder="Search by anything: name, ID, email, department, course, teacher, date, score..."
               value="<%= HtmlUtil.esc(q) %>">

        <button type="submit" class="btn">Search</button>

        <% if (!q.isEmpty()) { %>
            <a href="${pageContext.request.contextPath}/employee/teachers"
               class="btn btn-secondary">Show All</a>
        <% } %>

    </form>

    <div class="table-card">
    <table border="1" cellpadding="10">
        <tr>
            <th>Teacher ID</th>
            <th>Full Name</th>
            <th>Email</th>
            <th>Phone</th>
            <th>Department</th>
            <th>Actions</th>
        </tr>

        <%
            List<Teacher> teachers =
                (List<Teacher>) request.getAttribute("teachers");

            if (teachers != null && !teachers.isEmpty()) {
                for (Teacher teacher : teachers) {
        %>

        <tr>
            <td><%= teacher.getTeacherId() %></td>
            <td><%= HtmlUtil.esc(teacher.getFullName()) %></td>
            <td><%= HtmlUtil.esc(teacher.getEmail()) %></td>
            <td><%= HtmlUtil.esc(teacher.getPhone()) %></td>
            <td>
                <%= teacher.getDepartment() != null ? HtmlUtil.esc(teacher.getDepartment().getDepartmentName()) : "" %>
            </td>
            <td>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/teachers?action=details&id=<%= teacher.getTeacherId() %>">Details</a>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/teachers?action=edit&id=<%= teacher.getTeacherId() %>">Edit</a>
            </td>
        </tr>

        <%
                }
            } else {
        %>

        <tr>
            <td colspan="6">No Teachers Found</td>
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
