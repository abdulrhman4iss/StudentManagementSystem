<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%-- شرح الصفحة | Page explanation: reports/index - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>

<% String q = request.getAttribute("q") == null ? "" : request.getAttribute("q").toString(); %>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Reports Management</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css?v=20261230a">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/notifications-print.css?v=20261230c">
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


    <h2>Reports Management</h2>
    <div class="card">
        <h3>Search / بحث</h3>
        <form method="get"
              action="${pageContext.request.contextPath}/admin/reports"
              class="search-bar">
            <input type="hidden" name="action" value="all">
            <input type="text" name="q"
                   placeholder="Search by anything: name, ID, email, department, course, teacher, date, score..."
                   value="<%= HtmlUtil.esc(q) %>">
            <button type="submit" class="btn">Search</button>
            <% if (!q.isEmpty()) { %>
                <a href="${pageContext.request.contextPath}/admin/reports?action=all"
                   class="btn btn-secondary">Show All</a>
            <% } %>
        </form>
    </div>


    <div class="card">
        <h3>Generate Comprehensive Report in Background / توليد التقرير الشامل في الخلفية</h3>
        <p>Starts an <code>@Asynchronous</code> EJB method that generates the comprehensive report (every student GPA, top students and system totals) in the background and returns a <code>Future</code> immediately, so you keep using the system while it works.</p>
        <% String asyncState = String.valueOf(request.getAttribute("asyncState")); %>
        <% if ("running".equals(asyncState)) { %>
            <p class="alert alert-success">Running in background... / تعمل في الخلفية الآن</p>
        <% } else if ("done".equals(asyncState)) { %>
            <p class="alert alert-success"><%= HtmlUtil.esc(String.valueOf(request.getAttribute("asyncResult"))) %></p>
        <% } %>
        <% if (request.getAttribute("asyncWaitedMs") != null) { %>
            <p>Page responded after <%= request.getAttribute("asyncWaitedMs") %> ms,
               while the task needs about 5 seconds in the background.</p>
        <% } %>
        <a class="btn" href="${pageContext.request.contextPath}/admin/reports?action=asyncStart">Start Comprehensive Report</a>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/reports?action=asyncStatus">Check Report Status</a>
    </div>

    <h3>Reports Sections</h3>

    <ul class="nav-links">
        <li>
            <a href="${pageContext.request.contextPath}/admin/reports?action=all">
                Comprehensive Report / التقرير الشامل
            </a>
        </li>
        <li>
            <a href="${pageContext.request.contextPath}/admin/reports?action=all#teachers">
                Teacher Report / تقرير الأساتذة
            </a>
        </li>
        <li>
            <a href="${pageContext.request.contextPath}/admin/reports?action=all#enrollments">
                Enrollment Report / تقرير التسجيلات
            </a>
        </li>
        <li>
            <a href="${pageContext.request.contextPath}/admin/reports?action=gpa">
                GPA Reports
            </a>
        </li>

        <li>
            <a href="${pageContext.request.contextPath}/admin/reports?action=gpa">
                Student Academic Reports
            </a>
        </li>

        <li>
            <a href="${pageContext.request.contextPath}/admin/reports?action=top">
                Top Students
            </a>
        </li>

        <li>
            <a href="${pageContext.request.contextPath}/admin/reports?action=courses">
                Course Reports
            </a>
        </li>
    </ul>

    <h2 id="grade-notifications">Grade Notifications (JMS)</h2>
    <%
        java.util.List<String> gradeNotifications =
            (java.util.List<String>) request.getAttribute("gradeNotifications");
        if (gradeNotifications == null || gradeNotifications.isEmpty()) {
    %>
        <p>No grade notifications yet. Add or update a grade, then come back here.</p>
    <% } else { %>
        <ul>
        <% for (String notification : gradeNotifications) { %>
            <li><%= HtmlUtil.esc(notification) %></li>
        <% } %>
        </ul>
    <% } %>

    <br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/dashboard">
        Back to Dashboard
    </a>

    </div>

</body>
</html>
