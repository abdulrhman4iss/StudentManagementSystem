
// ‏شرح الملف | File explanation: GradeServiceBean - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

// Doctor requirement (Transactions + weighted GPA): class-level
// @TransactionAttribute(REQUIRED) makes every method run in one
// container-managed transaction (commit on success, rollback on error).
package com.studentmanagement.services;

import com.studentmanagement.entities.Grade;
import com.studentmanagement.entities.Enrollment;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Single source of truth for everything about grades.
 *
 * Letter scale (fine 4.0 scale from the design document,
 * section 6.7 GPA Calculation — matches the document's worked
 * example exactly: 90 -> 4.0, 85 -> 3.7, 80 -> 3.3):
 *   90-100 = A  = 4.0, 85-89 = A- = 3.7, 80-84 = B+ = 3.3,
 *   75-79  = B  = 3.0, 70-74 = B- = 2.7, 65-69 = C+ = 2.3,
 *   60-64  = C  = 2.0, 50-59 = D  = 1.0, below 50 = F = 0.0.
 *
 * Letter Grade and Grade Points are ALWAYS derived from the Score
 * here (letterForScore / pointsForScore) and stored on the Grade.
 * The GPA / average calculations also fall back to deriving the
 * points from the Score when an old row has NULL grade points,
 * so GPA and average never come out empty.
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class GradeServiceBean {

    @PersistenceContext(unitName = "StudentManagementPU")
    private EntityManager em;

    @EJB
    private GradeNotificationServiceBean gradeNotificationService;

    /** Letter grade for a score (fine scale, see class comment). */
    public static String letterForScore(BigDecimal score) {
        if (score == null) {
            return null;
        }
        if (score.compareTo(new BigDecimal("90")) >= 0) {
            return "A";
        } else if (score.compareTo(new BigDecimal("85")) >= 0) {
            return "A-";
        } else if (score.compareTo(new BigDecimal("80")) >= 0) {
            return "B+";
        } else if (score.compareTo(new BigDecimal("75")) >= 0) {
            return "B";
        } else if (score.compareTo(new BigDecimal("70")) >= 0) {
            return "B-";
        } else if (score.compareTo(new BigDecimal("65")) >= 0) {
            return "C+";
        } else if (score.compareTo(new BigDecimal("60")) >= 0) {
            return "C";
        } else if (score.compareTo(new BigDecimal("50")) >= 0) {
            return "D";
        } else {
            return "F";
        }
    }

    /** Grade points (fine 4.0 scale) for a score. */
    public static BigDecimal pointsForScore(BigDecimal score) {
        if (score == null) {
            return null;
        }
        if (score.compareTo(new BigDecimal("90")) >= 0) {
            return new BigDecimal("4.00");
        } else if (score.compareTo(new BigDecimal("85")) >= 0) {
            return new BigDecimal("3.70");
        } else if (score.compareTo(new BigDecimal("80")) >= 0) {
            return new BigDecimal("3.30");
        } else if (score.compareTo(new BigDecimal("75")) >= 0) {
            return new BigDecimal("3.00");
        } else if (score.compareTo(new BigDecimal("70")) >= 0) {
            return new BigDecimal("2.70");
        } else if (score.compareTo(new BigDecimal("65")) >= 0) {
            return new BigDecimal("2.30");
        } else if (score.compareTo(new BigDecimal("60")) >= 0) {
            return new BigDecimal("2.00");
        } else if (score.compareTo(new BigDecimal("50")) >= 0) {
            return new BigDecimal("1.00");
        } else {
            return new BigDecimal("0.00");
        }
    }

    // Calculate Letter Grade and Grade Points automatically
    private void calculateGrade(Grade grade) {

        BigDecimal score = grade.getScore();

        if (score == null ||
            score.compareTo(BigDecimal.ZERO) < 0 ||
            score.compareTo(new BigDecimal("100")) > 0) {

            throw new IllegalArgumentException(
                "Score must be between 0 and 100."
            );
        }

        grade.setLetterGrade(letterForScore(score));
        grade.setGradePoints(pointsForScore(score));
    }

    // Points of one grade, ALWAYS derived from the Score via
    // the current scale. Stored Grade Points may be stale (old
    // rows saved under the previous coarse scale); deriving here
    // makes every GPA recompute on the new fine scale at once,
    // while the stored letter/points refresh on the next save.
    private static double pointsOf(Grade grade) {
        BigDecimal derived = pointsForScore(grade.getScore());
        return derived == null ? 0 : derived.doubleValue();
    }

    // Get all courses registered by a specific student.
    // ONE row per course: if the student somehow has the same
    // course registered more than once (old data), only the
    // latest enrollment is returned, so a course never appears
    // twice on the grade-entry page.
    public List<Enrollment> getEnrollmentsByStudentId(int studentId) {

        List<Enrollment> all = em.createQuery(
            "SELECT e FROM Enrollment e " +
            "JOIN FETCH e.student " +
            "JOIN FETCH e.course c " +
            "JOIN FETCH c.teacher " +
            "WHERE e.student.studentId = :studentId " +
            "ORDER BY e.enrollmentId DESC",
            Enrollment.class
        )
        .setParameter("studentId", studentId)
        .getResultList();

        Map<Integer, Enrollment> onePerCourse = new LinkedHashMap<>();

        for (Enrollment enrollment : all) {
            int courseId = enrollment.getCourse().getCourseId();
            // First hit is the latest enrollment (DESC order).
            if (!onePerCourse.containsKey(courseId)) {
                onePerCourse.put(courseId, enrollment);
            }
        }

        List<Enrollment> result = new ArrayList<>(onePerCourse.values());

        // Show in course-name order on the page.
        result.sort((a, b) -> a.getCourse().getCourseName()
                .compareToIgnoreCase(b.getCourse().getCourseName()));

        return result;
    }

    // All enrollments of a student (no de-duplication), ordered by
    // term then course name. Used by the result-details pages,
    // which group them by Academic Year + Semester.
    public List<Enrollment> getAllEnrollmentsByStudentId(int studentId) {

        return em.createQuery(
            "SELECT e FROM Enrollment e " +
            "JOIN FETCH e.student " +
            "JOIN FETCH e.course c " +
            "JOIN FETCH c.teacher " +
            "WHERE e.student.studentId = :studentId " +
            "ORDER BY e.academicYear, e.semester, c.courseName",
            Enrollment.class
        )
        .setParameter("studentId", studentId)
        .getResultList();
    }

    // Save grades for multiple courses
    // One grade per Enrollment
    public void saveGrades(List<Grade> grades) {
        java.util.List<String> changedScores = new java.util.ArrayList<>();

        for (Grade grade : grades) {

            if (grade.getEnrollment() == null) {
                throw new IllegalArgumentException(
                    "Enrollment is required."
                );
            }

            int enrollmentId =
                grade.getEnrollment().getEnrollmentId();

            Enrollment enrollment =
                em.find(Enrollment.class, enrollmentId);

            if (enrollment == null) {
                throw new IllegalArgumentException(
                    "Enrollment not found: " + enrollmentId
                );
            }

            // Calculate automatically before saving
            calculateGrade(grade);

            List<Grade> existingGrades = em.createQuery(
                "SELECT g FROM Grade g " +
                "WHERE g.enrollment.enrollmentId = :enrollmentId",
                Grade.class
            )
            .setParameter("enrollmentId", enrollmentId)
            .getResultList();

            if (existingGrades.isEmpty()) {

                grade.setEnrollment(enrollment);
                em.persist(grade);
                changedScores.add(enrollment.getCourse().getCourseName() + ": " + grade.getScore() + " (" + grade.getLetterGrade() + ")");

            } else {

                // Update existing grade instead of duplicating it
                Grade existing = existingGrades.get(0);
                boolean scoreChanged = !java.util.Objects.equals(existing.getScore(), grade.getScore());
                existing.setScore(grade.getScore());
                if (scoreChanged) changedScores.add(enrollment.getCourse().getCourseName() + ": " + grade.getScore() + " (" + grade.getLetterGrade() + ")");

                calculateGrade(existing);
            }
        }

        if (!changedScores.isEmpty()) {
            Enrollment first = em.find(Enrollment.class,
                grades.get(0).getEnrollment().getEnrollmentId());
            String studentName = first != null && first.getStudent() != null
                ? first.getStudent().getFullName() : "";
            int studentId = first != null && first.getStudent() != null
                ? first.getStudent().getStudentId() : 0;
            String scores = String.join(", ", changedScores);
            gradeNotificationService.sendGradeNotification(
                "Grades saved: " + studentName + " (id " + studentId
                + ") changed: score " + scores);
        }
    }

    // Get all grades
    public List<Grade> getAllGrades() {

        return em.createQuery(
            "SELECT g FROM Grade g " +
            "JOIN FETCH g.enrollment e " +
            "JOIN FETCH e.student " +
            "JOIN FETCH e.course c " +
            "JOIN FETCH c.teacher " +
            "ORDER BY e.student.fullName, c.courseName, e.enrollmentId",
            Grade.class
        ).getResultList();
    }

    // Search grades by ANYTHING on the page: student, course,
    // teacher, departments, academic year, semester, status,
    // enrollment date, score, letter grade, grade points and
    // every ID. JOIN FETCH loads the whole chain at once.
    public List<Grade> searchGrades(String query) {

        List<SearchQuery.Token> tokens = SearchQuery.tokens(query);
        if (tokens.isEmpty()) {
            return getAllGrades();
        }

        StringBuilder jpql = new StringBuilder(
            "SELECT g FROM Grade g "
            + "JOIN FETCH g.enrollment e "
            + "JOIN FETCH e.student s "
            + "LEFT JOIN FETCH s.department sd "
            + "JOIN FETCH e.course c "
            + "LEFT JOIN FETCH c.teacher t "
            + "LEFT JOIN FETCH c.department cd "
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
                    new String[] {"g.gradeId", "e.enrollmentId",
                        "s.studentId", "c.courseId",
                        "c.creditHours", "t.teacherId"},
                    new String[] {"g.score", "g.gradePoints"}))
                .append(SearchQuery.date(i, token,
                    "e.enrollmentDate"))
                .append(")");
        }
        jpql.append(
            " ORDER BY s.fullName, c.courseName, e.enrollmentId");

        var typed = em.createQuery(jpql.toString(), Grade.class);
        SearchQuery.applyParams(typed, jpql.toString(), params);
        return typed.getResultList();
    }

    // Get one grade by ID
    public Grade getGradeById(int id) {

        List<Grade> grades = em.createQuery(
            "SELECT g FROM Grade g " +
            "JOIN FETCH g.enrollment e " +
            "JOIN FETCH e.student " +
            "JOIN FETCH e.course c " +
            "JOIN FETCH c.teacher " +
            "WHERE g.gradeId = :id",
            Grade.class
        )
        .setParameter("id", id)
        .getResultList();

        return grades.isEmpty() ? null : grades.get(0);
    }

    // Get all grades for a specific student
    public List<Grade> getGradesByStudentId(int studentId) {

        return em.createQuery(
            "SELECT g FROM Grade g " +
            "JOIN FETCH g.enrollment e " +
            "JOIN FETCH e.student " +
            "JOIN FETCH e.course c " +
            "JOIN FETCH c.teacher " +
            "WHERE e.student.studentId = :studentId " +
            "ORDER BY c.courseName, e.enrollmentId",
            Grade.class
        )
        .setParameter("studentId", studentId)
        .getResultList();
    }

    // Update grade and recalculate Letter Grade and Grade Points
    public void updateGrade(Grade grade) {

        Grade existing = em.find(
            Grade.class,
            grade.getGradeId()
        );

        if (existing == null) {
            throw new IllegalArgumentException(
                "Grade not found."
            );
        }

        existing.setScore(grade.getScore());

        // Important: recalculate after editing
        calculateGrade(existing);

        gradeNotificationService.sendGradeNotification(
            "Grade updated: " + existing.getEnrollment().getStudent().getFullName()
            + " (id " + existing.getEnrollment().getStudent().getStudentId() + ") "
            + existing.getEnrollment().getCourse().getCourseName()
            + ", score " + existing.getScore()
            + " (" + existing.getLetterGrade() + ")");
    }

    // Weighted GPA (4.0 scale, weighted by Credit Hours) for a
    // list of grades. Grades without a Score are ignored; grades
    // with NULL stored points use the points derived from Score.
    public double calculateGPA(List<Grade> grades) {

        double totalPoints = 0;
        double totalHours = 0;

        if (grades != null) {
            for (Grade grade : grades) {

                if (grade.getScore() == null ||
                    grade.getEnrollment() == null ||
                    grade.getEnrollment().getCourse() == null) {
                    continue;
                }

                double hours =
                    grade.getEnrollment()
                         .getCourse()
                         .getCreditHours();

                // Zero/negative hours carry no weight.
                if (hours <= 0) {
                    continue;
                }

                totalPoints += pointsOf(grade) * hours;
                totalHours += hours;
            }
        }

        if (totalHours == 0) {
            return 0;
        }

        return totalPoints / totalHours;
    }

    // Total credit hours behind a weighted GPA (graded
    // courses with positive hours only).
    public int totalCreditHours(List<Grade> grades) {
        int total = 0;
        if (grades != null) {
            for (Grade grade : grades) {
                if (grade.getScore() == null ||
                    grade.getEnrollment() == null ||
                    grade.getEnrollment().getCourse() == null) {
                    continue;
                }
                int hours = grade.getEnrollment()
                    .getCourse().getCreditHours();
                if (hours > 0) {
                    total += hours;
                }
            }
        }
        return total;
    }

    // Calculate weighted GPA using course credit hours
    public double calculateGPA(int studentId) {
        return calculateGPA(getGradesByStudentId(studentId));
    }

    // Average score out of 100 for a list of grades.
    public double calculateAverageScore(List<Grade> grades) {

        double totalScore = 0;
        int count = 0;

        if (grades != null) {
            for (Grade grade : grades) {

                if (grade.getScore() != null) {
                    totalScore += grade.getScore().doubleValue();
                    count++;
                }
            }
        }

        if (count == 0) {
            return 0;
        }

        return totalScore / count;
    }

    // Calculate average score out of 100
    public double calculateAverageScore(int studentId) {
        return calculateAverageScore(getGradesByStudentId(studentId));
    }

    // Fast dashboard count: COUNT in the database instead of
    // loading every row (and its joins) just to call size().
    public long countGrades() {
        return em.createQuery(
            "SELECT COUNT(x) FROM Grade x", Long.class)
            .getSingleResult();
    }
}
