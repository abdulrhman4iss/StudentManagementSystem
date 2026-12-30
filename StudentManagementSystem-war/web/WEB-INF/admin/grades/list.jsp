<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="com.studentmanagement.entities.Grade"%>
<%-- شرح الصفحة | Page explanation: grades/list - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    List<Grade> grades =
        (List<Grade>) request.getAttribute("grades");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Grades Management</title>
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

<% String flashMessage = com.studentmanagement.controllers.FlashHelper.takeMessage(request); if (flashMessage != null) { %>
    <p class="alert alert-success"><%= HtmlUtil.esc(flashMessage) %></p>
<% } String flashError = com.studentmanagement.controllers.FlashHelper.takeError(request); if (flashError != null) { %>
    <p class="alert alert-danger"><%= HtmlUtil.esc(flashError) %></p>
<% } %>

    <h2>Grades Management</h2>

    <%
        com.studentmanagement.entities.Course gradeCourse =
            (com.studentmanagement.entities.Course) request.getAttribute("course");
        if (gradeCourse != null) {
    %>
    <h3>Grades of course: <%= HtmlUtil.esc(gradeCourse.getCourseName()) %> (<%= HtmlUtil.esc(gradeCourse.getCourseCode()) %>)</h3>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/grades">Show All Grades</a>
    <br><br>
    <% } %>

    <a class="btn" href="${pageContext.request.contextPath}/admin/grades?action=add">
        Add Grades
    </a>

    <br><br>

    <%
        String q = (String) request.getAttribute("q");
        if (q == null) q = "";
    %>

    <form method="get"
          action="${pageContext.request.contextPath}/admin/grades"
          class="search-bar">
        <% if (gradeCourse != null) { %>
            <input type="hidden" name="courseId"
                   value="<%= gradeCourse.getCourseId() %>">
        <% } %>

        <input type="text"
               name="q"
               placeholder="Search by anything: name, ID, email, department, course, teacher, date, score..."
               value="<%= HtmlUtil.esc(q) %>">

        <button type="submit" class="btn">Search</button>

        <% if (!q.isEmpty()) { %>
            <a href="${pageContext.request.contextPath}/admin/grades<%= gradeCourse == null ? "" : "?courseId=" + gradeCourse.getCourseId() %>"
               class="btn btn-secondary">Show All</a>
        <% } %>

    </form>

    <div class="table-card">
    <table border="1" cellpadding="10">

        <tr>
            <th>Grade ID</th>
            <th>Student Name</th>
            <th>Course Name</th>
            <th>Teacher</th>
            <th>Score</th>
            <th>Letter Grade</th>
            <th>Grade Points</th>
            <th>Actions</th>
        </tr>

        <%
            if (grades != null && !grades.isEmpty()) {

                for (Grade grade : grades) {

                    int studentId =
                        grade.getEnrollment() == null
                            || grade.getEnrollment().getStudent() == null
                        ? 0
                        : grade.getEnrollment()
                             .getStudent()
                             .getStudentId();
        %>

        <tr>

            <td>
                <%= grade.getGradeId() %>
            </td>

            <td>
                <%= grade.getEnrollment() == null || grade.getEnrollment().getStudent() == null ? "—" : HtmlUtil.esc(grade.getEnrollment().getStudent().getFullName()) %>
            </td>

            <td>
                <%= grade.getEnrollment() == null || grade.getEnrollment().getCourse() == null ? "—" : HtmlUtil.esc(grade.getEnrollment().getCourse().getCourseName()) %>
            </td>

            <td>
                <%= grade.getEnrollment() == null || grade.getEnrollment().getCourse() == null || grade.getEnrollment().getCourse().getTeacher() == null ? "—" : HtmlUtil.esc(grade.getEnrollment().getCourse().getTeacher().getFullName()) %>
            </td>

            <td>
                <%= grade.getScore() %>
            </td>

            <td>
                <%= HtmlUtil.esc(grade.getLetterGrade()) %>
            </td>

            <td>
                <%= grade.getGradePoints() %>
            </td>

            <td>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/grades?action=edit&id=<%= grade.getGradeId() %>">
                    Edit
                </a>

                |

                <% if (studentId != 0) { %>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/grades?action=student&studentId=<%= studentId %>">
                    Student Report
                </a>
                <% } %>
            </td>

        </tr>

        <%
                }

            } else {
        %>

        <tr>
            <td colspan="8">No Grades Found</td>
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

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/dashboard">
        Back to Dashboard
    </a>

    </div>

</body>
</html>
