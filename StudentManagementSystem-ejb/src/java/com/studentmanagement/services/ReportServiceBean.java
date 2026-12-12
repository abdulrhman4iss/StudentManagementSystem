
package com.studentmanagement.services;

import com.studentmanagement.entities.Student;
import com.studentmanagement.entities.Grade;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@Stateless
public class ReportServiceBean {

    @PersistenceContext(unitName = "StudentManagementPU")
    private EntityManager em;

    // GPA / average always come from GradeServiceBean, the single
    // source of truth, so admin reports and employee results can
    // never disagree (and NULL stored points fall back to the
    // points derived from the Score).
    @EJB
    private GradeServiceBean gradeService;

    // Get all students for GPA report
    public List<Student> getAllStudents() {

        return em.createQuery(
            "SELECT s FROM Student s ORDER BY s.studentId",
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
            "JOIN FETCH g.enrollment e " +
            "JOIN FETCH e.course c " +
            "JOIN FETCH c.teacher " +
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
