<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="com.studentmanagement.entities.Teacher"%>
<%@page import="com.studentmanagement.entities.Department"%>
<%-- شرح الصفحة | Page explanation: teachers/edit - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    Teacher teacher = (Teacher) request.getAttribute("teacher");

    List<Department> departments =
        (List<Department>) request.getAttribute("departments");

    if (teacher == null) {
        response.sendRedirect(
            request.getContextPath() + "/admin/teachers"
        );
        return;
    }

    int currentDepartmentId =
        teacher.getDepartment() == null ? 0
        : teacher.getDepartment().getDepartmentId();
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Edit Teacher</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css?v=20261230a">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/notifications-print.css?v=20261230d">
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

    <h2>Edit Teacher</h2>

    <form action="${pageContext.request.contextPath}/admin/teachers"
          method="post">

        <input type="hidden" name="action" value="update">

        <input type="hidden" name="teacherId"
               value="<%= teacher.getTeacherId() %>">

        <label>Full Name:</label>
        <input type="text" name="fullName"
               value="<%= HtmlUtil.esc(teacher.getFullName()) %>" required>
        <br><br>

        <label>Email:</label>
        <input type="email" name="email"
               value="<%= HtmlUtil.esc(teacher.getEmail()) %>" required>
        <br><br>

        <label>Phone:</label>
        <input type="tel" name="phone" maxlength="9" pattern="[0-9]{7,9}" inputmode="numeric" title="Digits only, maximum 9 digits" placeholder="Maximum 9 digits"
               value="<%= HtmlUtil.esc(teacher.getPhone()) %>">
        <br><br>

        <label>Address:</label>
        <textarea name="address"><%= HtmlUtil.esc(teacher.getAddress()) %></textarea>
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

        <button class="btn btn-update" type="submit">Update Teacher</button>

        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/teachers">
            Cancel
        </a>

    </form>

    </div>

</body>
</html>
