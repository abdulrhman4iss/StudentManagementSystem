<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%-- شرح الصفحة | Page explanation: admin/dashboard - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }

    int studentCount = request.getAttribute("studentCount") == null ? 0
        : ((Number) request.getAttribute("studentCount")).intValue();
    int departmentCount = request.getAttribute("departmentCount") == null ? 0
        : ((Number) request.getAttribute("departmentCount")).intValue();
    int teacherCount = request.getAttribute("teacherCount") == null ? 0
        : ((Number) request.getAttribute("teacherCount")).intValue();
    int courseCount = request.getAttribute("courseCount") == null ? 0
        : ((Number) request.getAttribute("courseCount")).intValue();
    int enrollmentCount = request.getAttribute("enrollmentCount") == null ? 0
        : ((Number) request.getAttribute("enrollmentCount")).intValue();
    int gradeCount = request.getAttribute("gradeCount") == null ? 0
        : ((Number) request.getAttribute("gradeCount")).intValue();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Admin Dashboard - Student Management System</title>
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


<% String flashMessage = com.studentmanagement.controllers.FlashHelper.takeMessage(request); if (flashMessage != null) { %>
    <p class="alert alert-success"><%= HtmlUtil.esc(flashMessage) %></p>
<% } String flashError = com.studentmanagement.controllers.FlashHelper.takeError(request); if (flashError != null) { %>
    <p class="alert alert-danger"><%= HtmlUtil.esc(flashError) %></p>
<% } %>
    <div class="welcome-hero">
        <div class="brand-mark brand-mark-lg">&gt;_ issa</div>
        <p class="welcome-eyebrow">Student Management System</p>
        <h1>Welcome back, <%= HtmlUtil.esc(String.valueOf(session.getAttribute("username"))) %></h1>
        <p class="welcome-sub">
            Admin Dashboard &mdash; manage students, departments,
            teachers, courses, enrollments and grades from one place.
        </p>
    </div>

    <div class="stats">
        <a class="stat-card" href="${pageContext.request.contextPath}/admin/students">
            <span class="stat-icon">&#127891;</span>
            <strong>Students</strong>
            <h2><%= studentCount %></h2>
            <small>Registered students</small>
        </a>

        <a class="stat-card" href="${pageContext.request.contextPath}/admin/departments">
            <span class="stat-icon">&#127970;</span>
            <strong>Departments</strong>
            <h2><%= departmentCount %></h2>
            <small>Academic departments</small>
        </a>

        <a class="stat-card" href="${pageContext.request.contextPath}/admin/teachers">
            <span class="stat-icon">&#128100;</span>
            <strong>Teachers</strong>
            <h2><%= teacherCount %></h2>
            <small>Teaching staff</small>
        </a>

        <a class="stat-card" href="${pageContext.request.contextPath}/admin/courses">
            <span class="stat-icon">&#128218;</span>
            <strong>Courses</strong>
            <h2><%= courseCount %></h2>
            <small>Available courses</small>
        </a>

        <a class="stat-card" href="${pageContext.request.contextPath}/admin/enrollments">
            <span class="stat-icon">&#128221;</span>
            <strong>Enrollments</strong>
            <h2><%= enrollmentCount %></h2>
            <small>Course registrations</small>
        </a>

        <a class="stat-card" href="${pageContext.request.contextPath}/admin/grades">
            <span class="stat-icon">&#11088;</span>
            <strong>Grades</strong>
            <h2><%= gradeCount %></h2>
            <small>Recorded grades</small>
        </a>
    </div>

    <h3>Management Sections</h3>

    <ul class="nav-links">
        <li>
            <a href="${pageContext.request.contextPath}/admin/students">
                Students Management
            </a>
        </li>

        <li>
            <a href="${pageContext.request.contextPath}/admin/departments">
                Departments Management
            </a>
        </li>

        <li>
            <a href="${pageContext.request.contextPath}/admin/teachers">
                Teachers Management
            </a>
        </li>

        <li>
            <a href="${pageContext.request.contextPath}/admin/courses">
                Courses Management
            </a>
        </li>

        <li>
            <a href="${pageContext.request.contextPath}/admin/enrollments">
                Enrollments Management
            </a>
        </li>

        <li>
            <a href="${pageContext.request.contextPath}/admin/grades">
                Grades Management
            </a>
        </li>

        <li>
            <a href="${pageContext.request.contextPath}/admin/reports">
                Reports
            </a>
        </li>

        <li>
            <a href="${pageContext.request.contextPath}/admin/users">
                Users Management
            </a>
        </li>
    </ul>

    <hr>

    <a class="btn btn-danger" href="${pageContext.request.contextPath}/logout">
        Logout
    </a>

    </div>

</body>
</html>
