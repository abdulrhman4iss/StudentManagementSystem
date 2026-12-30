<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.studentmanagement.controllers.HtmlUtil"%>
<%-- شرح الصفحة | Page explanation: departments/add - تعرض البيانات وتستقبل إدخال المستخدم، والمنطق في Servlet وService | Displays data and collects user input; logic lives in the Servlet and Service layers. --%>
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
    <title>Add Department</title>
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


    <h1>Add New Department</h1>

    <p class="page-header">
        Add the department together with its courses (مواده),
        organized by level. The department and its courses are
        saved together — if a course code is duplicated,
        nothing is saved.
    </p>

    <% if (request.getAttribute("error") != null) { %>
        <p class="alert alert-danger">
            <%= HtmlUtil.esc((String) request.getAttribute("error")) %>
        </p>
    <% } %>

    <form action="${pageContext.request.contextPath}/admin/departments"
          method="post">

        <input type="hidden" name="action" value="add">

        <div class="form-card">
            <h3>Department Details</h3>

            <label>Department Name:</label>
            <input type="text" name="departmentName"
                   value="<%= HtmlUtil.esc((String) request.getAttribute("formDepartmentName")) %>"
                   required>

            <br><br>

            <label>Description:</label>
            <textarea name="description"><%= HtmlUtil.esc((String) request.getAttribute("formDescription")) %></textarea>
        </div>

        <br>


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

        <button class="btn" type="submit">Save Department</button>

    </form>

    <br>

    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/departments">
        Back to Departments
    </a>

    </div>

</body>
</html>
