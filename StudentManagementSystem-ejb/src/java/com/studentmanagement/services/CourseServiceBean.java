
// شرح الملف | File explanation: CourseServiceBean - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).
package com.studentmanagement.services;

import com.studentmanagement.entities.Course;
import com.studentmanagement.entities.Department;
import com.studentmanagement.entities.Teacher;

import jakarta.ejb.Stateless;
import jakarta.ejb.EJB;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class CourseServiceBean {

    @EJB
    private GradeNotificationServiceBean notificationService;

    @PersistenceContext(unitName = "StudentManagementPU")
    private EntityManager em;

    public void addCourse(Course course) {

        int departmentId =
            course.getDepartment().getDepartmentId();

        int teacherId =
            course.getTeacher().getTeacherId();

        Department department =
            em.getReference(Department.class, departmentId);

        Teacher teacher =
            em.getReference(Teacher.class, teacherId);

        course.setDepartment(department);
        course.setTeacher(teacher);

        em.persist(course);
            notificationService.sendGradeNotification("Course added: " + course.getCourseName() + " (id " + course.getCourseId() + ")");
    }

    public List<Course> getAllCourses() {

        return em.createQuery(
            "SELECT c FROM Course c ORDER BY c.courseId DESC",
            Course.class
        ).getResultList();
    }

    // Search courses by ANYTHING: name, code, ID, credit
    // hours, teacher, department, and - through an EXISTS
    // subquery - enrolled students, year, semester, status,
    // enrollment date, score and letter grade.
    public List<Course> searchCourses(String query) {

        List<SearchQuery.Token> tokens = SearchQuery.tokens(query);
        if (tokens.isEmpty()) {
            return getAllCourses();
        }

        StringBuilder jpql = new StringBuilder(
            "SELECT c FROM Course c "
            + "LEFT JOIN FETCH c.department d "
            + "LEFT JOIN FETCH c.teacher t WHERE 1 = 1");
        Map<String, Object> params = new HashMap<>();

        for (int i = 0; i < tokens.size(); i++) {
            SearchQuery.Token token = tokens.get(i);
            SearchQuery.bind(params, i, token);
            jpql.append(" AND (")
                .append(SearchQuery.anyLike(i,
                    "c.courseName", "c.courseCode",
                    "t.fullName", "t.email", "t.phone",
                    "d.departmentName", "d.description"))
                .append(SearchQuery.numeric(i, token,
                    new String[] {"c.courseId", "c.creditHours",
                        "t.teacherId", "d.departmentId"},
                    null))
                .append(" OR EXISTS (SELECT e FROM Enrollment e "
                    + "JOIN e.student s "
                    + "LEFT JOIN Grade g ON g.enrollment = e "
                    + "WHERE e.course = c AND (")
                .append(SearchQuery.anyLike(i,
                    "s.fullName", "s.email", "e.academicYear",
                    "e.enrollmentStatus",
                    "g.letterGrade"))
                .append(SearchQuery.numeric(i, token,
                    new String[] {"s.studentId", "e.enrollmentId"},
                    new String[] {"g.score", "g.gradePoints"}))
                .append(SearchQuery.date(i, token,
                    "e.enrollmentDate"))
                .append(")))");
        }
        jpql.append(" ORDER BY c.courseName");

        var typed = em.createQuery(jpql.toString(), Course.class);
        SearchQuery.applyParams(typed, jpql.toString(), params);
        return typed.getResultList();
    }

    public Course getCourseById(int id) {

        return em.find(Course.class, id);
    }

    public void updateCourse(Course course) {

        int departmentId =
            course.getDepartment().getDepartmentId();

        int teacherId =
            course.getTeacher().getTeacherId();

        Department department =
            em.getReference(Department.class, departmentId);

        Teacher teacher =
            em.getReference(Teacher.class, teacherId);

        course.setDepartment(department);
        course.setTeacher(teacher);

        em.merge(course);
            notificationService.sendGradeNotification("Course updated: " + course.getCourseName() + " (id " + course.getCourseId() + ")");
    }

    public void deleteCourse(int id) {
        // Same guarded rule as deleteCourseIfFree (RESTRICT FK).
        deleteCourseIfFree(id);
            notificationService.sendGradeNotification("Course deleted (id " + id + ")");
    }

    // ---------------------------------------------------------------
    // Course level (المستوى): the database has no level column and
    // the schema must not change, so a course's level is stored as
    // a suffix in Course_Name, exactly " (Level N)" with N = 1..4
    // (example: "OOP (Level 1)"). Courses without the suffix have
    // no level (0). The UI always edits base name + level select
    // separately, so nobody types the suffix by hand.
    // ---------------------------------------------------------------

    private static final java.util.regex.Pattern LEVEL_SUFFIX =
        java.util.regex.Pattern.compile("^(.*) \\(Level ([1-4])\\)$");

    /** Level 1..4 parsed from the name suffix, or 0 = no level. */
    public static int levelOf(String courseName) {
        if (courseName == null) {
            return 0;
        }
        java.util.regex.Matcher m =
            LEVEL_SUFFIX.matcher(courseName.trim());
        return m.matches() ? Integer.parseInt(m.group(2)) : 0;
    }

    /** Course name without the " (Level N)" suffix. */
    public static String baseName(String courseName) {
        if (courseName == null) {
            return "";
        }
        java.util.regex.Matcher m =
            LEVEL_SUFFIX.matcher(courseName.trim());
        return m.matches() ? m.group(1).trim() : courseName.trim();
    }

    /**
     * Base name + level suffix. Any suffix already present is
     * replaced; level 0 (or outside 1..4) returns the base name.
     */
    public static String withLevel(String name, int level) {
        String base = baseName(name);
        if (level < 1 || level > 4) {
            return base;
        }
        return base + " (Level " + level + ")";
    }

    /** Bilingual heading for a level group (1..4, 0 = no level). */
    public static String levelLabel(int level) {
        switch (level) {
            case 1: return "Level One \u2014 \u0627\u0644\u0645\u0633\u062a\u0648\u0649 \u0627\u0644\u0623\u0648\u0644";
            case 2: return "Level Two \u2014 \u0627\u0644\u0645\u0633\u062a\u0648\u0649 \u0627\u0644\u062b\u0627\u0646\u064a";
            case 3: return "Level Three \u2014 \u0627\u0644\u0645\u0633\u062a\u0648\u0649 \u0627\u0644\u062b\u0627\u0644\u062b";
            case 4: return "Level Four \u2014 \u0627\u0644\u0645\u0633\u062a\u0648\u0649 \u0627\u0644\u0631\u0627\u0628\u0639";
            default: return "No Level \u2014 \u0628\u062f\u0648\u0646 \u0645\u0633\u062a\u0648\u0649";
        }
    }

    // Courses that belong to one department (مواد القسم).
    public List<Course> getCoursesByDepartmentId(int departmentId) {

        return em.createQuery(
            "SELECT c FROM Course c "
            + "WHERE c.department.departmentId = :deptId "
            + "ORDER BY c.courseName",
            Course.class
        )
        .setParameter("deptId", departmentId)
        .getResultList();
    }

    // Is a course code already used (by another course)?
    // Course_Code is UNIQUE, so check first and give a friendly
    // message instead of a raw database failure.
    public boolean courseCodeExists(String code, int excludeCourseId) {

        if (code == null || code.trim().isEmpty()) {
            return false;
        }

        Long count = em.createQuery(
            "SELECT COUNT(c) FROM Course c "
            + "WHERE LOWER(c.courseCode) = :code "
            + "AND c.courseId <> :excludeId",
            Long.class
        )
        .setParameter("code", code.trim().toLowerCase())
        .setParameter("excludeId", excludeCourseId)
        .getSingleResult();

        return count > 0;
    }

    // Enrollments still linked to a course (grades hang off the
    // enrollments, so this also covers linked grades).
    public long countEnrollmentsByCourse(int courseId) {

        return em.createQuery(
            "SELECT COUNT(e) FROM Enrollment e "
            + "WHERE e.course.courseId = :courseId",
            Long.class
        )
        .setParameter("courseId", courseId)
        .getSingleResult();
    }

    /**
     * Delete a course only when nothing is linked to it. The
     * Enrollments link is RESTRICT, so a course with enrolled
     * students (and their grades) is refused with a clear
     * bilingual message instead of a generic failure.
     */
    public void deleteCourseIfFree(int id) {

        Course course = em.find(Course.class, id);

        if (course == null) {
            return;
        }

        long linked = countEnrollmentsByCourse(id);

        if (linked > 0) {
            throw new IllegalArgumentException(
                "Cannot delete course \"" + course.getCourseName()
                + "\": " + linked + " enrollment(s) with grades "
                + "are still linked to it. Remove those "
                + "enrollments first. "
                + "\u2014 \u0644\u0627 \u064a\u0645\u0643\u0646 \u062d\u0630\u0641 \u0627\u0644\u0645\u0627\u062f\u0629 \""
                + course.getCourseName()
                + "\": \u0645\u0627 \u0632\u0627\u0644 \u0645\u0631\u062a\u0628\u0637\u064b\u0627 \u0628\u0647\u0627 "
                + linked + " \u062a\u0633\u062c\u064a\u0644 \u0645\u0639 \u0627\u0644\u062f\u0631\u062c\u0627\u062a. "
                + "\u0627\u062d\u0630\u0641 \u0627\u0644\u062a\u0633\u062c\u064a\u0644\u0627\u062a \u0623\u0648\u0644\u064b\u0627.");
        }

        em.remove(course);
            notificationService.sendGradeNotification("Course deleted (id " + id + ")");
    }

    // Fast dashboard count: COUNT in the database instead of
    // loading every row (and its joins) just to call size().
    public long countCourses() {
        return em.createQuery(
            "SELECT COUNT(x) FROM Course x", Long.class)
            .getSingleResult();
    }
}
