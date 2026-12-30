<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="com.studentmanagement.entities.Student"%>
<%@page import="com.studentmanagement.entities.Course"%>
<%@page import="com.studentmanagement.entities.Department"%>
<%-- شرح الصفحة | Page explanation: enrollments/register - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    List<Student> students =
        (List<Student>) request.getAttribute("students");
    List<Department> departments =
        (List<Department>) request.getAttribute("departments");
    List<Course> courses =
        (List<Course>) request.getAttribute("courses");
    Integer selectedStudentId =
        (Integer) request.getAttribute("selectedStudentId");
    Student selectedStudent =
        (Student) request.getAttribute("selectedStudent");
    Integer selectedDepartmentId =
        (Integer) request.getAttribute("selectedDepartmentId");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Register Student</title>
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

    <h2>Register Student in Course — تسجيل طالب في كورس</h2>
    <p class="page-header">
        1) اختر القسم من القائمة
        ← 2) اختر الطالب من طلاب هذا القسم
        ← 3) اختر الكورس الجديد من كورسات هذا القسم فقط.
        الكورسات التي أخذها الطالب من قبل لا تظهر.
    </p>
    <% if (request.getAttribute("error") != null) { %>
        <p class="alert alert-danger"><%= HtmlUtil.esc((String) request.getAttribute("error")) %></p>
    <% } %>

    <h3>1) Department — اختر القسم</h3>
    <form action="${pageContext.request.contextPath}/admin/enrollments" method="get">
        <input type="hidden" name="action" value="register">
        <table>
            <thead><tr><th></th><th>Department — القسم</th></tr></thead>
            <tbody>
            <% if (departments != null) { for (Department dept : departments) { %>
            <tr>
                <td><input type="radio" name="departmentId"
                    value="<%= dept.getDepartmentId() %>"
                    <%= selectedDepartmentId != null && selectedDepartmentId == dept.getDepartmentId() ? "checked" : "" %>
                    onchange="this.form.submit()"></td>
                <td><%= HtmlUtil.esc(dept.getDepartmentName()) %></td>
            </tr>
            <% } } %>
            </tbody>
        </table>
        <% if (departments == null || departments.isEmpty()) { %>
            <p class="alert alert-warning">No departments yet — لا توجد أقسام بعد.</p>
        <% } %>
    </form>

    <% if (selectedDepartmentId != null) { %>
    <h3>2) Students — طلاب هذا القسم</h3>
    <form action="${pageContext.request.contextPath}/admin/enrollments" method="get">
        <input type="hidden" name="action" value="register">
        <input type="hidden" name="departmentId" value="<%= selectedDepartmentId %>">
        <table>
            <thead><tr><th></th><th>Student</th><th>ID</th>
            <th>Department — القسم المرتبط</th><th>Level</th></tr></thead>
            <tbody>
            <% if (students != null) { for (Student student : students) { %>
            <tr>
                <td><input type="radio" name="studentId"
                    value="<%= student.getStudentId() %>"
                    <%= selectedStudentId != null && selectedStudentId == student.getStudentId() ? "checked" : "" %>
                    onchange="this.form.submit()"></td>
                <td><%= HtmlUtil.esc(student.getFullName()) %></td>
                <td><%= student.getStudentId() %></td>
                <td><%= student.getDepartment() == null ? "—" : HtmlUtil.esc(student.getDepartment().getDepartmentName()) %></td>
                <td><%= HtmlUtil.esc(student.getAcademicLevel()) %></td>
            </tr>
            <% } } %>
            </tbody>
        </table>
        <% if (students == null || students.isEmpty()) { %>
            <p class="alert alert-warning">لا يوجد طلاب مرتبطون بهذا القسم بعد.</p>
        <% } %>
    </form>
    <% } else { %>
    <p>اختر قسمًا من القائمة أولًا لتظهر أسماء طلابه.</p>
    <% } %>

    <% if (selectedStudent != null) { %>
    <h3>3) New Course(s) — الكورس الجديد</h3>
    <p>الطالب: <strong><%= HtmlUtil.esc(selectedStudent.getFullName()) %></strong></p>
    <form action="${pageContext.request.contextPath}/admin/enrollments" method="post">
        <input type="hidden" name="action" value="register">
        <input type="hidden" name="studentId" value="<%= selectedStudentId %>">
        <input type="hidden" name="departmentId" value="<%= selectedDepartmentId %>">
        <table>
            <thead><tr><th></th><th>Course</th><th>Code</th>
            <th>Department</th><th>Teacher</th><th>Hours</th></tr></thead>
            <tbody>
            <% if (courses != null) { for (Course course : courses) { %>
            <tr>
                <td><input type="checkbox" name="courseIds"
                    value="<%= course.getCourseId() %>"></td>
                <td><%= HtmlUtil.esc(course.getCourseName()) %></td>
                <td><%= HtmlUtil.esc(course.getCourseCode()) %></td>
                <td><%= course.getDepartment() == null ? "—" : HtmlUtil.esc(course.getDepartment().getDepartmentName()) %></td>
                <td><%= course.getTeacher() == null ? "No teacher assigned" : HtmlUtil.esc(course.getTeacher().getFullName()) %></td>
                <td><%= course.getCreditHours() %></td>
            </tr>
            <% } } %>
            </tbody>
        </table>
        <% if (courses == null || courses.isEmpty()) { %>
            <p class="alert alert-warning">
                لا توجد كورسات جديدة لهذا الطالب في هذا القسم
                (إما أخذها كلها أو القسم بلا كورسات).
            </p>
        <% } %>
        <br>
        <label>Academic Year:</label>
        <input type="text" name="academicYear" placeholder="2026-2027" required>
        <br><br>
        <label>Enrollment Status:</label>
        <select name="enrollmentStatus" required>
            <option value="Registered" selected>Registered</option>
            <option value="Active">Active</option>
            <option value="Completed">Completed</option>
            <option value="Withdrawn">Withdrawn</option>
        </select>
        <br><br>
        <button class="btn" type="submit">Register Student — تسجيل</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/enrollments">Cancel</a>
    </form>
    <% } %>
    </div>
</body>
</html>
