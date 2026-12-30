<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="com.studentmanagement.entities.Student"%>
<%-- شرح الصفحة | Page explanation: reports/gpa - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    List<Student> students =
        (List<Student>) request.getAttribute("students");

    // summaries: studentId -> { GPA, average, graded, highest, lowest }
    Map<Integer, double[]> summaries =
        (Map<Integer, double[]>) request.getAttribute("summaries");

    String q = (String) request.getAttribute("q");
    if (q == null) q = "";
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>GPA Reports</title>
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

    <h2>GPA Reports</h2>

    <div class="no-print">
        <button class="btn" onclick="window.print()">&#128424; Print Report / طباعة التقرير</button>
    </div>

    <div class="card">

        <h3>Search Student</h3>

        <form method="get"
              action="${pageContext.request.contextPath}/admin/reports"
              class="search-bar">

            <input type="hidden" name="action" value="gpa">

            <input type="text"
                   name="q"
                   placeholder="Search by anything: name, ID, email, department, course, teacher, date, score..."
                   value="<%= HtmlUtil.esc(q) %>">

            <button type="submit" class="btn">Search</button>

            <% if (!q.isEmpty()) { %>
                <a href="${pageContext.request.contextPath}/admin/reports?action=gpa"
                   class="btn btn-secondary">Show All</a>
            <% } %>

        </form>

    </div>

    <div class="table-card">
    <table border="1" cellpadding="10">

        <tr>
            <th>Student ID</th>
            <th>Student Name</th>
            <th>Email</th>
            <th>Academic Level</th>
            <th>Department</th>
            <th>GPA</th>
            <th>Average</th>
            <th>Graded Courses</th>
            <th>Highest Score</th>
            <th>Lowest Score</th>
            <th>Result</th>
        </tr>

        <%
            if (students != null && !students.isEmpty()) {
                for (Student student : students) {

                    double[] summary = summaries == null
                        ? null
                        : summaries.get(student.getStudentId());

                    double gpa = summary == null ? 0 : summary[0];
                    double average =
                        summary == null ? 0 : summary[1];
                    int graded =
                        summary == null ? 0 : (int) summary[2];
                    double highest =
                        summary == null || summary.length < 4
                            ? 0 : summary[3];
                    double lowest =
                        summary == null || summary.length < 5
                            ? 0 : summary[4];
        %>

        <tr>
            <td><%= student.getStudentId() %></td>

            <td><%= HtmlUtil.esc(student.getFullName()) %></td>

            <td><%= HtmlUtil.esc(student.getEmail()) %></td>

            <td><%= HtmlUtil.esc(student.getAcademicLevel()) %></td>

            <td>
                <%= student.getDepartment() == null ? "—" : HtmlUtil.esc(student.getDepartment().getDepartmentName()) %>
            </td>

            <td><%= String.format(java.util.Locale.US, "%.2f", gpa) %> / 4.00</td>

            <td><%= String.format(java.util.Locale.US, "%.2f", average) %> %</td>

            <td><%= graded %></td>
            <td><%= graded == 0 ? "—" : String.format(java.util.Locale.US, "%.2f", highest) + " %" %></td>
            <td><%= graded == 0 ? "—" : String.format(java.util.Locale.US, "%.2f", lowest) + " %" %></td>

            <td>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/reports?action=result&studentId=<%= student.getStudentId() %>">
                    View Result
                </a>
            </td>
        </tr>

        <%
                }
            } else {
        %>

        <tr>
            <td colspan="11" class="empty-state">No Students Found</td>
        </tr>

        <%
            }
        %>

    </table>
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
    </div>

    <br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/reports">
        Back to Reports
    </a>

    </div>

</body>
</html>
