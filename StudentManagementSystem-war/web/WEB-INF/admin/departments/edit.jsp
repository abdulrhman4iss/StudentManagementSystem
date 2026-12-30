<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%@page import="com.studentmanagement.entities.Department"%>
<%-- شرح الصفحة | Page explanation: departments/edit - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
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
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Edit Department</title>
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


    <h1>Edit Department</h1>

    <% if (request.getAttribute("error") != null) { %>
        <p class="alert alert-danger">
            <%= HtmlUtil.esc((String) request.getAttribute("error")) %>
        </p>
    <% } %>

    <form action="${pageContext.request.contextPath}/admin/departments"
          method="post">

        <input type="hidden" name="action" value="update">

        <input type="hidden" name="departmentId"
               value="<%= department.getDepartmentId() %>">

        <div class="form-card">
            <h3>Department Details</h3>

            <label>Department Name:</label>

            <input type="text"
                   name="departmentName"
                   value="<%= HtmlUtil.esc(department.getDepartmentName()) %>"
                   required>

            <br><br>

            <label>Description:</label>

            <textarea name="description"><%= HtmlUtil.esc(department.getDescription()) %></textarea>
        </div>

        <br>

        <h3>Add New Courses — إضافة مواد جديدة</h3>


<%--
    Dynamic course-rows editor for the department forms
    (Add Department / Edit Department): a department owns its
    courses (مواد القسم), each row = name, code, credit hours,
    level (One..Four) and teacher. Fully empty rows are ignored
    by the servlet, so zero courses is allowed.

    Expects request attributes:
      teachers          List<Teacher> for the row selects
      formCourseNames / formCourseCodes / formCreditHours /
      formTeacherIds / formCourseLevels
                        String[] of submitted values, only when
                        the form is shown again after an error
--%>
<%@page import="java.util.List"%>
<%@page import="com.studentmanagement.entities.Teacher"%>
<%
    List<Teacher> rowTeachers =
        (List<Teacher>) request.getAttribute("teachers");
    boolean hasTeachers =
        rowTeachers != null && !rowTeachers.isEmpty();

    String[] fNames =
        (String[]) request.getAttribute("formCourseNames");
    String[] fCodes =
        (String[]) request.getAttribute("formCourseCodes");
    String[] fHours =
        (String[]) request.getAttribute("formCreditHours");
    String[] fTeacherIds =
        (String[]) request.getAttribute("formTeacherIds");
    String[] fLevels =
        (String[]) request.getAttribute("formCourseLevels");
%>

<div class="form-card">
    <h3>Department Courses — مواد القسم</h3>

    <p>
        Add the courses of this department here, each one with
        its level (Level One, Two, Three, Four). The courses
        stay linked to this department. Leave the rows empty
        if the department has no courses yet.
        <br>
        أضف مواد هذا القسم هنا، كل مادة مع مستواها
        (المستوى الأول، الثاني، الثالث، الرابع)، وتبقى المواد
        مرتبطة بهذا القسم. اترك الصفوف فارغة إذا لم تكن
        للقسم مواد بعد.
    </p>

    <% if (!hasTeachers) { %>
    <div class="alert warning">⚠️ لا يوجد أي أستاذ بعد — المواد تحتاج أستاذًا. أضف أستاذًا أولاً من <a href="${pageContext.request.contextPath}/admin/teachers?action=add">صفحة الأساتذة</a>، أو احفظ القسم الآن بدون مواد وأضف مواده لاحقًا من تعديل القسم.</div>
    <% } %>

    <div id="courseRows"></div>

    <button type="button" class="btn btn-secondary"
            id="addCourseRowBtn"
            <%= hasTeachers ? "" : "disabled" %>>
        + Add Course — إضافة مادة
    </button>

    <template id="courseRowTemplate">
        <div class="course-row">
            <div>
                <label>Course Name — اسم المادة</label>
                <input type="text" name="courseName"
                       placeholder="OOP">
            </div>
            <div>
                <label>Code — الرمز</label>
                <input type="text" name="courseCode"
                       placeholder="CS101">
            </div>
            <div>
                <label>Credit Hours — الساعات</label>
                <input type="number" name="creditHours"
                       min="1" max="6">
            </div>
            <div>
                <label>Level — المستوى</label>
                <select name="courseLevel">
                    <option value="1">Level One — المستوى الأول</option>
                    <option value="2">Level Two — المستوى الثاني</option>
                    <option value="3">Level Three — المستوى الثالث</option>
                    <option value="4">Level Four — المستوى الرابع</option>
                    <option value="0">No Level — بدون مستوى</option>
                </select>
            </div>
            <div>
                <label>Teacher — الأستاذ</label>
                <select name="teacherId">
                    <option value="">-- Select Teacher --</option>
                    <%
                        if (hasTeachers) {
                            for (Teacher rowTeacher : rowTeachers) {
                    %>
                    <option value="<%= rowTeacher.getTeacherId() %>">
                        <%= HtmlUtil.esc(rowTeacher.getFullName()) %>
                    </option>
                    <%
                            }
                        }
                    %>
                </select>
            </div>
            <div class="course-row-remove">
                <button type="button"
                        class="btn btn-danger remove-course-row">
                    Delete — حذف
                </button>
            </div>
        </div>
    </template>
