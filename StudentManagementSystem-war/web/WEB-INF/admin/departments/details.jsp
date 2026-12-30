<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="java.util.List"%>
<%@page import="com.studentmanagement.entities.Department"%>
<%@page import="com.studentmanagement.entities.Student"%>
<%@page import="com.studentmanagement.entities.Teacher"%>
<%-- شرح الصفحة | Page explanation: departments/details - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
<%
    if (session.getAttribute("role") == null ||
        !"Admin".equalsIgnoreCase(session.getAttribute("role").toString())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%
    Department department =
        (Department) request.getAttribute("department");
    List<Student> students =
        (List<Student>) request.getAttribute("students");
    List<Teacher> teachers =
        (List<Teacher>) request.getAttribute("teachers");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Department Details</title>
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

    <h2>Department Details</h2>

    <div class="card">
        <p><strong>ID:</strong> <%= department.getDepartmentId() %></p>
        <p><strong>Name:</strong> <%= HtmlUtil.esc(department.getDepartmentName()) %></p>
        <p><strong>Description:</strong> <%= HtmlUtil.esc(department.getDescription()) %></p>
    </div>

    <h3>Students in this Department (<%= students == null ? 0 : students.size() %>)</h3>

    <div class="table-card">
    <table border="1" cellpadding="10">
        <tr>
            <th>ID</th>
            <th>Student Name</th>
            <th>Email</th>
            <th>Academic Level</th>
            <th>Actions</th>
        </tr>
        <%
            if (students != null && !students.isEmpty()) {
                for (Student student : students) {
        %>
        <tr>
            <td><%= student.getStudentId() %></td>
            <td><%= HtmlUtil.esc(student.getFullName()) %></td>
            <td><%= HtmlUtil.esc(student.getEmail()) %></td>
            <td><%= HtmlUtil.esc(student.getAcademicLevel()) %></td>
            <td>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/students?action=details&id=<%= student.getStudentId() %>">
                    Details
                </a>
            </td>
        </tr>
        <%
                }
            } else {
        %>
        <tr>
            <td colspan="5" class="empty-state">No Students in this Department</td>
        </tr>
        <%
            }
        %>
    </table>
    </div>

    <h3>Teachers in this Department (<%= teachers == null ? 0 : teachers.size() %>)</h3>

    <div class="table-card">
    <table border="1" cellpadding="10">
        <tr>
            <th>ID</th>
            <th>Teacher Name</th>
            <th>Email</th>
            <th>Phone</th>
        </tr>
        <%
            if (teachers != null && !teachers.isEmpty()) {
                for (Teacher teacher : teachers) {
        %>
        <tr>
            <td><%= teacher.getTeacherId() %></td>
            <td><%= HtmlUtil.esc(teacher.getFullName()) %></td>
            <td><%= HtmlUtil.esc(teacher.getEmail()) %></td>
            <td><%= HtmlUtil.esc(teacher.getPhone()) %></td>
        </tr>
        <%
                }
            } else {
        %>
        <tr>
            <td colspan="4" class="empty-state">No Teachers in this Department</td>
        </tr>
        <%
            }
        %>
    </table>
    </div>


<%--
    Courses of one department (مواد القسم), grouped by level:
    Level One, Two, Three, Four, then No Level. Used by the
    admin/employee department details pages and the admin
    Edit Department page.

    Expects request attribute:
      courses   List<Course> of the department
    Optional request attribute:
      courseDeleteDepartmentId   when set (Edit Department),
      each course gets a Delete button posting
      action=deleteCourse to /admin/departments
--%>
<%@page import="com.studentmanagement.entities.Course"%>
<%@page import="com.studentmanagement.services.CourseServiceBean"%>
<%
    List<Course> deptCourses =
        (List<Course>) request.getAttribute("courses");
    Object deleteDeptId =
        request.getAttribute("courseDeleteDepartmentId");
    int[] levelOrder = {1, 2, 3, 4, 0};
%>

<h3>Department Courses — مواد القسم
    (<%= deptCourses == null ? 0 : deptCourses.size() %>)</h3>

<%
    if (deptCourses == null || deptCourses.isEmpty()) {
%>
<div class="table-card">
    <p class="empty-state">
        No courses in this department yet.
        — لا توجد مواد في هذا القسم بعد.
    </p>
</div>
<%
    } else {
        for (int level : levelOrder) {

            boolean anyInLevel = false;
            for (Course c : deptCourses) {
                if (CourseServiceBean.levelOf(c.getCourseName())
                        == level) {
                    anyInLevel = true;
                    break;
                }
            }
            if (!anyInLevel) {
                continue;
            }
%>
<h4 class="term-title">
    <%= CourseServiceBean.levelLabel(level) %>
</h4>

<div class="table-card">
<table border="1" cellpadding="10">
    <tr>
        <th>Course — المادة</th>
        <th>Code — الرمز</th>
        <th>Credit Hours — الساعات</th>
        <th>Teacher — الأستاذ</th>
        <% if (deleteDeptId != null) { %>
        <th>Actions</th>
        <% } %>
    </tr>
    <%
        for (Course course : deptCourses) {
            if (CourseServiceBean.levelOf(course.getCourseName())
                    != level) {
                continue;
            }
    %>
    <tr>
        <td><%= HtmlUtil.esc(
            CourseServiceBean.baseName(course.getCourseName())) %></td>
        <td><%= HtmlUtil.esc(course.getCourseCode()) %></td>
        <td><%= course.getCreditHours() %></td>
        <td><%= course.getTeacher() == null
            ? "—"
            : HtmlUtil.esc(course.getTeacher().getFullName()) %></td>
        <% if (deleteDeptId != null) { %>
        <td>
            <form action="${pageContext.request.contextPath}/admin/departments"
                  method="post"
                  onsubmit="return confirm('Delete this course? — حذف هذه المادة؟');">
                <input type="hidden" name="action"
                       value="deleteCourse">
                <input type="hidden" name="departmentId"
                       value="<%= deleteDeptId %>">
                <input type="hidden" name="courseId"
                       value="<%= course.getCourseId() %>">
                <button class="btn btn-danger" type="submit">
                    Delete
                </button>
            </form>
        </td>
        <% } %>
    </tr>
    <%
        }
    %>
</table>
</div>
<%
        }
    }
%>

    <br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/departments">
        Back to Departments
    </a>

    </div>

</body>
</html>
