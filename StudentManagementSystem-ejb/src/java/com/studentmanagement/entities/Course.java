
// ‏شرح الملف | File explanation: Course - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).
package com.studentmanagement.entities;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "Courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Course_ID")
    private int courseId;

    @Column(name = "Course_Name", nullable = false, length = 150)
    private String courseName;

    @Column(name = "Course_Code", nullable = false, unique = true, length = 50)
    private String courseCode;

    @Column(name = "Credit_Hours", nullable = false)
    private int creditHours;

    @ManyToOne
    @JoinColumn(name = "Department_ID", nullable = false)
    private Department department;

    @ManyToOne
    @JoinColumn(name = "Teacher_ID", nullable = false)
    private Teacher teacher;

    // Inverse side of Enrollments.Course_ID (RESTRICT).
    @OneToMany(mappedBy = "course", fetch = FetchType.LAZY)
    private List<Enrollment> enrollments;

    public Course() {
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public int getCreditHours() {
        return creditHours;
    }

    public void setCreditHours(int creditHours) {
        this.creditHours = creditHours;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    public List<Enrollment> getEnrollments() { return enrollments; }
    public void setEnrollments(List<Enrollment> enrollments) {
        this.enrollments = enrollments;
    }
}
