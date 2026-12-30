<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%-- شرح الصفحة | Page explanation: grades/list - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.studentmanagement.entities.Grade" %>
<%@ page import="com.studentmanagement.entities.Student" %>
<%@ page import="com.studentmanagement.entities.Course" %>

<%
    if (session.getAttribute("role") == null ||
        !"Employee".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    // Default mode: ONE row per student.
    List<Student> students =
        (List<Student>) request.getAttribute("students");

    // studentId -> { subjects count, graded count }
    Map<Integer, int[]> counts =
        (Map<Integer, int[]>) request.getAttribute("counts");

    // Course mode (from the courses list): grades of one course.
    Course gradeCourse =
        (Course) request.getAttribute("course");

    List<Grade> grades =
        (List<Grade>) request.getAttribute("grades");

    String q = (String) request.getAttribute("q");
    if (q == null) q = "";
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Employee - Grades Management</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css?v=20261230a">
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

<h2>Grades Management | إدارة الدرجات</h2>

<% if (gradeCourse != null) { %>
    <h3>Grades of course: <%= HtmlUtil.esc(gradeCourse.getCourseName()) %> (<%= HtmlUtil.esc(gradeCourse.getCourseCode()) %>)</h3>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/grades">Show All Students | كل الطلاب</a>
    <br><br>
<% } %>

<a class="btn" href="${pageContext.request.contextPath}/employee/grades?action=add">
    Add Grades
</a>

<a class="btn btn-secondary" href="<%= request.getContextPath() %>/employee/dashboard">
    Back to Dashboard
</a>

<hr>

<form method="get"
      action="${pageContext.request.contextPath}/employee/grades"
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
        <a href="${pageContext.request.contextPath}/employee/grades<%= gradeCourse == null ? "" : "?courseId=" + gradeCourse.getCourseId() %>"
           class="btn btn-secondary">Show All</a>
    <% } %>

</form>

<% if (gradeCourse == null) { %>

<h3>Students | الطلاب</h3>
<p>Choose a student to see and edit all his subjects and grades. |
   اختر طالبًا لعرض وتعديل كل مواده ودرجاته.</p>

<div class="table-card">
    <table>
    <tr>
        <th>Student ID</th>
        <th>Full Name</th>
        <th>Email</th>
        <th>Department</th>
        <th>Subjects</th>
        <th>Graded</th>
        <th>Actions</th>
    </tr>

    <% if (students != null && !students.isEmpty()) {
        for (Student student : students) {
            int[] count = counts == null
                ? null : counts.get(student.getStudentId());
            int subjects = count == null ? 0 : count[0];
            int graded = count == null ? 0 : count[1];
    %>

        <tr>
            <td><%= student.getStudentId() %></td>
            <td><%= HtmlUtil.esc(student.getFullName()) %></td>
            <td><%= HtmlUtil.esc(student.getEmail()) %></td>
            <td><%= student.getDepartment() == null ? "—" : HtmlUtil.esc(student.getDepartment().getDepartmentName()) %></td>
            <td><%= subjects %></td>
            <td><%= graded %></td>
            <td>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/grades?action=student&studentId=<%= student.getStudentId() %>">
                    Details / Edit Grades
                </a>
            </td>
        </tr>

    <%  }
    } else { %>

        <tr>
            <td colspan="7" class="empty-state">No Students Found | لا يوجد طلاب</td>
        </tr>

    <% } %>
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

<% } else { %>

<div class="table-card">
    <table>
    <tr>
        <th>Grade ID</th>
        <th>Student</th>
        <th>Course</th>
        <th>Score</th>
        <th>Letter Grade</th>
        <th>Grade Points</th>
        <th>Actions</th>
    </tr>

    <% if (grades != null && !grades.isEmpty()) {
        for (Grade grade : grades) { %>

        <tr>
            <td><%= grade.getGradeId() %></td>
            <td><%= grade.getEnrollment() == null || grade.getEnrollment().getStudent() == null ? "—" : HtmlUtil.esc(grade.getEnrollment().getStudent().getFullName()) %></td>
            <td><%= grade.getEnrollment() == null || grade.getEnrollment().getCourse() == null ? "—" : HtmlUtil.esc(grade.getEnrollment().getCourse().getCourseName()) %></td>
            <td><%= grade.getScore() %></td>
            <td><%= HtmlUtil.esc(grade.getLetterGrade()) %></td>
            <td><%= grade.getGradePoints() %></td>
            <td>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/grades?action=edit&id=<%= grade.getGradeId() %>">
                    Edit
                </a>
            </td>
        </tr>

    <%  }
    } else { %>

        <tr>
            <td colspan="7" class="empty-state">No Grades Found</td>
        </tr>

    <% } %>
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

<% } %>

    </div>

</body>
</html>
