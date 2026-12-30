<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="com.studentmanagement.entities.Department"%>
<%-- شرح الصفحة | Page explanation: teachers/add - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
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
    <title>Add Teacher</title>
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

    <h2>Add New Teacher</h2>

    <form action="${pageContext.request.contextPath}/admin/teachers"
          method="post">

        <input type="hidden" name="action" value="add">

        <% if (request.getAttribute("error") != null) { %>
            <p class="alert alert-danger">
                <%= HtmlUtil.esc((String) request.getAttribute("error")) %>
            </p>
        <% } %>

        <label>Full Name:</label>
        <input type="text" name="fullName" required>
        <br><br>

        <label>Email:</label>
        <input type="email" name="email" required>
        <br><br>

        <label>Phone:</label>
        <input type="tel" name="phone" maxlength="9" pattern="[0-9]{7,9}" inputmode="numeric" title="Digits only, maximum 9 digits" placeholder="Maximum 9 digits">
        <br><br>

        <label>Address:</label>
        <textarea name="address"></textarea>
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

        <button class="btn" type="submit">Add Teacher</button>

        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/teachers">
            Cancel
        </a>

    </form>

    </div>

</body>
</html>
