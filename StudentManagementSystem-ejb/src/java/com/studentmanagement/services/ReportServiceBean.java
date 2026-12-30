
// ‏شرح الملف | File explanation: ReportServiceBean - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

// Doctor requirement (JPQL): aggregate queries with JOIN / LEFT JOIN,
// COUNT, SUM, AVG, MAX, MIN, GROUP BY, HAVING, subqueries and
// pagination, all with bound parameters (no string concatenation).
package com.studentmanagement.services;

import com.studentmanagement.entities.Course;
import com.studentmanagement.entities.Department;
import com.studentmanagement.entities.Teacher;
import com.studentmanagement.entities.Student;
import com.studentmanagement.entities.Grade;
import com.studentmanagement.entities.Enrollment;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reports with ONE JPQL query per page:
 *  - INNER JOIN / LEFT JOIN bring student + department +
 *    enrollments + courses
 *    + grades together; the search word can hit any of them,
 *    plus an EXISTS subquery for teacher / date / status...
 *  - Aggregates (COUNT / SUM / AVG / MAX / MIN) with
 *    GROUP BY compute the GPA, average, graded-course count
 *    and highest / lowest score in the database.
 *    Grade points are derived from the Score with the same
 *    CASE scale as GradeServiceBean.pointsForScore, so the
 *    report can never disagree with the rest of the system.
 *  - HAVING keeps only graded students for Top Students, and
 *    an IN subquery with its own GROUP BY / HAVING lets the
 *    search word match the computed GPA / average / counts.
 *  - Pagination is done by the query itself
 *    (setFirstResult / setMaxResults) with a COUNT query.
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class ReportServiceBean {

    @PersistenceContext(unitName = "StudentManagementPU")
    private EntityManager em;

    @EJB
    private GradeServiceBean gradeService;

    /** One GPA-report row: student + computed summary. */
    public static final class StudentRow {
        public final Student student;
        public final double gpa;
        public final double average;
        public final long graded;
        public final double highest;
        public final double lowest;

        StudentRow(Student student, double gpa,
                   double average, long graded,
                   double highest, double lowest) {
            this.student = student;
            this.gpa = gpa;
            this.average = average;
            this.graded = graded;
            this.highest = highest;
            this.lowest = lowest;
        }
    }

    /** One course-report row: course + computed summary. */
    public static final class CourseRow {
        public final Course course;
        public final long enrolled;
        public final long graded;
        public final double average;
        public final double highest;
        public final double lowest;

        CourseRow(Course course, long enrolled,
                  long graded, double average,
                  double highest, double lowest) {
            this.course = course;
            this.enrolled = enrolled;
            this.graded = graded;
            this.average = average;
            this.highest = highest;
            this.lowest = lowest;
        }
    }


    /** One teacher-report row: teacher + computed summary. */
    public static final class TeacherRow {
        public final Teacher teacher;
        public final long courses;
        public final long enrolled;
        public final long graded;
        public final double average;

        TeacherRow(Teacher teacher, long courses,
                   long enrolled, long graded, double average) {
            this.teacher = teacher;
            this.courses = courses;
            this.enrolled = enrolled;
            this.graded = graded;
            this.average = average;
        }
    }

    // Grade points derived from Score (same scale as
    // GradeServiceBean), for use inside aggregate JPQL.
    private static final String POINTS =
        "(CASE WHEN g.score >= 90 THEN 4.0 "
        + "WHEN g.score >= 85 THEN 3.7 "
        + "WHEN g.score >= 80 THEN 3.3 "
        + "WHEN g.score >= 75 THEN 3.0 "
        + "WHEN g.score >= 70 THEN 2.7 "
        + "WHEN g.score >= 65 THEN 2.3 "
        + "WHEN g.score >= 60 THEN 2.0 "
        + "WHEN g.score >= 50 THEN 1.0 ELSE 0.0 END)";

    private static final String POINTS2 =
        POINTS.replace("g.score", "g2.score");

    // ---------------------------------------------------------
    // Student GPA report (admin GPA list, Top Students and
    // employee results all read from here).
    // ---------------------------------------------------------

    /** How many students the search matches (for pagination). */
    public long countStudentReport(String query,
                                   boolean onlyGraded) {
        List<SearchQuery.Token> tokens = SearchQuery.tokens(query);
        Map<String, Object> params = new HashMap<>();

        StringBuilder jpql = new StringBuilder(
            "SELECT COUNT(DISTINCT s) FROM Student s "
            + "LEFT JOIN s.department d WHERE 1 = 1");
        appendStudentTokens(jpql, tokens, params);
        if (onlyGraded) {
            jpql.append(" AND EXISTS (SELECT g FROM Grade g "
                + "WHERE g.enrollment.student = s)");
        }

        TypedQuery<Long> typed =
            em.createQuery(jpql.toString(), Long.class);
        SearchQuery.applyParams(typed, jpql.toString(), params);
        Long count = typed.getSingleResult();
        return count == null ? 0 : count;
    }

    /**
     * One page of the GPA report. {@code first}/{@code max}
     * are the JPQL pagination window (max &lt;= 0 = all rows).
     */
    public List<StudentRow> studentReport(String query,
                                          boolean onlyGraded,
                                          boolean orderByGpa,
                                          int first, int max) {
        List<SearchQuery.Token> tokens = SearchQuery.tokens(query);
        Map<String, Object> params = new HashMap<>();

        String weightedPoints =
            "COALESCE(SUM(CASE WHEN g.gradeId IS NOT NULL "
            + "AND c.creditHours > 0 THEN "
            + POINTS + " * c.creditHours ELSE 0 END), 0)";
        String weightedHours =
            "COALESCE(SUM(CASE WHEN g.gradeId IS NOT NULL "
            + "AND c.creditHours > 0 "
            + "THEN c.creditHours ELSE 0 END), 0)";

        StringBuilder jpql = new StringBuilder(
            // Only the shown fields are selected and grouped
            // (grouping by the whole department would drag its
            // TEXT description into GROUP BY, which strict
            // databases reject).
            "SELECT s.studentId, s.fullName, s.email, "
            + "s.academicLevel, d.departmentId, "
            + "d.departmentName, (" + weightedPoints + " / NULLIF("
            + weightedHours + ", 0)) AS wgpa, "
            + "COALESCE(AVG(g.score), 0), "
            + "COUNT(g.gradeId), "
            + "COALESCE(MAX(g.score), 0), "
            + "COALESCE(MIN(g.score), 0) FROM Student s "
            + "LEFT JOIN s.department d "
            + "LEFT JOIN Enrollment e ON e.student = s "
            + "LEFT JOIN e.course c "
            + "LEFT JOIN Grade g ON g.enrollment = e "
            + "WHERE 1 = 1");
        appendStudentTokens(jpql, tokens, params);
        jpql.append(" GROUP BY s.studentId, s.fullName, "
            + "s.email, s.academicLevel, d.departmentId, "
            + "d.departmentName");
        if (onlyGraded) {
            jpql.append(" HAVING SUM(CASE WHEN g.gradeId "
                + "IS NOT NULL THEN 1 ELSE 0 END) > 0");
        }
        if (orderByGpa) {
            // Order by the computed GPA through the select
            // alias (NULLIF keeps ungraded students at NULL).
            jpql.append(" ORDER BY wgpa DESC, s.fullName");
        } else {
            jpql.append(" ORDER BY s.fullName");
        }

        TypedQuery<Object[]> typed =
            em.createQuery(jpql.toString(), Object[].class);
        SearchQuery.applyParams(typed, jpql.toString(), params);
        if (first > 0) {
            typed.setFirstResult(first);
        }
        if (max > 0) {
            typed.setMaxResults(max);
        }

        List<StudentRow> rows = new ArrayList<>();
        for (Object[] row : typed.getResultList()) {
            Student student = new Student();
            student.setStudentId((int) number(row[0]));
            student.setFullName((String) row[1]);
            student.setEmail((String) row[2]);
            student.setAcademicLevel((String) row[3]);
            if (row[4] != null) {
                Department department = new Department();
                department.setDepartmentId((int) number(row[4]));
                department.setDepartmentName((String) row[5]);
                student.setDepartment(department);
            }
            rows.add(new StudentRow(student,
                number(row[6]), number(row[7]),
                (long) number(row[8]), number(row[9]),
                number(row[10])));
        }
        return rows;
    }

    // Search words against student + department fields, an
    // EXISTS subquery over enrollments/courses/teachers/grades,
    // and an aggregate IN subquery for GPA / average / count.
    private void appendStudentTokens(StringBuilder jpql,
                                     List<SearchQuery.Token> tokens,
                                     Map<String, Object> params) {
        for (int i = 0; i < tokens.size(); i++) {
            SearchQuery.Token token = tokens.get(i);
            SearchQuery.bind(params, i, token);
            jpql.append(" AND (")
                .append(SearchQuery.anyLike(i,
                    "s.fullName", "s.email", "s.phone",
                    "s.address", "s.academicLevel",
                    "d.departmentName", "d.description"))
                .append(SearchQuery.numeric(i, token,
                    new String[] {"s.studentId", "d.departmentId"},
                    null))
                .append(" OR EXISTS (SELECT ex FROM Enrollment ex "
                    + "INNER JOIN ex.course cx "
                    + "INNER JOIN cx.teacher tx "
                    + "INNER JOIN cx.department cdx "
                    + "LEFT JOIN Grade gx ON gx.enrollment = ex "
                    + "WHERE ex.student = s AND (")
                .append(SearchQuery.anyLike(i,
                    "cx.courseName", "cx.courseCode", "tx.fullName",
                    "tx.email", "cdx.departmentName",
                    "ex.academicYear",
                    "ex.enrollmentStatus", "gx.letterGrade"))
                .append(SearchQuery.numeric(i, token,
                    new String[] {"ex.enrollmentId", "cx.courseId",
                        "cx.creditHours", "tx.teacherId"},
                    new String[] {"gx.score", "gx.gradePoints"}))
                .append(SearchQuery.date(i, token,
                    "ex.enrollmentDate"))
                .append("))");
            if (token.decimal != null) {
                // Computed GPA / average / graded count, via an
                // aggregate subquery rooted at Grade.
                jpql.append(" OR s.studentId IN ("
                    + "SELECT e2.student.studentId FROM Grade g2 "
                    + "INNER JOIN g2.enrollment e2 "
                    + "INNER JOIN e2.course c2 "
                    + "GROUP BY e2.student.studentId HAVING ");
                if (token.integer != null) {
                    jpql.append("COUNT(g2) = :int").append(i)
                        .append(" OR ");
                }
                // Average in the window, or GPA in the window
                // (compared cross-multiplied, no division):
                // decLo*hours <= points <= decHi*hours.
                jpql.append("(AVG(g2.score) BETWEEN :decLo")
                    .append(i).append(" AND :decHi").append(i)
                    .append(") OR (MAX(g2.score) BETWEEN :decLo")
                    .append(i).append(" AND :decHi").append(i)
                    .append(") OR (MIN(g2.score) BETWEEN :decLo")
                    .append(i).append(" AND :decHi").append(i)
                    .append(") OR (")
                    .append("SUM(CASE WHEN c2.creditHours > 0 THEN ")
                    .append(POINTS2)
                    .append(" * c2.creditHours ELSE 0 END) >= :decLo")
                    .append(i)
                    .append(" * SUM(CASE WHEN c2.creditHours > 0 "
                    + "THEN c2.creditHours ELSE 0 END) AND ")
                    .append("SUM(CASE WHEN c2.creditHours > 0 THEN ")
                    .append(POINTS2)
                    .append(" * c2.creditHours ELSE 0 END) <= :decHi")
                    .append(i)
                    .append(" * SUM(CASE WHEN c2.creditHours > 0 "
                    + "THEN c2.creditHours ELSE 0 END)))");
                // A student with no grades shows GPA 0.00.
                jpql.append(" OR (:dec").append(i)
                    .append(" = 0 AND NOT EXISTS ("
                        + "SELECT gz FROM Grade gz "
                        + "WHERE gz.enrollment.student = s))");
            }
            jpql.append(")");
        }
    }

    // ---------------------------------------------------------
    // Course report (admin + employee).
    // ---------------------------------------------------------

    /**
     * Every course with enrolled / graded counts and average
     * score from one aggregate query; the search word can hit
     * course, teacher, department, enrolled students, dates,
     * scores, and the computed counts / average themselves.
     */
    public List<CourseRow> courseReport(String query) {
        List<SearchQuery.Token> tokens = SearchQuery.tokens(query);
        Map<String, Object> params = new HashMap<>();

        StringBuilder jpql = new StringBuilder(
            "SELECT c.courseId, c.courseCode, c.courseName, "
            + "c.creditHours, t.teacherId, t.fullName, "
            + "d.departmentId, d.departmentName, "
            + "COUNT(DISTINCT e.enrollmentId), "
            + "COUNT(g.gradeId), "
            + "COALESCE(AVG(g.score), 0), "
            + "COALESCE(MAX(g.score), 0), "
            + "COALESCE(MIN(g.score), 0) FROM Course c "
            + "LEFT JOIN c.teacher t "
            + "LEFT JOIN c.department d "
            + "LEFT JOIN Enrollment e ON e.course = c "
            + "LEFT JOIN Grade g ON g.enrollment = e "
            + "WHERE 1 = 1");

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
                .append(" OR EXISTS (SELECT ex FROM Enrollment ex "
                    + "INNER JOIN ex.student sx "
                    + "LEFT JOIN Grade gx ON gx.enrollment = ex "
                    + "WHERE ex.course = c AND (")
                .append(SearchQuery.anyLike(i,
                    "sx.fullName", "sx.email", "sx.academicLevel",
                    "ex.academicYear",
                    "ex.enrollmentStatus", "gx.letterGrade"))
                .append(SearchQuery.numeric(i, token,
                    new String[] {"sx.studentId", "ex.enrollmentId"},
                    new String[] {"gx.score", "gx.gradePoints"}))
                .append(SearchQuery.date(i, token,
                    "ex.enrollmentDate"))
                .append("))");
            if (token.decimal != null) {
                // Computed enrolled / graded counts and average,
                // via aggregate subqueries rooted at Enrollment
                // and Grade (inner joins only).
                if (token.integer != null) {
                    jpql.append(" OR c.courseId IN ("
                        + "SELECT e2.course.courseId "
                        + "FROM Enrollment e2 "
                        + "GROUP BY e2.course.courseId "
                        + "HAVING COUNT(e2) = :int").append(i)
                        .append(")");
                }
                jpql.append(" OR c.courseId IN ("
                    + "SELECT e2.course.courseId FROM Grade g2 "
                    + "INNER JOIN g2.enrollment e2 "
                    + "GROUP BY e2.course.courseId HAVING ");
                if (token.integer != null) {
                    jpql.append("COUNT(g2) = :int").append(i)
                        .append(" OR ");
                }
                jpql.append("(AVG(g2.score) BETWEEN :decLo")
                    .append(i).append(" AND :decHi").append(i)
                    .append(") OR (MAX(g2.score) BETWEEN :decLo")
                    .append(i).append(" AND :decHi").append(i)
                    .append(") OR (MIN(g2.score) BETWEEN :decLo")
                    .append(i).append(" AND :decHi").append(i)
                    .append("))");
            }
            jpql.append(")");
        }
        jpql.append(" GROUP BY c.courseId, c.courseCode, "
            + "c.courseName, c.creditHours, t.teacherId, "
            + "t.fullName, d.departmentId, d.departmentName "
            + "ORDER BY c.courseName");

        TypedQuery<Object[]> typed =
            em.createQuery(jpql.toString(), Object[].class);
        SearchQuery.applyParams(typed, jpql.toString(), params);

        List<CourseRow> rows = new ArrayList<>();
        for (Object[] row : typed.getResultList()) {
            Course course = new Course();
            course.setCourseId((int) number(row[0]));
            course.setCourseCode((String) row[1]);
            course.setCourseName((String) row[2]);
            course.setCreditHours((int) number(row[3]));
            if (row[4] != null) {
                Teacher teacher = new Teacher();
                teacher.setTeacherId((int) number(row[4]));
                teacher.setFullName((String) row[5]);
                course.setTeacher(teacher);
            }
            if (row[6] != null) {
                Department department = new Department();
                department.setDepartmentId((int) number(row[6]));
                department.setDepartmentName((String) row[7]);
                course.setDepartment(department);
            }
            rows.add(new CourseRow(course,
                (long) number(row[8]), (long) number(row[9]),
                number(row[10]), number(row[11]),
                number(row[12])));
        }
        return rows;
    }


    // ---------------------------------------------------------
    // Teacher report (admin comprehensive report).
    // ---------------------------------------------------------

    /**
     * Every teacher with department, course count, enrolled
     * and graded student counts and average score, from one
     * aggregate JPQL query with LEFT JOINs and GROUP BY.
     */
    public List<TeacherRow> teacherReport() {
        List<Object[]> result = em.createQuery(
            "SELECT t.teacherId, t.fullName, t.email, t.phone, "
            + "d.departmentId, d.departmentName, "
            + "COUNT(DISTINCT c.courseId), "
            + "COUNT(DISTINCT e.enrollmentId), "
            + "COUNT(g.gradeId), "
            + "COALESCE(AVG(g.score), 0) FROM Teacher t "
            + "LEFT JOIN t.department d "
            + "LEFT JOIN Course c ON c.teacher = t "
            + "LEFT JOIN Enrollment e ON e.course = c "
            + "LEFT JOIN Grade g ON g.enrollment = e "
            + "GROUP BY t.teacherId, t.fullName, t.email, "
            + "t.phone, d.departmentId, d.departmentName "
            + "ORDER BY t.fullName", Object[].class)
            .getResultList();

        List<TeacherRow> rows = new ArrayList<>();
        for (Object[] row : result) {
            Teacher teacher = new Teacher();
            teacher.setTeacherId((int) number(row[0]));
            teacher.setFullName((String) row[1]);
            teacher.setEmail((String) row[2]);
            teacher.setPhone((String) row[3]);
            if (row[4] != null) {
                Department department = new Department();
                department.setDepartmentId((int) number(row[4]));
                department.setDepartmentName((String) row[5]);
                teacher.setDepartment(department);
            }
            rows.add(new TeacherRow(teacher,
                (long) number(row[6]), (long) number(row[7]),
                (long) number(row[8]), number(row[9])));
        }
        return rows;
    }

    // ---------------------------------------------------------
    // Enrollment report (admin comprehensive report).
    // ---------------------------------------------------------

    /**
     * Every enrollment with student, department, course,
     * teacher and grade loaded in one JOIN FETCH query, so
     * the report page can print them all safely.
     */
    public List<Enrollment> enrollmentReport() {
        return em.createQuery(
            "SELECT e FROM Enrollment e "
            + "JOIN FETCH e.student s "
            + "LEFT JOIN FETCH s.department "
            + "JOIN FETCH e.course c "
            + "LEFT JOIN FETCH c.department "
            + "LEFT JOIN FETCH c.teacher "
            + "LEFT JOIN FETCH e.grade "
            + "ORDER BY e.enrollmentId DESC",
            Enrollment.class).getResultList();
    }

    private static double number(Object value) {
        return value instanceof Number
            ? ((Number) value).doubleValue() : 0;
    }

    // ---------------------------------------------------------
    // Original report helpers (kept).
    // ---------------------------------------------------------

    // Get all students for GPA report
    public List<Student> getAllStudents() {

        return em.createQuery(
            "SELECT s FROM Student s "
            + "LEFT JOIN FETCH s.department "
            + "ORDER BY s.studentId",
            Student.class
        ).getResultList();
    }

    // Get student by ID
    public Student getStudentById(int studentId) {

        return em.find(Student.class, studentId);
    }

    // Get grades of a specific student
    public List<Grade> getGradesByStudentId(int studentId) {

        return em.createQuery(
            "SELECT g FROM Grade g " +
            "INNER JOIN FETCH g.enrollment e " +
            "INNER JOIN FETCH e.course c " +
            "INNER JOIN FETCH c.teacher " +
            "WHERE e.student.studentId = :studentId",
            Grade.class
        )
        .setParameter("studentId", studentId)
        .getResultList();
    }

    // Calculate GPA (weighted by Credit Hours, 4.0 scale)
    public double calculateGPA(int studentId) {
        return gradeService.calculateGPA(studentId);
    }

    // Calculate average score out of 100
    public double calculateAverageScore(int studentId) {
        return gradeService.calculateAverageScore(studentId);
    }
}
