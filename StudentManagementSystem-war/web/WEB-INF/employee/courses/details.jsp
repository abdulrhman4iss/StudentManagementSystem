<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%-- شرح الصفحة | Page explanation: courses/details - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Employee".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>
<!DOCTYPE html>
<html><head><meta charset="UTF-8"><title>Course Details</title>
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

<%@page import="com.studentmanagement.entities.Course"%>
<% Course course = (Course) request.getAttribute("course"); %>
    <h2>Course Details — تفاصيل المادة</h2>
    <div class="table-card"><table border="1" cellpadding="10">
        <tr><th>Course ID</th><td><%= course.getCourseId() %></td></tr>
        <tr><th>Course Name</th><td><%= HtmlUtil.esc(course.getCourseName()) %></td></tr>
        <tr><th>Course Code</th><td><%= HtmlUtil.esc(course.getCourseCode()) %></td></tr>
        <tr><th>Credit Hours</th><td><%= course.getCreditHours() %></td></tr>
        <tr><th>Department</th><td><%= course.getDepartment() == null ? "" : HtmlUtil.esc(course.getDepartment().getDepartmentName()) %></td></tr>
        <tr><th>Teacher</th><td><%= course.getTeacher() == null ? "" : HtmlUtil.esc(course.getTeacher().getFullName()) %></td></tr>
    </table></div>
    <br>
    <a class="btn" href="${pageContext.request.contextPath}/employee/courses?action=edit&id=<%= course.getCourseId() %>">Edit Course — تعديل</a>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/enrollments?action=byCourse&courseId=<%= course.getCourseId() %>">Students</a>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/grades?courseId=<%= course.getCourseId() %>">Grades</a>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/courses">Back to Courses</a>
    </div></body></html>
