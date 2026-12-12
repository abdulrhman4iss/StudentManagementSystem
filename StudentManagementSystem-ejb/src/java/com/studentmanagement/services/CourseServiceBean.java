
package com.studentmanagement.services;

import com.studentmanagement.entities.Course;
import com.studentmanagement.entities.Department;
import com.studentmanagement.entities.Teacher;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@Stateless
public class CourseServiceBean {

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
    }

    public List<Course> getAllCourses() {

        return em.createQuery(
            "SELECT c FROM Course c ORDER BY c.courseId DESC",
            Course.class
        ).getResultList();
    }

    // Search courses by name or code (substring, case-insensitive).
    public List<Course> searchCourses(String query) {

        if (query == null || query.trim().isEmpty()) {
            return getAllCourses();
        }

        String like = "%" + query.trim().toLowerCase() + "%";

        return em.createQuery(
            "SELECT c FROM Course c " +
            "WHERE LOWER(c.courseName) LIKE :like " +
            "OR LOWER(c.courseCode) LIKE :like " +
            "ORDER BY c.courseName",
            Course.class
        )
        .setParameter("like", like)
        .getResultList();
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
    }

    public void deleteCourse(int id) {

        Course course = em.find(Course.class, id);

        if (course != null) {
            em.remove(course);
        }
    }
}
