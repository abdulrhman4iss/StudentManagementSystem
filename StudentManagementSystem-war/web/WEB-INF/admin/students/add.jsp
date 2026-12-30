<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="com.studentmanagement.entities.Department"%>
<%@page import="com.studentmanagement.entities.Course"%>
<%@page import="com.studentmanagement.services.CourseServiceBean"%>
<%-- شرح الصفحة | Page explanation: students/add - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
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
    <title>Add Student</title>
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

    <h1>Add New Student</h1>

    <p class="page-header">
        Add the student, his department and the courses he needs
        in one place. The student and his enrollments are saved
        together (enrollment date = today, status = Registered).
    </p>

    <% if (request.getAttribute("error") != null) { %>
        <p class="alert alert-danger">
            <%= HtmlUtil.esc((String) request.getAttribute("error")) %>
        </p>
    <% } %>

    <form action="${pageContext.request.contextPath}/admin/students"
          method="post">

        <input type="hidden" name="action" value="add">

        <div class="form-card">
            <h3>Student Details</h3>

            <label>Full Name:</label>
            <input type="text" name="fullName" required>
            <br><br>

            <label>Email:</label>
            <input type="email" name="email" required>
            <br><br>

            <label>Phone:</label>
            <input type="tel" name="phone" maxlength="9" pattern="[0-9]{7,9}" inputmode="numeric" title="Digits only, maximum 9 digits — أرقام فقط، لا يتعدى 9 أرقام" placeholder="Maximum 9 digits">
            <br><br>

            <label>Address:</label>
            <input type="text" name="address">
            <br><br>

            <label>Academic Level:</label>
            <input type="text" name="academicLevel">
            <br><br>

            <label>Department:</label>

            <%
                List<Department> deptCheck =
                    (List<Department>) request.getAttribute("departments");
                if (deptCheck == null || deptCheck.isEmpty()) {
            %>
            <div class="alert warning">⚠️ لا يوجد أي قسم بعد — أضف قسمًا أولاً من <a href="${pageContext.request.contextPath}/admin/departments?action=add">صفحة الأقسام</a> ثم ارجع إلى هنا.</div>
            <%
                }
            %>

            <select name="departmentId" id="departmentSelect" required>
                <option value="">-- Select Department --</option>

                <%
                    List<Department> departments =
                        (List<Department>) request.getAttribute("departments");

                    if (departments != null) {
                        for (Department department : departments) {
                %>

                    <option value="<%= department.getDepartmentId() %>">
                        <%= HtmlUtil.esc(department.getDepartmentName()) %>
                    </option>

                <%
                        }
                    }
                %>
            </select>
        </div>

        <br>

        <div class="form-card">
            <h3>Courses the Student Needs</h3>

            <p>
                Pick the department above and only its courses
                appear here, grouped by level. Tick every course
                this student will take.
                <br>
                اختر القسم في الأعلى وستظهر مواده فقط هنا،
                مرتبة حسب المستوى، ثم حدّد المواد التي
                سيأخذها الطالب.
            </p>

            <label>Academic Year:</label>
            <input type="text"
                   name="academicYear"
                   placeholder="2026-2027">
            <br><br>


            <%
                // Courses are grouped by DEPARTMENT, then by
                // LEVEL: picking a department shows only its
                // courses (مواد القسم) below. The server checks
                // the same rule again on save.
                List<Course> courses =
                    (List<Course>) request.getAttribute("courses");
                List<Department> allDepartments =
                    (List<Department>) request.getAttribute("departments");
                int[] levelOrder = {1, 2, 3, 4, 0};
            %>

            <p class="empty-state" id="pickDepartmentHint">
                Select the department first — its courses will
                appear here, grouped by level.
                <br>
                اختر القسم أولاً — ستظهر مواده هنا مرتبة
                حسب المستوى.
            </p>

            <%
                if (allDepartments != null) {
                    for (Department dept : allDepartments) {

                        boolean deptHasCourses = false;
                        if (courses != null) {
                            for (Course c : courses) {
                                if (c.getDepartment() != null
                                        && c.getDepartment()
                                               .getDepartmentId()
                                           == dept.getDepartmentId()) {
                                    deptHasCourses = true;
                                    break;
                                }
                            }
                        }
            %>
            <div class="dept-courses"
                 data-department-id="<%= dept.getDepartmentId() %>"
                 style="display:none;">

                <h4 class="term-title">
                    <%= HtmlUtil.esc(dept.getDepartmentName()) %>
                    — مواد القسم
                </h4>

                <% if (!deptHasCourses) { %>
                <p class="empty-state">
                    No courses in this department yet. Add its
                    courses from Edit Department.
                    <br>
                    لا توجد مواد في هذا القسم بعد — أضف مواده
                    من تعديل القسم.
                </p>
                <% } %>

                <%
                    for (int level : levelOrder) {

                        boolean anyInLevel = false;
                        if (courses != null) {
                            for (Course c : courses) {
                                if (c.getDepartment() != null
                                        && c.getDepartment()
                                               .getDepartmentId()
                                           == dept.getDepartmentId()
                                        && CourseServiceBean.levelOf(
                                               c.getCourseName())
                                           == level) {
                                    anyInLevel = true;
                                    break;
                                }
                            }
                        }
                        if (!anyInLevel) {
                            continue;
                        }
                %>
                <h4 class="term-title">
                    <%= CourseServiceBean.levelLabel(level) %>
                </h4>

                <%
                        for (Course course : courses) {
                            if (course.getDepartment() == null
                                    || course.getDepartment()
                                           .getDepartmentId()
                                       != dept.getDepartmentId()
                                    || CourseServiceBean.levelOf(
                                           course.getCourseName())
                                       != level) {
                                continue;
                            }
                %>
                <label class="check-list">
                    <input type="checkbox"
                           name="courseId"
                           value="<%= course.getCourseId() %>">
                    <strong>
                        <%= HtmlUtil.esc(CourseServiceBean.baseName(course.getCourseName())) %>
                        (<%= HtmlUtil.esc(course.getCourseCode()) %>)
                    </strong>
                    — <%= course.getCreditHours() %> credit hours
                    <br>
                    <small>
                        Teacher:
                        <%= course.getTeacher() == null ? "No teacher assigned — fix the course first" : HtmlUtil.esc(course.getTeacher().getFullName()) %>
                    </small>
                </label>
                <%
                        }
                    }
                %>
            </div>
            <%
                    }
                }
            %>

            <script>
            (function () {
                var select =
                    document.getElementById('departmentSelect');
                var hint =
                    document.getElementById('pickDepartmentHint');
                var groups =
                    document.querySelectorAll('.dept-courses');
                if (!select) { return; }

                function refresh() {
                    var chosen = select.value;
                    if (hint) {
                        hint.style.display = chosen ? 'none' : '';
                    }
                    groups.forEach(function (group) {
                        var show =
                            group.getAttribute('data-department-id')
                                === chosen;
                        group.style.display = show ? '' : 'none';
                        if (!show) {
                            group.querySelectorAll(
                                'input[type="checkbox"]'
                            ).forEach(function (box) {
                                box.checked = false;
                            });
                        }
                    });
                }

                select.addEventListener('change', refresh);
                refresh();
            })();
            </script>
        </div>

        <br>

        <button class="btn" type="submit">Save Student</button>

    </form>

    <br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/students">
        Back to Students
    </a>

    </div>

</body>
</html>
