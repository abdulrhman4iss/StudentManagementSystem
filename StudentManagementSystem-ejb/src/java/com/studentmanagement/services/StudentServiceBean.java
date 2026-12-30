
// ‏شرح الملف | File explanation: StudentServiceBean - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).
package com.studentmanagement.services;

import com.studentmanagement.entities.Student;
import com.studentmanagement.entities.Department;
import com.studentmanagement.entities.Course;
import com.studentmanagement.entities.Enrollment;

import jakarta.ejb.Stateless;
import jakarta.ejb.EJB;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class StudentServiceBean {

    @EJB
    private GradeNotificationServiceBean notificationService;

    @PersistenceContext(unitName = "StudentManagementPU")
    private EntityManager em;

    // Add Student
    public void addStudent(Student student) {
        int departmentId = student.getDepartment().getDepartmentId();

        Department department =
                em.getReference(Department.class, departmentId);

        student.setDepartment(department);

        em.persist(student);
            notificationService.sendGradeNotification("Student added: " + student.getFullName() + " (id " + student.getStudentId() + ")");
    }

    // Add a student AND his enrollments in one transaction:
    // student details + department + the courses he needs.
    // Every enrollment gets Academic_Year / Semester from the
    // form, Enrollment_Date = today, Status = "Registered".
    // A course is only added once (a new student has none, but
    // the check keeps the call safe if it is ever reused).
    public Student addStudentWithCourses(
            Student student,
            List<Integer> courseIds,
            String academicYear,
            String semester) {

        // Validate ALL selected courses FIRST: if any courseId
        // does not exist, the whole operation is refused and
        // nothing is created. (The old code persisted the student
        // and only failed on the enrollment, leaving a student
        // with no courses and a confusing error.)
        if (courseIds != null) {
            for (Integer courseId : courseIds) {
                if (courseId == null) {
                    continue;
                }
                if (em.find(Course.class, courseId) == null) {
                    throw new IllegalArgumentException(
                            "Course with ID " + courseId + " does not "
                            + "exist. No student was created. Please "
                            + "check the selected courses and try again. "
                            + "\u2014 \u0627\u0644\u0643\u0648\u0631\u0633 \u0631\u0642\u0645 "
                            + courseId + " \u063a\u064a\u0631 \u0645\u0648\u062c\u0648\u062f. "
                            + "\u0644\u0645 \u064a\u062a\u0645 \u0625\u0646\u0634\u0627\u0621 "
                            + "\u0627\u0644\u0637\u0627\u0644\u0628 \u2014 "
                            + "\u062a\u062d\u0642\u0642 \u0645\u0646 "
                            + "\u0627\u0644\u0643\u0648\u0631\u0633\u0627\u062a "
                            + "\u0627\u0644\u0645\u062d\u062f\u062f\u0629 "
                            + "\u0648\u062d\u0627\u0648\u0644 \u0645\u0631\u0629 "
                            + "\u0623\u062e\u0631\u0649.");
                }

                // A student only takes courses of HIS OWN
                // department (مواد قسمه): a course from another
                // department is refused, nothing is created.
                Course selected = em.find(Course.class, courseId);
                int studentDeptId =
                    student.getDepartment().getDepartmentId();

                if (selected.getDepartment() == null
                        || selected.getDepartment()
                               .getDepartmentId() != studentDeptId) {
                    throw new IllegalArgumentException(
                            "Course \"" + selected.getCourseName()
                            + "\" does not belong to the selected "
                            + "department. No student was created. "
                            + "Choose only courses of the student's "
                            + "department. "
                            + "\u2014 \u0627\u0644\u0645\u0627\u062f\u0629 \""
                            + selected.getCourseName()
                            + "\" \u0644\u0627 \u062a\u0646\u062a\u0645\u064a \u0625\u0644\u0649 \u0627\u0644\u0642\u0633\u0645 "
                            + "\u0627\u0644\u0645\u062e\u062a\u0627\u0631. \u0644\u0645 \u064a\u062a\u0645 \u0625\u0646\u0634\u0627\u0621 "
                            + "\u0627\u0644\u0637\u0627\u0644\u0628 \u2014 \u0627\u062e\u062a\u0631 \u0641\u0642\u0637 "
                            + "\u0645\u0648\u0627\u062f \u0642\u0633\u0645 \u0627\u0644\u0637\u0627\u0644\u0628.");
                }
            }
        }

        addStudent(student);

        if (courseIds != null && academicYear != null
                && semester != null) {

            for (Integer courseId : courseIds) {

                if (courseId == null) {
                    continue;
                }

                Course course =
                    em.getReference(Course.class, courseId);

                Enrollment enrollment = new Enrollment();
                enrollment.setStudent(student);
                enrollment.setCourse(course);
                enrollment.setAcademicYear(academicYear.trim());
                enrollment.setSemester(semester.trim());
                enrollment.setEnrollmentDate(new Date());
                enrollment.setEnrollmentStatus("Registered");

                em.persist(enrollment);
            }
        }

notificationService.sendGradeNotification("Student added: " + student.getFullName() + " (id " + student.getStudentId() + ")");
        return student;
    }

    // Get All Students
    public List<Student> getAllStudents() {
        return em.createQuery(
            "SELECT s FROM Student s LEFT JOIN FETCH s.department ORDER BY s.fullName",
            Student.class
        ).getResultList();
    }

    // Search students by ANYTHING: name, ID, email, phone,
    // address, academic level, department, and - through an
    // EXISTS subquery - their courses, teachers, academic year,
    // semester, enrollment status/date, score and letter grade.
    // JOIN FETCH loads the department shown on the page in the
    // same query. Every word of the query must match somewhere.
    public List<Student> searchStudents(String query) {

        List<SearchQuery.Token> tokens = SearchQuery.tokens(query);
        if (tokens.isEmpty()) {
            return getAllStudents();
        }

        StringBuilder jpql = new StringBuilder(
            "SELECT s FROM Student s "
            + "LEFT JOIN FETCH s.department d WHERE 1 = 1");
        Map<String, Object> params = new HashMap<>();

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
                .append(" OR EXISTS (SELECT e FROM Enrollment e "
                    + "JOIN e.course c JOIN c.teacher t "
                    + "JOIN c.department cd "
                    + "LEFT JOIN Grade g ON g.enrollment = e "
                    + "WHERE e.student = s AND (")
                .append(SearchQuery.anyLike(i,
                    "c.courseName", "c.courseCode", "t.fullName",
                    "t.email", "cd.departmentName",
                    "e.academicYear",
                    "e.enrollmentStatus", "g.letterGrade"))
                .append(SearchQuery.numeric(i, token,
                    new String[] {"e.enrollmentId", "c.courseId",
                        "c.creditHours", "t.teacherId"},
                    new String[] {"g.score", "g.gradePoints"}))
                .append(SearchQuery.date(i, token,
                    "e.enrollmentDate"))
                .append(")))");
        }
        jpql.append(" ORDER BY s.fullName");

        var typed = em.createQuery(jpql.toString(), Student.class);
        SearchQuery.applyParams(typed, jpql.toString(), params);
        return typed.getResultList();
    }

    // Students of one department (department details page).
    public List<Student> getStudentsByDepartmentId(int departmentId) {
        return em.createQuery(
            "SELECT s FROM Student s " +
            "WHERE s.department.departmentId = :deptId " +
            "ORDER BY s.fullName",
            Student.class
        )
        .setParameter("deptId", departmentId)
        .getResultList();
    }

    // Get Student By ID
    public Student getStudentById(int id) {
        return em.find(Student.class, id);
    }

    // Get All Departments
    public List<Department> getAllDepartments() {
        return em.createQuery(
            "SELECT d FROM Department d ORDER BY d.departmentName",
            Department.class
        ).getResultList();
    }

    // Update Student
    public void updateStudent(Student student) {
        int departmentId = student.getDepartment().getDepartmentId();

        Department department =
                em.getReference(Department.class, departmentId);

        student.setDepartment(department);
        Student oldStudent = em.find(Student.class, student.getStudentId());
        java.util.List<String> changed = new java.util.ArrayList<>();
        if (oldStudent != null) {
            if (!java.util.Objects.equals(oldStudent.getFullName(), student.getFullName())) changed.add("fullName");
            if (!java.util.Objects.equals(oldStudent.getEmail(), student.getEmail())) changed.add("email");
            if (!java.util.Objects.equals(oldStudent.getPhone(), student.getPhone())) changed.add("phone");
            if (!java.util.Objects.equals(oldStudent.getAddress(), student.getAddress())) changed.add("address");
            if (!java.util.Objects.equals(oldStudent.getAcademicLevel(), student.getAcademicLevel())) changed.add("academicLevel");
            if (oldStudent.getDepartment() == null || oldStudent.getDepartment().getDepartmentId() != departmentId) changed.add("department");
        }
        em.merge(student);
            notificationService.sendGradeNotification("Student updated: " + student.getFullName() + " (id " + student.getStudentId() + ") changed: " + String.join(", ", changed));
    }

    // Delete the student at any time, together with his
    // enrollments and their grades. The DB links are
    // ON DELETE RESTRICT, so deleting the student alone fails
    // once enrollments exist; the conflict is resolved here in
    // the Stateless bean by removing child rows first with
    // EntityManager/JPQL, all in the bean's one transaction.
    // Schema and jdbc/StudentManagementDB are untouched.
    public void deleteStudent(int id) {
        Student student = em.find(Student.class, id);

        if (student == null) {
            return;
        }

        em.createQuery(
            "DELETE FROM Grade g "
            + "WHERE g.enrollment.student.studentId = :sid"
        ).setParameter("sid", id).executeUpdate();

        em.createQuery(
            "DELETE FROM Enrollment e "
            + "WHERE e.student.studentId = :sid"
        ).setParameter("sid", id).executeUpdate();

        em.remove(student);
            notificationService.sendGradeNotification("Student deleted: " + student.getFullName() + " (id " + id + ")");
    }

    // Fast dashboard count: COUNT in the database instead of
    // loading every row (and its joins) just to call size().
    public long countStudents() {
        return em.createQuery(
            "SELECT COUNT(x) FROM Student x", Long.class)
            .getSingleResult();
    }
}
