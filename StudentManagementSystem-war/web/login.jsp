<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%-- شرح الصفحة | Page explanation: web/login - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Student Management System - Login</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css?v=20261230a">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>

<body class="login-page">
    <label class="theme-switch" title="تبديل الوضع الداكن / الفاتح"><input type="checkbox" class="theme-toggle"><span class="theme-knob"></span><span class="theme-label">☀️</span></label>
    <script>(function(){try{var s=localStorage.getItem('sms-theme');var c=document.querySelector('.theme-toggle');if(!c)return;if(s==='light'){c.checked=true;}c.addEventListener('change',function(){try{localStorage.setItem('sms-theme',c.checked?'light':'dark');}catch(e){}});}catch(e){}})();</script>
    <div class="brand"><span class="brand-mark">&gt;_ issa</span></div>

    <div class="container">

        <div class="card login-card">

            <div class="brand-mark brand-mark-lg">&gt;_ issa</div>
            <h1>Student Management System</h1>
            <h2>Login</h2>

            <form action="${pageContext.request.contextPath}/login"
                  method="post">

                <label>Username:</label>
                <input type="text" name="username"
                       placeholder="Enter your username" required>

                <br><br>

                <label>Password:</label>
                <input type="password" name="password"
                       placeholder="Enter your password" required>

                <br><br>

                <button type="submit" class="btn">
                    Login
                </button>

            </form>

            <% if (request.getAttribute("error") != null) { %>
            <p class="alert alert-danger">
                ${error}
            </p>
            <% } %>

        </div>

    </div>

</body>
</html>
