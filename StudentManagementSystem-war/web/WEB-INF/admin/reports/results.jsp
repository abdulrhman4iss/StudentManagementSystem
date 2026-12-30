<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%-- شرح الصفحة | Page explanation: reports/results - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>

<% String q = request.getAttribute("q") == null ? "" : request.getAttribute("q").toString(); %>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="com.studentmanagement.entities.Student"%>
<%@page import="com.studentmanagement.entities.Enrollment"%>
<%@page import="com.studentmanagement.entities.Grade"%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    Student student =
        (Student) request.getAttribute("student");

    List<Grade> grades =
        (List<Grade>) request.getAttribute("grades");
    int totalCreditHours = 0;
    if (grades != null) {
        for (Grade gr : grades) {
            if (gr.getScore() != null && gr.getEnrollment() != null
                    && gr.getEnrollment().getCourse() != null
                    && gr.getEnrollment().getCourse().getCreditHours() > 0) {
                totalCreditHours +=
                    gr.getEnrollment().getCourse().getCreditHours();
            }
        }
    }

    // GPA and average are computed by the servlet (GradeServiceBean)
    // and are never null. The page only displays them.
    double gpa =
        request.getAttribute("gpa") == null
        ? 0
        : ((Number) request.getAttribute("gpa")).doubleValue();

    double average =
        request.getAttribute("average") == null
        ? 0
        : ((Number) request.getAttribute("average")).doubleValue();

    // enrollments grouped by term: term label -> enrollments
    Map<String, List<Enrollment>> enrollmentsByTerm =
        (Map<String, List<Enrollment>>)
            request.getAttribute("enrollmentsByTerm");

    List<String> terms =
        (List<String>) request.getAttribute("terms");

    // term label -> { term GPA, term average, graded courses }
    Map<String, double[]> termSummaries =
        (Map<String, double[]>)
            request.getAttribute("termSummaries");

    Map<Integer, Grade> gradesByEnrollment =
        (Map<Integer, Grade>)
            request.getAttribute("gradesByEnrollment");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Student Result</title>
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

<% String flashMessage = com.studentmanagement.controllers.FlashHelper.takeMessage(request); if (flashMessage != null) { %>
    <p class="alert alert-success"><%= HtmlUtil.esc(flashMessage) %></p>
<% } String flashError = com.studentmanagement.controllers.FlashHelper.takeError(request); if (flashError != null) { %>
    <p class="alert alert-danger"><%= HtmlUtil.esc(flashError) %></p>
<% } %>

    <div class="no-print">
        <button class="btn" onclick="window.print()">&#128424; Print Report / طباعة التقرير</button>
    </div>

    <h2>Student Result</h2>
    <div class="no-print">
    <div class="card">
        <h3>Search / بحث</h3>
        <form method="get"
              action="${pageContext.request.contextPath}/admin/reports"
              class="search-bar">
            <input type="hidden" name="action" value="result">
            <input type="hidden" name="studentId" value="<%= student == null ? "" : student.getStudentId() %>">
            <input type="text" name="q"
                   placeholder="Search by anything: name, ID, email, department, course, teacher, date, score..."
                   value="<%= HtmlUtil.esc(q) %>">
            <button type="submit" class="btn">Search</button>
            <% if (!q.isEmpty()) { %>
                <a href="${pageContext.request.contextPath}/admin/reports?action=result&studentId=<%= student == null ? "" : student.getStudentId() %>"
                   class="btn btn-secondary">Show All</a>
            <% } %>
        </form>
    </div>
    </div>


    <% if (student != null) { %>

        <div class="card details-list">

            <h3>Student Information</h3>

            <p>
                <strong>Student ID:</strong>
                <%= student.getStudentId() %>
            </p>

            <p>
                <strong>Student Name:</strong>
                <%= HtmlUtil.esc(student.getFullName()) %>
            </p>

            <p>
                <strong>Email:</strong>
                <%= HtmlUtil.esc(student.getEmail()) %>
            </p>

            <p>
                <strong>Department:</strong>
                <%= student.getDepartment() == null ? "—" : HtmlUtil.esc(student.getDepartment().getDepartmentName()) %>
            </p>

        </div>

        <div class="stats">

            <div class="stat">
                <strong>GPA</strong>
                <div class="gpa">
                    <%= String.format(java.util.Locale.US, "%.2f", gpa) %>
                    <div>Weighted by <%= totalCreditHours %> credit hours</div>
                </div>
                <small>Out of 4.00</small>
            </div>

            <div class="stat">
                <strong>Average Score</strong>
                <h2>
                    <%= String.format(java.util.Locale.US, "%.2f", average) %>%
                </h2>
            </div>

            <div class="stat">
                <strong>Total Graded Courses</strong>
                <h2>
                    <%= grades == null ? 0 : grades.size() %>
                </h2>
            </div>

        </div>

        <% if (terms != null && !terms.isEmpty()) {
            for (String term : terms) {

                List<Enrollment> termEnrollments =
                    enrollmentsByTerm.get(term);

                double[] termSummary = termSummaries == null
                    ? null : termSummaries.get(term);

                double termGpa =
                    termSummary == null ? 0 : termSummary[0];
                double termAverage =
                    termSummary == null ? 0 : termSummary[1];
                int termGraded =
                    termSummary == null ? 0 : (int) termSummary[2];
        %>

        <div class="card">

            <h3 class="term-title">
                <%= HtmlUtil.esc(term) %>
                &nbsp;—&nbsp; GPA:
                <%= String.format(java.util.Locale.US, "%.2f", termGpa) %>
                &nbsp;|&nbsp; Average:
                <%= String.format(java.util.Locale.US, "%.2f", termAverage) %>%
                &nbsp;|&nbsp; Graded: <%= termGraded %>
            </h3>

            <div class="table-card">
            <table border="1" cellpadding="10">

                <tr>
                    <th>Course</th>
                    <th>Course Code</th>
                    <th>Teacher</th>
                    <th>Credit Hours</th>
                    <th>Score</th>
                    <th>Letter Grade</th>
                    <th>Grade Points</th>
                </tr>

                <% for (Enrollment enrollment : termEnrollments) {

                    Grade grade = gradesByEnrollment == null
                        ? null
                        : gradesByEnrollment.get(
                            enrollment.getEnrollmentId());
                %>

                <tr>
                    <td>
                        <%= enrollment.getCourse() == null ? "—" : HtmlUtil.esc(enrollment.getCourse().getCourseName()) %>
                    </td>
                    <td>
                        <%= enrollment.getCourse() == null ? "—" : HtmlUtil.esc(enrollment.getCourse().getCourseCode()) %>
                    </td>
                    <td>
                        <%= enrollment.getCourse().getTeacher() == null ? "" : HtmlUtil.esc(enrollment.getCourse().getTeacher().getFullName()) %>
                    </td>
                    <td>
                        <%= enrollment.getCourse().getCreditHours() %>
                    </td>
                    <td>
                        <%= grade == null || grade.getScore() == null
                            ? "Not Graded"
                            : grade.getScore() %>
                    </td>
                    <td>
                        <%= grade == null || grade.getLetterGrade() == null ? "-" : HtmlUtil.esc(grade.getLetterGrade()) %>
                    </td>
                    <td>
                        <%= grade == null || grade.getGradePoints() == null
                            ? "-"
                            : grade.getGradePoints() %>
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
                This student has no registered courses yet.
            </p>
        </div>

        <% } %>

    <% } %>

    <br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/reports?action=gpa">
        Back to GPA Reports
    </a>

    </div>

</body>
</html>
