<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="java.text.SimpleDateFormat"%>
<%@page import="com.studentmanagement.entities.Enrollment"%>
<%-- شرح الصفحة | Page explanation: enrollments/list - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    SimpleDateFormat dateFormat =
        new SimpleDateFormat("yyyy-MM-dd");

    List<Enrollment> enrollments =
        (List<Enrollment>) request.getAttribute("enrollments");

    String q = (String) request.getAttribute("q");
    if (q == null) q = "";
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Enrollments Management</title>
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

    <h2>Enrollments Management</h2>

    <%
        com.studentmanagement.entities.Course byCourse =
            (com.studentmanagement.entities.Course) request.getAttribute("course");
        if (byCourse != null) {
    %>
    <h3>Students of course: <%= HtmlUtil.esc(byCourse.getCourseName()) %> (<%= HtmlUtil.esc(byCourse.getCourseCode()) %>)</h3>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/enrollments">Show All Enrollments</a>
    <br><br>
    <% } %>

    <p class="page-header">
        Enrollments are edited here. Adding a student with his
        courses happens on the Add Student page. To move a student
        to another department (transfer), change his department on
        the Student Edit page — his enrollments stay as they are
        unless they are edited here.
    </p>

    <a class="btn" href="${pageContext.request.contextPath}/admin/enrollments?action=register">
        Register Student
    </a>

    <br><br>

    <form method="get"
          action="${pageContext.request.contextPath}/admin/enrollments"
          class="search-bar">
        <% if (byCourse != null) { %>
            <input type="hidden" name="action" value="byCourse">
            <input type="hidden" name="courseId"
                   value="<%= byCourse.getCourseId() %>">
        <% } %>

        <input type="text"
               name="q"
               placeholder="Search by anything: name, ID, email, department, course, teacher, date, score..."
               value="<%= HtmlUtil.esc(q) %>">

        <button type="submit" class="btn">Search</button>

        <% if (!q.isEmpty()) { %>
            <a href="${pageContext.request.contextPath}/admin/enrollments<%= byCourse == null ? "" : "?action=byCourse&courseId=" + byCourse.getCourseId() %>"
               class="btn btn-secondary">Show All</a>
        <% } %>

    </form>

    <br>

    <div class="table-card">
    <table border="1" cellpadding="10">

        <tr>
            <th>Enrollment ID</th>
            <th>Student Name</th>
            <th>Course Name</th>
            <th>Academic Year</th>
            <th>Enrollment Date</th>
            <th>Status</th>
            <th>Actions</th>
        </tr>

        <%
            if (enrollments != null && !enrollments.isEmpty()) {

                for (Enrollment enrollment : enrollments) {
        %>

        <tr>

            <td><%= enrollment.getEnrollmentId() %></td>

            <td>
                <%= enrollment.getStudent() == null ? "—" : HtmlUtil.esc(enrollment.getStudent().getFullName()) %>
            </td>

            <td>
                <%= enrollment.getCourse() == null ? "—" : HtmlUtil.esc(enrollment.getCourse().getCourseName()) %>
            </td>

            <td>
                <%= HtmlUtil.esc(enrollment.getAcademicYear()) %>
            </td>

            <td>
                <%= enrollment.getEnrollmentDate() == null
                    ? ""
                    : dateFormat.format(enrollment.getEnrollmentDate()) %>
            </td>

            <td>
                <%= HtmlUtil.esc(enrollment.getEnrollmentStatus()) %>
            </td>

            <td>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/enrollments?action=edit&id=<%= enrollment.getEnrollmentId() %>">
                    Edit
                </a>
                |
                <form action="${pageContext.request.contextPath}/admin/enrollments"
                      method="post"
                      style="display:inline;"
                      onsubmit="return confirm('هل أنت متأكد من حذف هذا التسجيل؟ سيتم حذف درجته (إن وجدت) أيضاً.\nDelete this enrollment? Its grade (if any) will be removed as well.');">
                    <input type="hidden" name="action" value="delete">
                    <input type="hidden" name="enrollmentId"
                           value="<%= enrollment.getEnrollmentId() %>">
                    <button type="submit" class="btn btn-danger">Delete</button>
                </form>
            </td>

        </tr>

        <%
                }

            } else {
        %>

        <tr>
            <td colspan="8">No Enrollments Found</td>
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
