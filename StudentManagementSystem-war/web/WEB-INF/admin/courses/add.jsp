<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="com.studentmanagement.entities.Department"%>
<%@page import="com.studentmanagement.entities.Teacher"%>
<%-- شرح الصفحة | Page explanation: courses/add - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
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
    <title>Add Course</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css?v=20261230a">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/notifications-print.css?v=20261230f">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
    <a class="notification-bell" href="${pageContext.request.contextPath}/admin/notifications" title="Grade notifications">&#128276;<% int gradeNotificationCount = com.studentmanagement.services.GradeNotificationMDB.getNotifications().size(); if (gradeNotificationCount > 0) { %><span class="notification-badge"><%= gradeNotificationCount %></span><% } %></a>

    <label class="theme-switch" title="تبديل الوضع الداكن / الفاتح"><input type="checkbox" class="theme-toggle"><span class="theme-knob"></span><span class="theme-label">☀️</span></label>
    <script>(function(){try{var s=localStorage.getItem('sms-theme');var c=document.querySelector('.theme-toggle');if(!c)return;if(s==='light'){c.checked=true;}c.addEventListener('change',function(){try{localStorage.setItem('sms-theme',c.checked?'light':'dark');}catch(e){}});}catch(e){}})();</script>
    <div class="brand"><span class="brand-mark">&gt;_ issa</span></div>
    <div class="container">

    <h2>Add New Course</h2>

    <form action="${pageContext.request.contextPath}/admin/courses"
          method="post">

        <input type="hidden" name="action" value="add">

        <% if (request.getAttribute("error") != null) { %>
            <p class="alert alert-danger">
                <%= HtmlUtil.esc((String) request.getAttribute("error")) %>
            </p>
        <% } %>

        <label>Course Name:</label>
        <input type="text" name="courseName" required>
        <br><br>

        <label>Course Code:</label>
        <input type="text" name="courseCode" required>
        <br><br>

        <label>Credit Hours:</label>
        <input type="number" name="creditHours" min="1" required>
        <br><br>

        <label>Level — المستوى:</label>
        <select name="courseLevel">
            <option value="1">Level One — المستوى الأول</option>
            <option value="2">Level Two — المستوى الثاني</option>
            <option value="3">Level Three — المستوى الثالث</option>
            <option value="4">Level Four — المستوى الرابع</option>
            <option value="0">No Level — بدون مستوى</option>
        </select>
        <br><br>

        <label>Department:</label>

        <%
            List<Department> deptCheck =
                (List<Department>) request.getAttribute("departments");
            if (deptCheck == null || deptCheck.isEmpty()) {
        %>
        <div class="alert warning">⚠️ لا يوجد أي قسم بعد — أضف قسمًا أولاً من <a href="${pageContext.request.contextPath}/admin/departments?action=add">صفحة الأقسام</a> ثم ارجع إلى هنا.</div>
        <%
            }
        %>

        <select name="departmentId" required>
            <option value="">-- Select Department --</option>

            <%
                List<Department> departments =
                    (List<Department>) request.getAttribute("departments");

                if (departments != null) {
                    for (Department department : departments) {
            %>

                <option value="<%= department.getDepartmentId() %>">
                    <%= HtmlUtil.esc(department.getDepartmentName()) %>
                </option>

            <%
                    }
                }
            %>

        </select>

        <br><br>

        <label>Teacher:</label>

        <%
            List<Teacher> teacherCheck =
                (List<Teacher>) request.getAttribute("teachers");
            if (teacherCheck == null || teacherCheck.isEmpty()) {
        %>
        <div class="alert warning">⚠️ لا يوجد أي أستاذ بعد — أضف أستاذًا أولاً من <a href="${pageContext.request.contextPath}/admin/teachers?action=add">صفحة الأساتذة</a> ثم ارجع إلى هنا.</div>
        <%
            }
        %>

        <select name="teacherId" required>
            <option value="">-- Select Teacher --</option>

            <%
                List<Teacher> teachers =
                    (List<Teacher>) request.getAttribute("teachers");

                if (teachers != null) {
                    for (Teacher teacher : teachers) {
            %>

                <option value="<%= teacher.getTeacherId() %>">
                    <%= HtmlUtil.esc(teacher.getFullName()) %>
                </option>

            <%
                    }
                }
            %>

        </select>

        <br><br>

        <button class="btn" type="submit">Add Course</button>

        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/courses">
            Cancel
        </a>

    </form>

    </div>

</body>
</html>
