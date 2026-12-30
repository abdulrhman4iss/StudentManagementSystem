<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="com.studentmanagement.entities.Student"%>
<%@page import="com.studentmanagement.entities.Enrollment"%>
<%@page import="com.studentmanagement.entities.Grade"%>
<%-- شرح الصفحة | Page explanation: grades/add - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    List<Student> students =
        (List<Student>) request.getAttribute("students");

    List<Enrollment> enrollments =
        (List<Enrollment>) request.getAttribute("enrollments");

    Map<Integer, Grade> gradesByEnrollment =
        (Map<Integer, Grade>) request.getAttribute("gradesByEnrollment");

    Integer selectedStudentId =
        (Integer) request.getAttribute("selectedStudentId");

    String errorMessage =
        (String) request.getAttribute("errorMessage");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Add Student Grades</title>

    <script>
        function calculateGrade(input) {

            var enrollmentId = input.dataset.enrollment;
            var letter = document.getElementById("letterGrade_" + enrollmentId);
            var points = document.getElementById("gradePoints_" + enrollmentId);

            if (input.value.trim() === "") {
                letter.value = "";
                points.value = "";
                return;
            }

            var score = parseFloat(input.value);

            if (isNaN(score) || score < 0 || score > 100) {
                letter.value = "";
                points.value = "";
                return;
            }

            if (score >= 90) {
                letter.value = "A";
                points.value = "4.00";
            } else if (score >= 85) {
                letter.value = "A-";
                points.value = "3.70";
            } else if (score >= 80) {
                letter.value = "B+";
                points.value = "3.30";
            } else if (score >= 75) {
                letter.value = "B";
                points.value = "3.00";
            } else if (score >= 70) {
                letter.value = "B-";
                points.value = "2.70";
            } else if (score >= 65) {
                letter.value = "C+";
                points.value = "2.30";
            } else if (score >= 60) {
                letter.value = "C";
                points.value = "2.00";
            } else if (score >= 50) {
                letter.value = "D";
                points.value = "1.00";
            } else {
                letter.value = "F";
                points.value = "0.00";
            }
        }
    </script>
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


    <h2>Add Student Grades</h2>

    <% if (errorMessage != null) { %>
        <p style="color:red;">
            <%= HtmlUtil.esc(errorMessage) %>
        </p>
    <% } %>

    <form action="${pageContext.request.contextPath}/admin/grades"
          method="get">

        <input type="hidden" name="action" value="add">

        <label>Select Department:</label>
        <select id="departmentFilter" onchange="filterGradeStudents()"><option value="">All Departments</option><% java.util.List<com.studentmanagement.entities.Department> gradeDepts=(java.util.List<com.studentmanagement.entities.Department>)request.getAttribute("departments"); if(gradeDepts!=null){for(com.studentmanagement.entities.Department d:gradeDepts){%><option value="<%= d.getDepartmentId() %>"><%= HtmlUtil.esc(d.getDepartmentName()) %></option><%}}%></select>
        <div id="studentPicker" style="display:<%= selectedStudentId != null ? "block" : "none" %>"><label>Search Student:</label>
        <input type="text" id="studentSearch" placeholder="Search student name" oninput="filterGradeStudents()">
        <script>
        function filterGradeStudents(){document.getElementById('studentPicker').style.display='block';renderStudentNames();
          var dept=document.getElementById('departmentFilter').value;
          var q=document.getElementById('studentSearch').value.toLowerCase();
          var sel=document.querySelector('select[name="studentId"]');
          for(var i=1;i<sel.options.length;i++){var o=sel.options[i];
            o.style.display=((!dept||o.dataset.department===dept)&&(!q||o.dataset.name.indexOf(q)>-1))?'':'none';}
        }
        (function(){var sel=document.querySelector('select[name="studentId"]');var df=document.getElementById('departmentFilter');})();
        </script>
        <label>Students:</label><div id="studentNameList"></div>
        <script>
        function renderStudentNames(){
          var dept=document.getElementById('departmentFilter').value;
          var q=document.getElementById('studentSearch').value.toLowerCase();
          var sel=document.querySelector('select[name="studentId"]');
          var box=document.getElementById('studentNameList'); box.innerHTML='';
          for(var i=1;i<sel.options.length;i++){var o=sel.options[i];
            if((!dept||o.dataset.department===dept)&&(!q||o.dataset.name.indexOf(q)>-1)){
              var a=document.createElement('a');a.className='btn btn-secondary';a.style.display='block';a.style.margin='6px 0';
              a.textContent=o.textContent.trim();
              a.href=window.location.pathname+'?action=add&studentId='+o.value;
              box.appendChild(a);}}
        }
        </script>
        <label style="display:none">Select Student:</label>

        <select name="studentId" style="display:none"
                onchange="this.form.submit()"
                required>

            <option value="">-- Select Student --</option>

            <% if (students != null) {
                for (Student student : students) { %>

                    <option data-department="<%= student.getDepartment() != null ? student.getDepartment().getDepartmentId() : "" %>" data-name="<%= HtmlUtil.esc(student.getFullName().toLowerCase()) %>" value="<%= student.getStudentId() %>"
                        <%= selectedStudentId != null &&
                             selectedStudentId == student.getStudentId()
                             ? "selected" : "" %>>

                        <%= HtmlUtil.esc(student.getFullName()) %>

                    </option>

            <%  }
               } %>

        </select></div>

    </form>

    <br>

    <% if (selectedStudentId != null) { %>

        <% if (enrollments != null && !enrollments.isEmpty()) { %>

            <form action="${pageContext.request.contextPath}/admin/grades"
                  method="post">

                <input type="hidden" name="action" value="add">

                <input type="hidden"
                       name="studentId"
                       value="<%= selectedStudentId %>">

                <div class="table-card">
    <table border="1" cellpadding="8">

                    <tr>
                        <th>Course</th>
                        <th>Teacher</th>
                        <th>Credit Hours</th>
                        <th>Score</th>
                        <th>Letter Grade</th>
                        <th>Grade Points</th>
                    </tr>

                    <% for (Enrollment enrollment : enrollments) {

                        int enrollmentId = enrollment.getEnrollmentId();

                        Grade existingGrade = gradesByEnrollment == null
                            ? null
                            : gradesByEnrollment.get(enrollmentId);

                        String scoreValue =
                            existingGrade == null ||
                            existingGrade.getScore() == null
                            ? ""
                            : existingGrade.getScore().toString();

                        String letterValue =
                            existingGrade == null ||
                            existingGrade.getLetterGrade() == null
                            ? ""
                            : existingGrade.getLetterGrade();

                        String pointsValue =
                            existingGrade == null ||
                            existingGrade.getGradePoints() == null
                            ? ""
                            : existingGrade.getGradePoints().toString();
                    %>

                        <tr>

                            <td>
                                <%= enrollment.getCourse() == null ? "—" : HtmlUtil.esc(enrollment.getCourse().getCourseName()) %>
                            </td>

                            <td>
                                <%= enrollment.getCourse() == null || enrollment.getCourse().getTeacher() == null ? "—" : HtmlUtil.esc(enrollment.getCourse().getTeacher().getFullName()) %>
                            </td>

                            <td>
                                <%= enrollment.getCourse().getCreditHours() %>
                            </td>

                            <td>
                                <input type="hidden"
                                       name="enrollmentId"
                                       value="<%= enrollmentId %>">

                                <input type="number"
                                       name="score_<%= enrollmentId %>"
                                       data-enrollment="<%= enrollmentId %>"
                                       min="0"
                                       max="100"
                                       step="0.01"
                                       value="<%= scoreValue %>"
                                       oninput="calculateGrade(this)">
                            </td>

                            <td>
                                <input type="text"
                                       id="letterGrade_<%= enrollmentId %>"
                                       name="letterGrade_<%= enrollmentId %>"
                                       value="<%= HtmlUtil.esc(letterValue) %>"
                                       readonly>
                            </td>

                            <td>
                                <input type="text"
                                       id="gradePoints_<%= enrollmentId %>"
                                       name="gradePoints_<%= enrollmentId %>"
                                       value="<%= pointsValue %>"
                                       readonly>
                            </td>

                        </tr>

                    <% } %>

                </table>
    </div>

                <br>

                <button class="btn" type="submit">Save All Grades</button>

            </form>

        <% } else { %>

            <p>This student has no registered courses.</p>

        <% } %>

    <% } %>

    <br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/grades">
        Back to Grades List
    </a>

    </div>

</body>
</html>
