<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="com.studentmanagement.entities.Course"%>
<%@page import="com.studentmanagement.entities.Department"%>
<%@page import="com.studentmanagement.entities.Teacher"%>
<%@page import="com.studentmanagement.services.CourseServiceBean"%>
<%-- شرح الصفحة | Page explanation: courses/edit - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    Course course = (Course) request.getAttribute("course");

    List<Department> departments =
        (List<Department>) request.getAttribute("departments");

    List<Teacher> teachers =
        (List<Teacher>) request.getAttribute("teachers");

    if (course == null) {
        response.sendRedirect(
            request.getContextPath() + "/admin/courses"
        );
        return;
    }

    int currentDepartmentId =
        course.getDepartment() == null ? 0
        : course.getDepartment().getDepartmentId();

    int currentTeacherId =
        course.getTeacher() == null ? 0
        : course.getTeacher().getTeacherId();
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Edit Course</title>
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



    <% if (request.getAttribute("error") != null) { %>
        <p class="alert alert-danger">
            <%= HtmlUtil.esc((String) request.getAttribute("error")) %>
        </p>
    <% } %>

    <h2>Edit Course</h2>

    <form action="${pageContext.request.contextPath}/admin/courses"
          method="post">

        <input type="hidden" name="action" value="update">

        <input type="hidden" name="courseId"
               value="<%= course.getCourseId() %>">

        <label>Course Name:</label>
        <input type="text" name="courseName"
               value="<%= HtmlUtil.esc(CourseServiceBean.baseName(course.getCourseName())) %>" required>
        <br><br>

        <label>Level — المستوى:</label>
        <% int currentLevel =
               CourseServiceBean.levelOf(course.getCourseName()); %>
        <select name="courseLevel">
            <option value="1" <%= currentLevel == 1 ? "selected" : "" %>>Level One — المستوى الأول</option>
            <option value="2" <%= currentLevel == 2 ? "selected" : "" %>>Level Two — المستوى الثاني</option>
            <option value="3" <%= currentLevel == 3 ? "selected" : "" %>>Level Three — المستوى الثالث</option>
            <option value="4" <%= currentLevel == 4 ? "selected" : "" %>>Level Four — المستوى الرابع</option>
            <option value="0" <%= currentLevel == 0 ? "selected" : "" %>>No Level — بدون مستوى</option>
        </select>
        <br><br>

        <label>Course Code:</label>
        <input type="text" name="courseCode"
               value="<%= HtmlUtil.esc(course.getCourseCode()) %>" required>
        <br><br>

        <label>Credit Hours:</label>
        <input type="number" name="creditHours" min="1"
               value="<%= course.getCreditHours() %>" required>
        <br><br>

        <label>Department:</label>

        <select name="departmentId" required>
            <option value="">-- Select Department --</option>

            <%
                if (departments != null) {
                    for (Department department : departments) {
            %>

                <option value="<%= department.getDepartmentId() %>"
                    <%= department.getDepartmentId() == currentDepartmentId ? "selected" : "" %>>
                    <%= HtmlUtil.esc(department.getDepartmentName()) %>
                </option>

            <%
                    }
                }
            %>

        </select>

        <br><br>

        <label>Teacher:</label>

        <select name="teacherId" required>
            <option value="">-- Select Teacher --</option>

            <%
                if (teachers != null) {
                    for (Teacher teacher : teachers) {
            %>

                <option value="<%= teacher.getTeacherId() %>"
                    <%= teacher.getTeacherId() == currentTeacherId ? "selected" : "" %>>
                    <%= HtmlUtil.esc(teacher.getFullName()) %>
                </option>

            <%
                    }
                }
            %>

        </select>

        <br><br>

        <button class="btn btn-update" type="submit">Update Course</button>

        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/courses">
            Cancel
        </a>

    </form>

    </div>

</body>
</html>
