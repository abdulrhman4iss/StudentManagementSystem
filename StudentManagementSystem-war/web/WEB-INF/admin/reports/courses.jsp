<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%-- شرح الصفحة | Page explanation: reports/courses - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>

<% String q = request.getAttribute("q") == null ? "" : request.getAttribute("q").toString(); %>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="com.studentmanagement.entities.Course"%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    // rows: { course, enrolled, graded, average, highest, lowest }
    List<Map<String, Object>> rows =
        (List<Map<String, Object>>) request.getAttribute("rows");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Course Reports</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css?v=20261230a">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/notifications-print.css?v=20261230g">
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

    <h2>Course Reports</h2>

    <div class="no-print">
        <button class="btn" onclick="window.print()">&#128424; Print Report / طباعة التقرير</button>
    </div>

    <p class="page-header">
        One row per course: how many students are enrolled, how
        many have grades, and the average / highest / lowest score.
    </p>

    <div class="card">
        <h3>Search / بحث</h3>
        <form method="get"
              action="${pageContext.request.contextPath}/admin/reports"
              class="search-bar">
            <input type="hidden" name="action" value="courses">
            <input type="text" name="q"
                   placeholder="Search by anything: name, ID, email, department, course, teacher, date, score..."
                   value="<%= HtmlUtil.esc(q) %>">
            <button type="submit" class="btn">Search</button>
            <% if (!q.isEmpty()) { %>
                <a href="${pageContext.request.contextPath}/admin/reports?action=courses"
                   class="btn btn-secondary">Show All</a>
            <% } %>
        </form>
    </div>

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
            <th>Highest Score</th>
            <th>Lowest Score</th>
            <th>Actions</th>
        </tr>

        <%
            if (rows != null && !rows.isEmpty()) {
                for (Map<String, Object> row : rows) {
                    Course course = (Course) row.get("course");
                    int enrolled = ((Number) row.get("enrolled")).intValue();
                    int graded = ((Number) row.get("graded")).intValue();
                    double average = ((Number) row.get("average")).doubleValue();
                    double highest = row.get("highest") == null ? 0
                        : ((Number) row.get("highest")).doubleValue();
                    double lowest = row.get("lowest") == null ? 0
                        : ((Number) row.get("lowest")).doubleValue();
        %>

        <tr>
            <td><%= HtmlUtil.esc(course.getCourseCode()) %></td>
            <td><%= HtmlUtil.esc(course.getCourseName()) %></td>
            <td><%= course.getTeacher() == null ? "—" : HtmlUtil.esc(course.getTeacher().getFullName()) %></td>
            <td><%= course.getDepartment() == null ? "—" : HtmlUtil.esc(course.getDepartment().getDepartmentName()) %></td>
            <td><%= enrolled %></td>
            <td><%= graded %></td>
            <td><%= graded == 0 ? "—" : String.format(java.util.Locale.US, "%.2f", average) + " %" %></td>
            <td><%= graded == 0 ? "—" : String.format(java.util.Locale.US, "%.2f", highest) + " %" %></td>
            <td><%= graded == 0 ? "—" : String.format(java.util.Locale.US, "%.2f", lowest) + " %" %></td>
            <td>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/enrollments?action=byCourse&courseId=<%= course.getCourseId() %>">
                    Students
                </a>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/grades?courseId=<%= course.getCourseId() %>">
                    Grades
                </a>
            </td>
        </tr>

        <%
                }
            } else {
        %>

        <tr>
            <td colspan="10" class="empty-state">No Courses Found</td>
        </tr>

        <%
            }
        %>

    </table>
    </div>
<%--
    Pagination controls (prev / page numbers / next).
    Shown after the table in this list page. The servlet sets
    request attributes page, totalPages and pagerBase (list URL
    with the search query preserved); nothing renders when there
    is a single page or the attributes are missing.
--%>
<% Integer _page = (Integer) request.getAttribute("page");
   Integer _totalPages = (Integer) request.getAttribute("totalPages");
   String _pagerBase = (String) request.getAttribute("pagerBase");
   if (_page != null && _totalPages != null && _pagerBase != null && _totalPages > 1) {
       String _sep = _pagerBase.contains("?") ? "&" : "?"; %>
<div class="pagination no-print">
    <% if (_page > 1) { %><a href="<%= _pagerBase + _sep + "page=" + (_page - 1) %>">&#8249; Previous / السابق</a><% } %>
    <% for (int _p = 1; _p <= _totalPages; _p++) { if (_p == _page) { %><span class="active"><%= _p %></span><% } else { %><a href="<%= _pagerBase + _sep + "page=" + _p %>"><%= _p %></a><% } } %>
    <% if (_page < _totalPages) { %><a href="<%= _pagerBase + _sep + "page=" + (_page + 1) %>">Next / التالي &#8250;</a><% } %>
</div>
<% } %>

    <br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/reports">
        Back to Reports
    </a>

    </div>

</body>
</html>
