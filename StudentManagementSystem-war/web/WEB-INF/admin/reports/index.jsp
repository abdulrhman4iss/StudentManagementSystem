<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>

<% String q = request.getAttribute("q") == null ? "" : request.getAttribute("q").toString(); %>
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
    <title>Reports Management</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css?v=20261223f">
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


    <h2>Reports Management</h2>
    <div class="card">
        <h3>Search / بحث</h3>
        <form method="get"
              action="${pageContext.request.contextPath}/admin/reports"
              class="search-bar">
            <input type="hidden" name="action" value="gpa">
            <input type="text" name="q"
                   placeholder="Search by anything: name, ID, email, department, course, teacher, date, score..."
                   value="<%= HtmlUtil.esc(q) %>">
            <button type="submit" class="btn">Search</button>
            <% if (!q.isEmpty()) { %>
                <a href="${pageContext.request.contextPath}/admin/reports?action=gpa"
                   class="btn btn-secondary">Show All</a>
            <% } %>
        </form>
    </div>


    <h3>Reports Sections</h3>

    <ul class="nav-links">
        <li>
            <a href="${pageContext.request.contextPath}/admin/reports?action=gpa">
                GPA Reports
            </a>
        </li>

        <li>
            <a href="${pageContext.request.contextPath}/admin/reports?action=gpa">
                Student Academic Reports
            </a>
        </li>

        <li>
            <a href="${pageContext.request.contextPath}/admin/reports?action=top">
                Top Students
            </a>
        </li>

        <li>
            <a href="${pageContext.request.contextPath}/admin/reports?action=courses">
                Course Reports
            </a>
        </li>
    </ul>

    <br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/dashboard">
        Back to Dashboard
    </a>

    </div>

</body>
</html>
