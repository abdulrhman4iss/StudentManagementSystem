
package com.studentmanagement.services;

import com.studentmanagement.entities.Department;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class DepartmentServiceBean implements DepartmentServiceLocal {

    @PersistenceContext(unitName = "StudentManagementPU")
    private EntityManager em;

    @Override
    public void addDepartment(Department department) {
        em.persist(department);
    }

    @Override
    public List<Department> getAllDepartments() {
        return em.createQuery(
            "SELECT d FROM Department d", Department.class
        ).getResultList();
    }

    // Search departments by name (substring, case-insensitive).
    @Override
    public List<Department> searchDepartments(String query) {

        if (query == null || query.trim().isEmpty()) {
            return getAllDepartments();
        }

        String like = "%" + query.trim().toLowerCase() + "%";

        return em.createQuery(
            "SELECT d FROM Department d " +
            "WHERE LOWER(d.departmentName) LIKE :like " +
            "ORDER BY d.departmentName",
            Department.class
        )
        .setParameter("like", like)
        .getResultList();
    }

    @Override
    public Department getDepartmentById(int id) {
        return em.find(Department.class, id);
    }

    @Override
    public void updateDepartment(int id, String name, String description) {

        Department department = em.find(Department.class, id);

        if (department != null) {
            department.setDepartmentName(name);
            department.setDescription(description);
        }
    }

    @Override
    public int[] countLinked(int departmentId) {

        long students = em.createQuery(
            "SELECT COUNT(s) FROM Student s "
            + "WHERE s.department.departmentId = :deptId",
            Long.class
        ).setParameter("deptId", departmentId).getSingleResult();

        long teachers = em.createQuery(
            "SELECT COUNT(t) FROM Teacher t "
            + "WHERE t.department.departmentId = :deptId",
            Long.class
        ).setParameter("deptId", departmentId).getSingleResult();

        long courses = em.createQuery(
            "SELECT COUNT(c) FROM Course c "
            + "WHERE c.department.departmentId = :deptId",
            Long.class
        ).setParameter("deptId", departmentId).getSingleResult();

        return new int[]{
            (int) students, (int) teachers, (int) courses
        };
    }

    @Override
    public void deleteDepartment(int id) {

        Department department = em.find(Department.class, id);

        if (department != null) {
            em.remove(department);
        }
    }
}
