
// ‏شرح الملف | File explanation: EnrollmentServiceBean - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).
package com.studentmanagement.services;

import com.studentmanagement.entities.Enrollment;
import com.studentmanagement.entities.Student;
import com.studentmanagement.entities.Course;

import jakarta.ejb.Stateless;
import jakarta.ejb.EJB;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.HashMap;
import java.util.Map;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class EnrollmentServiceBean {

    @EJB
    private GradeNotificationServiceBean notificationService;

    @PersistenceContext(unitName = "StudentManagementPU")
    private EntityManager em;

    // Register student in a course.
    // A student may NEVER take the same course twice (in any
    // year or semester), so a duplicate is rejected here as a
    // backstop even if the page already filtered it out.
    public void registerStudent(Enrollment enrollment) {

        int studentId =
            enrollment.getStudent().getStudentId();

        int courseId =
            enrollment.getCourse().getCourseId();

        if (isEnrolledInCourse(studentId, courseId)) {
            throw new IllegalArgumentException(
                "This student is already enrolled in this course."
            );
        }

        Student student =
            em.getReference(Student.class, studentId);

        Course course =
            em.getReference(Course.class, courseId);

        enrollment.setStudent(student);
        enrollment.setCourse(course);

        em.persist(enrollment);
            notificationService.sendGradeNotification("Enrollment registered: " + enrollment.getStudent().getFullName() + " (id " + enrollment.getStudent().getStudentId() + ") " + enrollment.getCourse().getCourseName());
    }

    // Check the unique (Student, Course, Year, Semester) rule
    // before registering, so a duplicate shows a friendly
    // message instead of a database constraint error.
    public boolean isAlreadyEnrolled(int studentId, int courseId,
                                     String academicYear,
                                     String semester) {

        Long count = em.createQuery(
            "SELECT COUNT(e) FROM Enrollment e " +
            "WHERE e.student.studentId = :studentId " +
            "AND e.course.courseId = :courseId " +
            "AND e.academicYear = :academicYear " +
            "AND e.semester = :semester",
            Long.class
        )
        .setParameter("studentId", studentId)
        .setParameter("courseId", courseId)
        .setParameter("academicYear", academicYear)
        .setParameter("semester", semester)
        .getSingleResult();

        return count != null && count > 0;
    }

    // Is the student enrolled in this course in ANY year or
    // semester? This is the "one course once per student" rule:
    // a student must never study the same course twice.
    public boolean isEnrolledInCourse(int studentId, int courseId) {

        Long count = em.createQuery(
            "SELECT COUNT(e) FROM Enrollment e " +
            "WHERE e.student.studentId = :studentId " +
            "AND e.course.courseId = :courseId",
            Long.class
        )
        .setParameter("studentId", studentId)
        .setParameter("courseId", courseId)
        .getSingleResult();

        return count != null && count > 0;
    }

    // Courses this student has NEVER been enrolled in, so they
    // are the only ones that can still be picked for him.
    public List<Course> getAvailableCourses(int studentId) {

        List<Course> all = em.createQuery(
            "SELECT c FROM Course c " +
            "JOIN FETCH c.department " +
            "JOIN FETCH c.teacher " +
            "ORDER BY c.courseName",
            Course.class
        ).getResultList();

        List<Enrollment> taken = em.createQuery(
            "SELECT e FROM Enrollment e " +
            "WHERE e.student.studentId = :studentId",
            Enrollment.class
        )
        .setParameter("studentId", studentId)
        .getResultList();

        Set<Integer> takenCourseIds = new HashSet<>();

        for (Enrollment enrollment : taken) {
            takenCourseIds.add(
                enrollment.getCourse().getCourseId());
        }

        List<Course> available = new ArrayList<>();

        for (Course course : all) {
            if (!takenCourseIds.contains(course.getCourseId())) {
                available.add(course);
            }
        }

        return available;
    }

    // Get all enrollments
    public List<Enrollment> getAllEnrollments() {

        return em.createQuery(
            "SELECT e FROM Enrollment e " +
            "JOIN FETCH e.student " +
            "JOIN FETCH e.course " +
            "ORDER BY e.enrollmentId DESC",
            Enrollment.class
        ).getResultList();
    }

    // Search enrollments by ANYTHING on the page: student,
    // course, teacher, departments, academic year, semester,
    // status, enrollment date (any writing), IDs, credit
    // hours, and the grade (score / letter / points) through
    // a LEFT JOIN. JOIN FETCH loads every shown relation in
    // the same query.
    public List<Enrollment> searchEnrollments(String query) {

        List<SearchQuery.Token> tokens = SearchQuery.tokens(query);
        if (tokens.isEmpty()) {
            return getAllEnrollments();
        }

        StringBuilder jpql = new StringBuilder(
            "SELECT e FROM Enrollment e "
            + "JOIN FETCH e.student s "
            + "LEFT JOIN FETCH s.department sd "
            + "JOIN FETCH e.course c "
            + "LEFT JOIN FETCH c.teacher t "
            + "LEFT JOIN FETCH c.department cd "
            + "LEFT JOIN Grade g ON g.enrollment = e "
            + "WHERE 1 = 1");
        Map<String, Object> params = new HashMap<>();

        for (int i = 0; i < tokens.size(); i++) {
            SearchQuery.Token token = tokens.get(i);
            SearchQuery.bind(params, i, token);
            jpql.append(" AND (")
                .append(SearchQuery.anyLike(i,
                    "s.fullName", "s.email", "s.phone",
                    "s.academicLevel", "sd.departmentName",
                    "c.courseName", "c.courseCode",
                    "t.fullName", "t.email",
                    "cd.departmentName", "e.academicYear",
                    "e.enrollmentStatus",
                    "g.letterGrade"))
                .append(SearchQuery.numeric(i, token,
                    new String[] {"e.enrollmentId", "s.studentId",
                        "c.courseId", "c.creditHours",
                        "t.teacherId"},
                    new String[] {"g.score", "g.gradePoints"}))
                .append(SearchQuery.date(i, token,
                    "e.enrollmentDate"))
                .append(")");
        }
        jpql.append(" ORDER BY e.enrollmentId DESC");

        var typed = em.createQuery(
            jpql.toString(), Enrollment.class);
        SearchQuery.applyParams(typed, jpql.toString(), params);
        return typed.getResultList();
    }

    // Enrollments of one student (for the edit/transfer pages).
    public List<Enrollment> getEnrollmentsByStudentId(int studentId) {

        return em.createQuery(
            "SELECT e FROM Enrollment e " +
            "JOIN FETCH e.student " +
            "JOIN FETCH e.course c " +
            "LEFT JOIN FETCH c.teacher " +
            "LEFT JOIN FETCH c.department " +
            "WHERE e.student.studentId = :studentId " +
            "ORDER BY e.academicYear, e.semester, c.courseName",
            Enrollment.class
        )
        .setParameter("studentId", studentId)
        .getResultList();
    }

    // One enrollment by ID (with student + course loaded).
    public Enrollment getEnrollmentById(int id) {

        List<Enrollment> found = em.createQuery(
            "SELECT e FROM Enrollment e " +
            "JOIN FETCH e.student " +
            "JOIN FETCH e.course c " +
            "JOIN FETCH c.teacher " +
            "WHERE e.enrollmentId = :id",
            Enrollment.class
        )
        .setParameter("id", id)
        .getResultList();

        return found.isEmpty() ? null : found.get(0);
    }

    // Update an enrollment (year, semester, status, course).
    // The caller must check the "one course once" rule first.
    public void updateEnrollment(Enrollment enrollment) {

        Enrollment existing =
            em.find(Enrollment.class, enrollment.getEnrollmentId());

        if (existing == null) {
            throw new IllegalArgumentException(
                "Enrollment not found."
            );
        }

        Course course = em.getReference(
            Course.class,
            enrollment.getCourse().getCourseId());

        existing.setCourse(course);
        existing.setAcademicYear(enrollment.getAcademicYear());
        existing.setSemester(enrollment.getSemester());
        existing.setEnrollmentStatus(
            enrollment.getEnrollmentStatus());
            notificationService.sendGradeNotification("Enrollment updated: " + existing.getStudent().getFullName() + " (id " + existing.getStudent().getStudentId() + ") " + existing.getCourse().getCourseName());
    }

    // Delete an enrollment and its grade (if any) in one
    // transaction. MySQL declares ON DELETE CASCADE on
    // Grades.Enrollment_ID; deleting the child explicitly in
    // the bean keeps the same outcome on any database and
    // never leaves an orphan grade.
    public void deleteEnrollment(int id) {

        Enrollment enrollment = em.find(Enrollment.class, id);

        if (enrollment == null) {
            return;
        }

        em.createQuery(
            "DELETE FROM Grade g "
            + "WHERE g.enrollment.enrollmentId = :eid"
        ).setParameter("eid", id).executeUpdate();

        em.remove(enrollment);
            notificationService.sendGradeNotification("Enrollment deleted: " + enrollment.getStudent().getFullName() + " (id " + enrollment.getStudent().getStudentId() + ") " + enrollment.getCourse().getCourseName());
    }

    // Fast dashboard count: COUNT in the database instead of
    // loading every row (and its joins) just to call size().
    public long countEnrollments() {
        return em.createQuery(
            "SELECT COUNT(x) FROM Enrollment x", Long.class)
            .getSingleResult();
    }
}
