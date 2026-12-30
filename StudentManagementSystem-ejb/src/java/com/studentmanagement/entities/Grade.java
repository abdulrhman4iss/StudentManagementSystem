
// ‏شرح الملف | File explanation: Grade - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).
package com.studentmanagement.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Grades")
public class Grade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Grade_ID")
    private int gradeId;

    @OneToOne
    @JoinColumn(name = "Enrollment_ID", nullable = false, unique = true)
    private Enrollment enrollment;

    @Column(name = "Score", precision = 5, scale = 2)
    private BigDecimal score;

    @Column(name = "Letter_Grade", length = 30)
    private String letterGrade;

    @Column(name = "Grade_Points", precision = 4, scale = 2)
    private BigDecimal gradePoints;

    public Grade() {
    }

    public int getGradeId() {
        return gradeId;
    }

    public void setGradeId(int gradeId) {
        this.gradeId = gradeId;
    }

    public Enrollment getEnrollment() {
        return enrollment;
    }

    public void setEnrollment(Enrollment enrollment) {
        this.enrollment = enrollment;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public String getLetterGrade() {
        return letterGrade;
    }

    public void setLetterGrade(String letterGrade) {
        this.letterGrade = letterGrade;
    }

    public BigDecimal getGradePoints() {
        return gradePoints;
    }

    public void setGradePoints(BigDecimal gradePoints) {
        this.gradePoints = gradePoints;
    }
}