</div>

<script>
(function () {
    var container = document.getElementById('courseRows');
    var template = document.getElementById('courseRowTemplate');
    var addBtn = document.getElementById('addCourseRowBtn');
    if (!container || !template) { return; }

    function addRow(values) {
        var node = template.content.firstElementChild.cloneNode(true);
        if (values) {
            node.querySelector('[name="courseName"]').value =
                values[0] || '';
            node.querySelector('[name="courseCode"]').value =
                values[1] || '';
            node.querySelector('[name="creditHours"]').value =
                values[2] || '';
            node.querySelector('[name="teacherId"]').value =
                values[3] || '';
            node.querySelector('[name="courseLevel"]').value =
                values[4] || '1';
        }
        container.appendChild(node);
    }

    if (addBtn) {
        addBtn.addEventListener('click', function () { addRow(null); });
    }

    container.addEventListener('click', function (event) {
        if (event.target.classList.contains('remove-course-row')) {
            var row = event.target.closest('.course-row');
            if (row) { row.remove(); }
        }
    });

    <%
        // Rows submitted before a validation error come back
        // filled; otherwise start with one empty row.
        java.util.function.Function<String, String> escJs =
            value -> value == null ? "" : value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("<", "\\u003c")
                .replace("\r", " ")
                .replace("\n", " ");

        if (fNames != null && fNames.length > 0) {
            for (int i = 0; i < fNames.length; i++) {
                String vName = fNames[i];
                String vCode = fCodes != null && i < fCodes.length
                    ? fCodes[i] : "";
                String vHours = fHours != null && i < fHours.length
                    ? fHours[i] : "";
                String vTeacher =
                    fTeacherIds != null && i < fTeacherIds.length
                    ? fTeacherIds[i] : "";
                String vLevel =
                    fLevels != null && i < fLevels.length
                    ? fLevels[i] : "1";
    %>
    addRow(["<%= escJs.apply(vName) %>",
            "<%= escJs.apply(vCode) %>",
            "<%= escJs.apply(vHours) %>",
            "<%= escJs.apply(vTeacher) %>",
            "<%= escJs.apply(vLevel) %>"]);
    <%
            }
        } else if (hasTeachers) {
    %>
    addRow(null);
    <%
        }
    %>
})();
</script>

        <br>

        <button class="btn btn-update" type="submit">Update Department</button>

    </form>

    <br>

    <%
        // Current courses of this department, grouped by level,
        // each with a Delete button (refused when enrollments
        // or grades are linked to the course).
        request.setAttribute("courseDeleteDepartmentId",
            department.getDepartmentId());
    %>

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
