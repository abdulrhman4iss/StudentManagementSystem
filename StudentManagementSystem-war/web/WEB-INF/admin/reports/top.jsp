<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%-- شرح الصفحة | Page explanation: reports/top - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>

<% String q = request.getAttribute("q") == null ? "" : request.getAttribute("q").toString(); %>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="com.studentmanagement.entities.Student"%>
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
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Top Students</title>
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

    <h2>Top Students</h2>

    <div class="no-print">
        <button class="btn" onclick="window.print()">&#128424; Print Report / طباعة التقرير</button>
    </div>

    <p class="page-header">
        The top 10 students by GPA (only students with at least
        one graded course). GPA is weighted by credit hours on
        the 4.00 scale.
    </p>

    <div class="card">
        <h3>Search / بحث</h3>
        <form method="get"
              action="${pageContext.request.contextPath}/admin/reports"
              class="search-bar">
            <input type="hidden" name="action" value="top">
            <input type="text" name="q"
                   placeholder="Search by anything: name, ID, email, department, course, teacher, date, score..."
                   value="<%= HtmlUtil.esc(q) %>">
            <select name="department"><option value="">All Departments</option><% java.util.List<com.studentmanagement.entities.Department> depts=(java.util.List<com.studentmanagement.entities.Department>)request.getAttribute("departments"); if(depts!=null){for(com.studentmanagement.entities.Department d:depts){%><option value="<%= HtmlUtil.esc(d.getDepartmentName()) %>"><%= HtmlUtil.esc(d.getDepartmentName()) %></option><%}}%></select>
            <select name="limit"><option value="1">Top 1</option><option value="3">Top 3</option><option value="5">Top 5</option><option value="10" selected>Top 10</option></select>
            <button type="submit" class="btn">Search</button>
            <% if (!q.isEmpty()) { %>
                <a href="${pageContext.request.contextPath}/admin/reports?action=top"
                   class="btn btn-secondary">Show All</a>
            <% } %>
        </form>
    </div>

    <div class="table-card">
    <table border="1" cellpadding="10">

        <tr>
            <th>Rank</th>
            <th>Student ID</th>
            <th>Student Name</th>
            <th>Email</th>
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
                int rank = 0;
                for (Student student : students) {
                    rank++;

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
            <td><%= rank %></td>
            <td><%= student.getStudentId() %></td>

            <td><%= HtmlUtil.esc(student.getFullName()) %></td>

            <td><%= HtmlUtil.esc(student.getEmail()) %></td>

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
            <td colspan="11" class="empty-state">No Graded Students Yet</td>
        </tr>

        <%
            }
        %>

    </table>
    </div>

    <br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/reports">
        Back to Reports
    </a>

    </div>

</body>
</html>
