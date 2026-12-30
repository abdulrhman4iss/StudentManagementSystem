<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="com.studentmanagement.entities.Student"%>
<%@page import="com.studentmanagement.entities.Enrollment"%>
<%@page import="com.studentmanagement.entities.Grade"%>
<%-- شرح الصفحة | Page explanation: grades/student - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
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

    if (student == null) {
        response.sendRedirect(
            request.getContextPath() + "/employee/grades");
        return;
    }

    List<Enrollment> enrollments =
        (List<Enrollment>) request.getAttribute("enrollments");

    Map<String, List<Enrollment>> enrollmentsByTerm =
        (Map<String, List<Enrollment>>)
            request.getAttribute("enrollmentsByTerm");

    List<String> terms =
        (List<String>) request.getAttribute("terms");

    Map<Integer, Grade> gradesByEnrollment =
        (Map<Integer, Grade>)
            request.getAttribute("gradesByEnrollment");

    double averageScore =
        request.getAttribute("averageScore") == null
        ? 0
        : ((Number) request.getAttribute("averageScore")).doubleValue();

    double gpa =
        request.getAttribute("gpa") == null
        ? 0
        : ((Number) request.getAttribute("gpa")).doubleValue();

    int gradedCount = 0;

    if (enrollments != null && gradesByEnrollment != null) {
        for (Enrollment enrollment : enrollments) {
            if (gradesByEnrollment.containsKey(
                    enrollment.getEnrollmentId())) {
                gradedCount++;
            }
        }
    }

    int totalCourses =
        enrollments == null ? 0 : enrollments.size();
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Student Grades - Details</title>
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

    <h2>Student Grades | درجات الطالب</h2>

    <div class="card">
        <h3>Student Information | بيانات الطالب</h3>
        <p><strong>Student ID:</strong> <%= student.getStudentId() %></p>
        <p><strong>Full Name:</strong> <%= HtmlUtil.esc(student.getFullName()) %></p>
        <p><strong>Email:</strong> <%= HtmlUtil.esc(student.getEmail()) %></p>
        <p><strong>Academic Level:</strong> <%= HtmlUtil.esc(student.getAcademicLevel()) %></p>
        <p><strong>Department:</strong>
            <%= student.getDepartment() == null ? "Not Assigned" : HtmlUtil.esc(student.getDepartment().getDepartmentName()) %>
        </p>
    </div>

    <a class="btn" href="${pageContext.request.contextPath}/employee/grades?action=add&studentId=<%= student.getStudentId() %>">
        Add or Update All Grades | إضافة / تحديث كل الدرجات
    </a>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/grades">
        Back to Students | رجوع للطلاب
    </a>

    <br><br>

    <% if (terms != null && !terms.isEmpty()) {
        for (String term : terms) {
            List<Enrollment> termEnrollments =
                enrollmentsByTerm.get(term);
    %>

    <div class="card">
    <h3 class="term-title"><%= HtmlUtil.esc(term) %></h3>

    <div class="table-card">
    <table>
        <tr>
            <th>Course</th>
            <th>Course Code</th>
            <th>Teacher</th>
            <th>Credit Hours</th>
            <th>Score</th>
            <th>Letter Grade</th>
            <th>Grade Points</th>
            <th>Action</th>
        </tr>

        <% for (Enrollment enrollment : termEnrollments) {
            Grade grade = gradesByEnrollment == null
                ? null
                : gradesByEnrollment.get(enrollment.getEnrollmentId());
        %>

        <tr>
            <td><%= enrollment.getCourse() == null ? "—" : HtmlUtil.esc(enrollment.getCourse().getCourseName()) %></td>
            <td><%= enrollment.getCourse() == null ? "—" : HtmlUtil.esc(enrollment.getCourse().getCourseCode()) %></td>
            <td><%= enrollment.getCourse() == null || enrollment.getCourse().getTeacher() == null ? "—" : HtmlUtil.esc(enrollment.getCourse().getTeacher().getFullName()) %></td>
            <td><%= enrollment.getCourse() == null ? "—" : enrollment.getCourse().getCreditHours() %></td>
            <td><%= grade == null || grade.getScore() == null ? "Not Graded" : grade.getScore() %></td>
            <td><%= grade == null || grade.getLetterGrade() == null ? "-" : HtmlUtil.esc(grade.getLetterGrade()) %></td>
            <td><%= grade == null || grade.getGradePoints() == null ? "-" : grade.getGradePoints() %></td>
            <td>
                <% if (grade != null) { %>
                    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/grades?action=edit&id=<%= grade.getGradeId() %>">
                        Edit Grade
                    </a>
                <% } else { %>
                    <a class="btn" href="${pageContext.request.contextPath}/employee/grades?action=add&studentId=<%= student.getStudentId() %>">
                        Add Grade
                    </a>
                <% } %>
            </td>
        </tr>

        <% } %>
    </table>
    </div>
    </div>

    <%  }
       } else { %>

    <div class="card">
        <p class="empty-state">
            This student has no registered courses yet. |
            هذا الطالب ما عنده مواد مسجلة بعد.
        </p>
    </div>

    <% } %>

    <div class="card">
    <h3>Academic Summary | الملخص الأكاديمي</h3>
    <div class="table-card">
    <table>
        <tr>
            <th>Total Registered Courses</th>
            <td><%= totalCourses %></td>
        </tr>
        <tr>
            <th>Courses with Grades</th>
            <td><%= gradedCount %></td>
        </tr>
        <tr>
            <th>Average Score</th>
            <td><%= String.format(java.util.Locale.US, "%.2f", averageScore) %> / 100</td>
        </tr>
        <tr>
            <th>GPA</th>
            <td><%= String.format(java.util.Locale.US, "%.2f", gpa) %> / 4.00</td>
        </tr>
    </table>
    </div>
    </div>

    </div>

</body>
</html>
