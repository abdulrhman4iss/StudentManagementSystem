<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%-- شرح الصفحة | Page explanation: admin/notifications - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    List<String> notifications = (List<String>) request.getAttribute("notifications");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>JMS Notifications - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=20261230a">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/notifications-print.css?v=20261230c">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
    <label class="theme-switch" title="تبديل الوضع الداكن / الفاتح"><input type="checkbox" class="theme-toggle"><span class="theme-knob"></span><span class="theme-label">☀️</span></label>
    <script>(function(){try{var s=localStorage.getItem('sms-theme');var c=document.querySelector('.theme-toggle');if(!c)return;if(s==='light'){c.checked=true;}c.addEventListener('change',function(){try{localStorage.setItem('sms-theme',c.checked?'light':'dark');}catch(e){}});}catch(e){}})();</script>
    <div class="brand"><span class="brand-mark">&gt;_ issa</span></div>
    <div class="container">
        <h1>JMS Notifications</h1>
        <p>Latest events received through the JMS queue, newest first.</p>
        <% if (notifications == null || notifications.isEmpty()) { %>
            <p>No notifications yet. Add, edit or delete any record and it will appear here.</p>
        <% } else { %>
            <div class="table-card"><table>
                <thead><tr><th>#</th><th>Notification</th></tr></thead>
                <tbody>
                <% int i = 1; for (String n : notifications) { %>
                    <tr><td><%= i++ %></td><td><%= HtmlUtil.esc(n) %></td></tr>
                <% } %>
                </tbody>
            </table></div>
        <% } %>
        <p><a class="btn" href="${pageContext.request.contextPath}/admin/dashboard">Back to Dashboard</a></p>
    </div>
</body>
</html>
