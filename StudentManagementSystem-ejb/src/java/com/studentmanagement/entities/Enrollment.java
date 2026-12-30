
// ‏شرح الملف | File explanation: Enrollment - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).
package com.studentmanagement.entities;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "Enrollments",
       uniqueConstraints = @UniqueConstraint(
           name = "unique_student_course",
           columnNames = {"Student_ID", "Course_ID",
                          "Academic_Year", "Semester"}))
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Enrollment_ID")
    private int enrollmentId;

    @ManyToOne
    @JoinColumn(name = "Student_ID", nullable = false)
    private Student student;

    @ManyToOne
    @JoinColumn(name = "Course_ID", nullable = false)
    private Course course;

    @Column(name = "Academic_Year", nullable = false, length = 20)
    private String academicYear;

    @Column(name = "Semester", nullable = false, length = 30)
    private String semester;

    @Temporal(TemporalType.DATE)
    @Column(name = "Enrollment_Date", nullable = false)
    private Date enrollmentDate;

    @Column(name = "Enrollment_Status", nullable = false, length = 30)
    private String enrollmentStatus;

    // Grades.Enrollment_ID is UNIQUE, so one enrollment has at
    // most one grade. DB cascades grade removal with enrollment;
    // no JPA cascade is declared, matching the existing FK.
    @OneToOne(mappedBy = "enrollment", fetch = FetchType.LAZY)
    private Grade grade;

    public Enrollment() {
    }

    public int getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(int enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public Date getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(Date enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public String getEnrollmentStatus() {
        return enrollmentStatus;
    }

    public void setEnrollmentStatus(String enrollmentStatus) {
        this.enrollmentStatus = enrollmentStatus;
    }

    public Grade getGrade() { return grade; }
    public void setGrade(Grade grade) { this.grade = grade; }
}
