<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="com.studentmanagement.entities.Course"%>
<%-- شرح الصفحة | Page explanation: courses/list - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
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
    <title>Courses</title>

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

        <h1>Courses List</h1>
        <p><a class="btn" href="${pageContext.request.contextPath}/employee/courses?action=add">Add Course</a></p>

        <div class="card">

            <%
                String q = (String) request.getAttribute("q");
                if (q == null) q = "";
            %>

            <form method="get"
                  action="${pageContext.request.contextPath}/employee/courses"
                  class="search-bar">

                <input type="text"
                       name="q"
                       placeholder="Search by anything: name, ID, email, department, course, teacher, date, score..."
                       value="<%= HtmlUtil.esc(q) %>">

                <select id="departmentSearch" onchange="var q=this.form.querySelector('input[name=q]');q.value=this.value;this.form.submit();"><option value="">All Departments</option><% java.util.List<com.studentmanagement.entities.Department> sd=(java.util.List<com.studentmanagement.entities.Department>)request.getAttribute("searchDepartments"); if(sd!=null){for(com.studentmanagement.entities.Department d:sd){%><option value="<%= HtmlUtil.esc(d.getDepartmentName()) %>"><%= HtmlUtil.esc(d.getDepartmentName()) %></option><%}}%></select>
            <button type="submit" class="btn">Search</button>

                <% if (!q.isEmpty()) { %>
                    <a href="${pageContext.request.contextPath}/employee/courses"
                       class="btn btn-secondary">Show All</a>
                <% } %>

            </form>

            <div class="table-card">
    <table>
                <tr>
                    <th>Course ID</th>
                    <th>Course Name</th>
                    <th>Course Code</th>
                    <th>Credit Hours</th>
                    <th>Department</th>
                    <th>Teacher</th>
                    <th>Actions</th>
                </tr>

                <%
                    List<Course> courses =
                        (List<Course>) request.getAttribute("courses");

                    if (courses != null && !courses.isEmpty()) {
                        for (Course course : courses) {
                %>

                <tr>
                    <td><%= course.getCourseId() %></td>
                    <td><%= HtmlUtil.esc(course.getCourseName()) %></td>
                    <td><%= HtmlUtil.esc(course.getCourseCode()) %></td>
                    <td><%= course.getCreditHours() %></td>

                    <td>
                        <%= course.getDepartment() != null ? HtmlUtil.esc(course.getDepartment().getDepartmentName()) : "" %>
                    </td>

                    <td>
                        <%= course.getTeacher() != null ? HtmlUtil.esc(course.getTeacher().getFullName()) : "" %>
                    </td>

                    <td>
                        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/courses?action=details&id=<%= course.getCourseId() %>">
                            Details
                        </a>
                        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/courses?action=edit&id=<%= course.getCourseId() %>">
                            Edit
                        </a>
                        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/enrollments?action=byCourse&courseId=<%= course.getCourseId() %>">
                            Students
                        </a>

                        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/grades?courseId=<%= course.getCourseId() %>">
                            Grades
                        </a>
                    </td>
                </tr>

                <%
                        }
                    } else {
                %>

                <tr>
                    <td colspan="7">No Courses Found</td>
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

        </div>

        <br>

        <a href="<%= request.getContextPath() %>/employee/dashboard"
           class="btn btn-secondary">
            Back to Dashboard
        </a>

    </div>

</body>
</html>
