<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="com.studentmanagement.entities.Grade"%>
<%-- شرح الصفحة | Page explanation: grades/edit - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    Grade grade = (Grade) request.getAttribute("grade");

    if (grade == null) {
        response.sendRedirect(
            request.getContextPath() + "/admin/grades"
        );
        return;
    }

    int studentId = grade.getEnrollment() == null
        || grade.getEnrollment().getStudent() == null ? 0
        : grade.getEnrollment()
                         .getStudent()
                         .getStudentId();
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Edit Grade</title>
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
<% String flashMessage = com.studentmanagement.controllers.FlashHelper.takeMessage(request); if (flashMessage != null) { %>
    <p class="alert alert-success"><%= HtmlUtil.esc(flashMessage) %></p>
<% } String flashError = com.studentmanagement.controllers.FlashHelper.takeError(request); if (flashError != null) { %>
    <p class="alert alert-danger"><%= HtmlUtil.esc(flashError) %></p>
<% } %>


    <h2>Edit Grade</h2>

    <p>
        <strong>Student:</strong>
        <%= grade.getEnrollment() == null || grade.getEnrollment().getStudent() == null ? "—" : HtmlUtil.esc(grade.getEnrollment().getStudent().getFullName()) %>
    </p>

    <p>
        <strong>Course:</strong>
        <%= grade.getEnrollment() == null || grade.getEnrollment().getCourse() == null ? "—" : HtmlUtil.esc(grade.getEnrollment().getCourse().getCourseName()) %>
    </p>

    <p>
        <strong>Teacher:</strong>
        <%= grade.getEnrollment() == null || grade.getEnrollment().getCourse() == null || grade.getEnrollment().getCourse().getTeacher() == null ? "—" : HtmlUtil.esc(grade.getEnrollment().getCourse().getTeacher().getFullName()) %>
    </p>

    <p>
        <strong>Credit Hours:</strong>
        <%= grade.getEnrollment().getCourse().getCreditHours() %>
    </p>

    <form action="${pageContext.request.contextPath}/admin/grades"
          method="post">

        <input type="hidden" name="action" value="update">

        <input type="hidden"
               name="gradeId"
               value="<%= grade.getGradeId() %>">

        <label>Score:</label>

        <input type="number"
               id="score"
               name="score"
               min="0"
               max="100"
               step="0.01"
               value="<%= grade.getScore() %>"
               oninput="calculateGrade()"
               required>

        <br><br>

        <label>Letter Grade:</label>

        <input type="text"
               id="letterGrade"
               name="letterGrade"
               value="<%= HtmlUtil.esc(grade.getLetterGrade()) %>"
               readonly
               required>

        <br><br>

        <label>Grade Points:</label>

        <input type="number"
               id="gradePoints"
               name="gradePoints"
               value="<%= grade.getGradePoints() %>"
               step="0.01"
               readonly
               required>

        <br><br>

        <button class="btn btn-update" type="submit">Update Grade</button>

        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/grades?action=student&studentId=<%= studentId %>">
            Cancel
        </a>

    </form>

    <script>
        function calculateGrade() {

            const scoreInput = document.getElementById("score");
            const letterInput = document.getElementById("letterGrade");
            const pointsInput = document.getElementById("gradePoints");

            if (scoreInput.value.trim() === "") {
                letterInput.value = "";
                pointsInput.value = "";
                return;
            }

            const score = parseFloat(scoreInput.value);

            if (isNaN(score) || score < 0 || score > 100) {
                letterInput.value = "";
                pointsInput.value = "";
                return;
            }

            if (score >= 90) {
                letterInput.value = "A";
                pointsInput.value = "4.00";
            } else if (score >= 85) {
                letterInput.value = "A-";
                pointsInput.value = "3.70";
            } else if (score >= 80) {
                letterInput.value = "B+";
                pointsInput.value = "3.30";
            } else if (score >= 75) {
                letterInput.value = "B";
                pointsInput.value = "3.00";
            } else if (score >= 70) {
                letterInput.value = "B-";
                pointsInput.value = "2.70";
            } else if (score >= 65) {
                letterInput.value = "C+";
                pointsInput.value = "2.30";
            } else if (score >= 60) {
                letterInput.value = "C";
                pointsInput.value = "2.00";
            } else if (score >= 50) {
                letterInput.value = "D";
                pointsInput.value = "1.00";
            } else {
                letterInput.value = "F";
                pointsInput.value = "0.00";
            }
        }

        calculateGrade();
    </script>

    </div>

</body>
</html>
