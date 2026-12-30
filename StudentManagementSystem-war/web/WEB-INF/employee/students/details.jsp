<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="com.studentmanagement.entities.Student"%>
<%-- شرح الصفحة | Page explanation: students/details - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Employee".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    Student student =
        (Student) request.getAttribute("student");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Student Details</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css?v=20261230a">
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


    <h2>Student Details</h2>

    <div class="table-card">
    <table border="1" cellpadding="10">

        <tr>
            <th>Student ID</th>
            <td><%= student.getStudentId() %></td>
        </tr>

        <tr>
            <th>Full Name</th>
            <td><%= HtmlUtil.esc(student.getFullName()) %></td>
        </tr>

        <tr>
            <th>Email</th>
            <td><%= HtmlUtil.esc(student.getEmail()) %></td>
        </tr>

        <tr>
            <th>Phone</th>
            <td><%= HtmlUtil.esc(student.getPhone()) %></td>
        </tr>

        <tr>
            <th>Address</th>
            <td><%= HtmlUtil.esc(student.getAddress()) %></td>
        </tr>

        <tr>
            <th>Academic Level</th>
            <td><%= HtmlUtil.esc(student.getAcademicLevel()) %></td>
        </tr>

        <tr>
            <th>Department</th>
            <td>
                <%= student.getDepartment() == null ? "Not Assigned" : HtmlUtil.esc(student.getDepartment().getDepartmentName()) %>
            </td>
        </tr>

    </table>
    </div>


    <h2>Enrolled Courses — الكورسات المسجلة</h2>
<%
    java.util.List<com.studentmanagement.entities.Enrollment> enrollments =
        (java.util.List<com.studentmanagement.entities.Enrollment>) request.getAttribute("enrollments");
    java.util.List<com.studentmanagement.entities.Grade> grades =
        (java.util.List<com.studentmanagement.entities.Grade>) request.getAttribute("grades");
    java.util.Map<Integer, com.studentmanagement.entities.Grade> gradeByEnrollment =
        new java.util.HashMap<>();
    if (grades != null) {
        for (com.studentmanagement.entities.Grade g : grades) {
            if (g.getEnrollment() != null) {
                gradeByEnrollment.put(g.getEnrollment().getEnrollmentId(), g);
            }
        }
    }
    if (enrollments == null || enrollments.isEmpty()) {
%>
    <p>No courses enrolled yet — لا توجد كورسات مسجلة بعد.</p>
<%
    } else {
%>
    <div class="table-card">
    <table border="1" cellpadding="10">
        <tr>
            <th>Course</th><th>Code</th><th>Department</th>
            <th>Teacher</th><th>Credit Hours</th><th>Level</th>
            <th>Academic Year</th><th>Status</th><th>Grade</th>
        </tr>
<%
        for (com.studentmanagement.entities.Enrollment e : enrollments) {
            com.studentmanagement.entities.Course c = e.getCourse();
            com.studentmanagement.entities.Grade g =
                gradeByEnrollment.get(e.getEnrollmentId());
%>
        <tr>
            <td><%= c == null ? "—" : HtmlUtil.esc(c.getCourseName()) %></td>
            <td><%= c == null ? "—" : HtmlUtil.esc(c.getCourseCode()) %></td>
            <td><%= c == null || c.getDepartment() == null ? "—" : HtmlUtil.esc(c.getDepartment().getDepartmentName()) %></td>
            <td><%= c == null || c.getTeacher() == null ? "—" : HtmlUtil.esc(c.getTeacher().getFullName()) %></td>
            <td><%= c == null ? "—" : c.getCreditHours() %></td>
            <td><%= HtmlUtil.esc(student.getAcademicLevel()) %></td>
            <td><%= HtmlUtil.esc(e.getAcademicYear()) %></td>
            <td><%= HtmlUtil.esc(e.getEnrollmentStatus()) %></td>
            <td><%= g == null || g.getScore() == null ? "—" : g.getScore() + (g.getLetterGrade() == null ? "" : " (" + HtmlUtil.esc(g.getLetterGrade()) + ")") %></td>
        </tr>
<%
        }
%>
    </table>
    </div>
<%
    }
%>

    <br>

    <a class="btn" href="${pageContext.request.contextPath}/employee/students?action=edit&id=<%= student.getStudentId() %>">
        Edit Student — تعديل
    </a>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/students">
        Back to Students
    </a>

    <br><br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/dashboard">
        Back to Dashboard
    </a>

    </div>

</body>
</html>
