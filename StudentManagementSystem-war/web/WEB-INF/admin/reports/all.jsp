<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="com.studentmanagement.entities.Course"%>
<%@page import="com.studentmanagement.entities.Enrollment"%>
<%@page import="com.studentmanagement.services.ReportServiceBean"%>
<%-- شرح الصفحة | Page explanation: reports/all - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>
<%
    List<ReportServiceBean.StudentRow> studentRows =
        (List<ReportServiceBean.StudentRow>) request.getAttribute("studentRows");
    List<ReportServiceBean.TeacherRow> teacherRows =
        (List<ReportServiceBean.TeacherRow>) request.getAttribute("teacherRows");
    List<Map<String, Object>> courseRows =
        (List<Map<String, Object>>) request.getAttribute("courseRows");
    List<Enrollment> enrollments =
        (List<Enrollment>) request.getAttribute("enrollments");
    String q = (String) request.getAttribute("q");
    if (q == null) q = "";
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Comprehensive Report - Student Management System</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css?v=20261230a">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/notifications-print.css?v=20261230b">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
    <a class="notification-bell" href="${pageContext.request.contextPath}/admin/notifications" title="Grade notifications">&#128276;<% int gradeNotificationCount = com.studentmanagement.services.GradeNotificationMDB.getNotifications().size(); if (gradeNotificationCount > 0) { %><span class="notification-badge"><%= gradeNotificationCount %></span><% } %></a>

    <label class="theme-switch" title="تبديل الوضع الداكن / الفاتح"><input type="checkbox" class="theme-toggle"><span class="theme-knob"></span><span class="theme-label">☀️</span></label>
    <script>(function(){try{var s=localStorage.getItem('sms-theme');var c=document.querySelector('.theme-toggle');if(!c)return;if(s==='light'){c.checked=true;}c.addEventListener('change',function(){try{localStorage.setItem('sms-theme',c.checked?'light':'dark');}catch(e){}});}catch(e){}})();</script>
    <div class="brand"><span class="brand-mark">&gt;_ issa</span></div>
    <div class="container">

    <h2>Comprehensive Academic Report / التقرير الأكاديمي الشامل</h2>

    <div class="no-print">
        <button class="btn" onclick="window.print()">&#128424; Print Report / طباعة التقرير</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/reports">Back to Reports</a>
    </div>

    <div class="card no-print">
        <h3>Search in Report / البحث في التقرير</h3>
        <form method="get"
              action="${pageContext.request.contextPath}/admin/reports"
              class="search-bar">
            <input type="hidden" name="action" value="all">
            <input type="text" name="q"
                   placeholder="Search by anything: student, teacher, department, course, enrollment, GPA, score..."
                   value="<%= HtmlUtil.esc(q) %>">
            <button type="submit" class="btn">Search</button>
            <% if (!q.isEmpty()) { %>
                <a href="${pageContext.request.contextPath}/admin/reports?action=all"
                   class="btn btn-secondary">Show All</a>
            <% } %>
        </form>
    </div>

    <div class="stats">
        <div class="stat-card"><h2><%= request.getAttribute("studentCount") %></h2><p>Students / الطلاب</p></div>
        <div class="stat-card"><h2><%= request.getAttribute("departmentCount") %></h2><p>Departments / الأقسام</p></div>
        <div class="stat-card"><h2><%= request.getAttribute("teacherCount") %></h2><p>Teachers / الأساتذة</p></div>
        <div class="stat-card"><h2><%= request.getAttribute("courseCount") %></h2><p>Courses / المواد</p></div>
        <div class="stat-card"><h2><%= request.getAttribute("enrollmentCount") %></h2><p>Enrollments / التسجيلات</p></div>
        <div class="stat-card"><h2><%= request.getAttribute("gradeCount") %></h2><p>Grades / الدرجات</p></div>
    </div>

    <h3 id="gpa">Student GPA Report / تقرير الطلاب والمعدل</h3>
    <div class="table-card">
    <table border="1" cellpadding="10">
        <tr>
            <th>ID</th><th>Student</th><th>Department</th><th>Level</th>
            <th>GPA</th><th>Average</th><th>Graded</th><th>Highest</th><th>Lowest</th>
        </tr>
        <% if (studentRows == null || studentRows.isEmpty()) { %>
            <tr><td colspan="9" class="empty-state">No Students Found</td></tr>
        <% } else { for (ReportServiceBean.StudentRow row : studentRows) { %>
            <tr>
                <td><%= row.student.getStudentId() %></td>
                <td><%= HtmlUtil.esc(row.student.getFullName()) %></td>
                <td><%= row.student.getDepartment() == null ? "-" : HtmlUtil.esc(row.student.getDepartment().getDepartmentName()) %></td>
                <td><%= HtmlUtil.esc(row.student.getAcademicLevel()) %></td>
                <td><%= String.format("%.2f", row.gpa) %></td>
                <td><%= String.format("%.2f", row.average) %></td>
                <td><%= row.graded %></td>
                <td><%= String.format("%.2f", row.highest) %></td>
                <td><%= String.format("%.2f", row.lowest) %></td>
            </tr>
        <% } } %>
    </table>
    </div>

    <h3 id="teachers">Teacher Report / تقرير الأساتذة</h3>
    <div class="table-card">
    <table border="1" cellpadding="10">
        <tr>
            <th>ID</th><th>Teacher</th><th>Email</th><th>Department</th>
            <th>Courses</th><th>Enrolled</th><th>Graded</th><th>Average</th>
        </tr>
        <% if (teacherRows == null || teacherRows.isEmpty()) { %>
            <tr><td colspan="8" class="empty-state">No Teachers Found</td></tr>
        <% } else { for (ReportServiceBean.TeacherRow row : teacherRows) { %>
            <tr>
                <td><%= row.teacher.getTeacherId() %></td>
                <td><%= HtmlUtil.esc(row.teacher.getFullName()) %></td>
                <td><%= HtmlUtil.esc(row.teacher.getEmail()) %></td>
                <td><%= row.teacher.getDepartment() == null ? "-" : HtmlUtil.esc(row.teacher.getDepartment().getDepartmentName()) %></td>
                <td><%= row.courses %></td>
                <td><%= row.enrolled %></td>
                <td><%= row.graded %></td>
                <td><%= String.format("%.2f", row.average) %></td>
            </tr>
        <% } } %>
    </table>
    </div>

    <h3 id="courses">Course Report / تقرير المواد</h3>
    <div class="table-card">
    <table border="1" cellpadding="10">
        <tr>
            <th>Code</th><th>Course</th><th>Department</th><th>Teacher</th>
            <th>Hours</th><th>Enrolled</th><th>Graded</th><th>Average</th>
        </tr>
        <% if (courseRows == null || courseRows.isEmpty()) { %>
            <tr><td colspan="8" class="empty-state">No Courses Found</td></tr>
        <% } else { for (Map<String, Object> row : courseRows) {
               Course course = (Course) row.get("course"); %>
            <tr>
                <td><%= HtmlUtil.esc(course.getCourseCode()) %></td>
                <td><%= HtmlUtil.esc(course.getCourseName()) %></td>
                <td><%= course.getDepartment() == null ? "-" : HtmlUtil.esc(course.getDepartment().getDepartmentName()) %></td>
                <td><%= course.getTeacher() == null ? "-" : HtmlUtil.esc(course.getTeacher().getFullName()) %></td>
                <td><%= course.getCreditHours() %></td>
                <td><%= row.get("enrolled") %></td>
                <td><%= row.get("graded") %></td>
                <td><%= String.format("%.2f", ((Number) row.get("average")).doubleValue()) %></td>
            </tr>
        <% } } %>
    </table>
    </div>

    <h3 id="enrollments">Enrollment Report / تقرير التسجيلات</h3>
    <div class="table-card">
    <table border="1" cellpadding="10">
        <tr>
            <th>ID</th><th>Student</th><th>Course</th><th>Teacher</th>
            <th>Academic Year</th><th>Status</th><th>Hours</th><th>Score</th><th>Letter</th><th>Points</th>
        </tr>
        <% if (enrollments == null || enrollments.isEmpty()) { %>
            <tr><td colspan="10" class="empty-state">No Enrollments Found</td></tr>
        <% } else { for (Enrollment enrollment : enrollments) { %>
            <tr>
                <td><%= enrollment.getEnrollmentId() %></td>
                <td><%= enrollment.getStudent() == null ? "-" : HtmlUtil.esc(enrollment.getStudent().getFullName()) %></td>
                <td><%= enrollment.getCourse() == null ? "-" : HtmlUtil.esc(enrollment.getCourse().getCourseName()) %></td>
                <td><%= enrollment.getCourse() == null || enrollment.getCourse().getTeacher() == null ? "-" : HtmlUtil.esc(enrollment.getCourse().getTeacher().getFullName()) %></td>
                <td><%= HtmlUtil.esc(enrollment.getAcademicYear()) %></td>
                <td><%= HtmlUtil.esc(enrollment.getEnrollmentStatus()) %></td>
                <td><%= enrollment.getCourse() == null ? "-" : enrollment.getCourse().getCreditHours() %></td>
                <td><%= enrollment.getGrade() == null || enrollment.getGrade().getScore() == null ? "-" : enrollment.getGrade().getScore() %></td>
                <td><%= enrollment.getGrade() == null ? "-" : HtmlUtil.esc(enrollment.getGrade().getLetterGrade()) %></td>
                <td><%= enrollment.getGrade() == null || enrollment.getGrade().getGradePoints() == null ? "-" : enrollment.getGrade().getGradePoints() %></td>
            </tr>
        <% } } %>
    </table>
    </div>

    <br>
    <div class="no-print">
        <button class="btn" onclick="window.print()">&#128424; Print Report / طباعة التقرير</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/reports">Back to Reports</a>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/dashboard">Back to Dashboard</a>
    </div>

    </div>
</body>
</html>
