
package com.studentmanagement.services;

import com.studentmanagement.entities.Teacher;
import com.studentmanagement.entities.Department;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@Stateless
public class TeacherServiceBean {

    @PersistenceContext(unitName = "StudentManagementPU")
    private EntityManager em;

    public void addTeacher(Teacher teacher) {

        int departmentId =
            teacher.getDepartment().getDepartmentId();

        Department department =
            em.getReference(Department.class, departmentId);

        teacher.setDepartment(department);

        em.persist(teacher);
    }

    public List<Teacher> getAllTeachers() {

        return em.createQuery(
            "SELECT t FROM Teacher t ORDER BY t.teacherId DESC",
            Teacher.class
        ).getResultList();
    }

    // Search teachers by full name (substring, case-insensitive).
    public List<Teacher> searchTeachers(String query) {

        if (query == null || query.trim().isEmpty()) {
            return getAllTeachers();
        }

        String like = "%" + query.trim().toLowerCase() + "%";

        return em.createQuery(
            "SELECT t FROM Teacher t " +
            "WHERE LOWER(t.fullName) LIKE :like " +
            "ORDER BY t.fullName",
            Teacher.class
        )
        .setParameter("like", like)
        .getResultList();
    }

    // Teachers of one department (department details page).
    public List<Teacher> getTeachersByDepartmentId(int departmentId) {
        return em.createQuery(
            "SELECT t FROM Teacher t " +
            "WHERE t.department.departmentId = :deptId " +
            "ORDER BY t.fullName",
            Teacher.class
        )
        .setParameter("deptId", departmentId)
        .getResultList();
    }

    public Teacher getTeacherById(int id) {

        return em.find(Teacher.class, id);
    }

    public void updateTeacher(Teacher teacher) {

        int departmentId =
            teacher.getDepartment().getDepartmentId();

        Department department =
            em.getReference(Department.class, departmentId);

        teacher.setDepartment(department);

        em.merge(teacher);
    }

    /** Number of courses this teacher still teaches. */
    public long countCoursesByTeacher(int teacherId) {
        return em.createQuery(
            "SELECT COUNT(c) FROM Course c "
            + "WHERE c.teacher.teacherId = :tid",
            Long.class
        ).setParameter("tid", teacherId).getSingleResult();
    }

    public void deleteTeacher(int id) {

        Teacher teacher = em.find(Teacher.class, id);

        if (teacher != null) {
            em.remove(teacher);
        }
    }
}
