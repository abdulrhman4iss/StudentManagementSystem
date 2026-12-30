<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%-- شرح الصفحة | Page explanation: teachers/details - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Employee".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>
<!DOCTYPE html>
<html><head><meta charset="UTF-8"><title>Teacher Details</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=20261230a">
<meta name="viewport" content="width=device-width, initial-scale=1.0"></head>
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

<%@page import="java.util.List"%>
<%@page import="com.studentmanagement.entities.Teacher"%>
<%@page import="com.studentmanagement.entities.Course"%>
<% Teacher teacher = (Teacher) request.getAttribute("teacher");
   List<Course> courses = (List<Course>) request.getAttribute("courses"); %>
    <h2>Teacher Details — تفاصيل الأستاذ</h2>
    <div class="table-card"><table border="1" cellpadding="10">
        <tr><th>Teacher ID</th><td><%= teacher.getTeacherId() %></td></tr>
        <tr><th>Full Name</th><td><%= HtmlUtil.esc(teacher.getFullName()) %></td></tr>
        <tr><th>Email</th><td><%= HtmlUtil.esc(teacher.getEmail()) %></td></tr>
        <tr><th>Phone</th><td><%= HtmlUtil.esc(teacher.getPhone()) %></td></tr>
        <tr><th>Address</th><td><%= HtmlUtil.esc(teacher.getAddress()) %></td></tr>
        <tr><th>Department</th><td><%= teacher.getDepartment() == null ? "Not Assigned" : HtmlUtil.esc(teacher.getDepartment().getDepartmentName()) %></td></tr>
    </table></div>
    <h3>Courses Taught — المواد التي يدرّسها</h3>
    <div class="table-card"><table border="1" cellpadding="10">
        <tr><th>Course</th><th>Code</th><th>Credit Hours</th><th>Actions</th></tr>
        <% if (courses != null && !courses.isEmpty()) { for (Course c : courses) { %>
        <tr><td><%= HtmlUtil.esc(c.getCourseName()) %></td><td><%= HtmlUtil.esc(c.getCourseCode()) %></td>
            <td><%= c.getCreditHours() %></td>
            <td><a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/courses?action=details&id=<%= c.getCourseId() %>">Details</a>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/courses?action=edit&id=<%= c.getCourseId() %>">Edit</a></td></tr>
        <% } } else { %><tr><td colspan="4">No Courses</td></tr><% } %>
    </table></div>
    <br>
    <a class="btn" href="${pageContext.request.contextPath}/employee/teachers?action=edit&id=<%= teacher.getTeacherId() %>">Edit Teacher — تعديل</a>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/teachers">Back to Teachers</a>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/dashboard">Back to Dashboard</a>
    </div></body></html>
