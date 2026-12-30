<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="com.studentmanagement.entities.User"%>
<%-- شرح الصفحة | Page explanation: users/edit - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    User user = (User) request.getAttribute("user");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Edit User</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css?v=20261230a">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/notifications-print.css?v=20261230b">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
    <a class="notification-bell" href="${pageContext.request.contextPath}/admin/notifications" title="Grade notifications">&#128276;<% int gradeNotificationCount = com.studentmanagement.services.GradeNotificationMDB.getNotifications().size(); if (gradeNotificationCount > 0) { %><span class="notification-badge"><%= gradeNotificationCount %></span><% } %></a>

    <label class="theme-switch" title="تبديل الوضع الداكن / الفاتح"><input type="checkbox" class="theme-toggle"><span class="theme-knob"></span><span class="theme-label">☀️</span></label>
    <script>(function(){try{var s=localStorage.getItem('sms-theme');var c=document.querySelector('.theme-toggle');if(!c)return;if(s==='light'){c.checked=true;}c.addEventListener('change',function(){try{localStorage.setItem('sms-theme',c.checked?'light':'dark');}catch(e){}});}catch(e){}})();</script>
    <div class="brand"><span class="brand-mark">&gt;_ issa</span></div>
    <div class="container">

    <h1>Edit User</h1>

    <form action="${pageContext.request.contextPath}/admin/users"
          method="post">

        <input type="hidden" name="action" value="update">

        <input type="hidden" name="userId"
               value="<%= user.getUserId() %>">

        <label>Username:</label>

        <input type="text"
               name="username"
               value="<%= HtmlUtil.esc(user.getUsername()) %>"
               required>

        <br><br>

        <label>Email:</label>

        <input type="text"
               name="email"
               value="<%= HtmlUtil.esc(user.getEmail()) %>"
               required>

        <br><br>

        <label>Role:</label>

        <select name="role" required>
            <option value="Admin" <%= "Admin".equalsIgnoreCase(user.getRole()) ? "selected" : "" %>>Admin</option>
            <option value="Employee" <%= "Employee".equalsIgnoreCase(user.getRole()) ? "selected" : "" %>>Employee</option>
        </select>

        <br><br>

        <label>New Password (leave blank to keep the current one):</label>

        <input type="password" name="password" minlength="4">

        <br><br>

        <button class="btn btn-update" type="submit">Update User</button>

    </form>

    <br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/users">
        Back to Users
    </a>

    </div>

</body>
</html>
