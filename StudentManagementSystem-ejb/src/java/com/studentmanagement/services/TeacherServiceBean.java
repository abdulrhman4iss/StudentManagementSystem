
package com.studentmanagement.services;

import com.studentmanagement.entities.Teacher;
import com.studentmanagement.entities.Department;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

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

    // Search teachers by ANYTHING: name, ID, email, phone,
    // address, department, and - through EXISTS subqueries -
    // the courses they teach and the students in them.
    public List<Teacher> searchTeachers(String query) {

        List<SearchQuery.Token> tokens = SearchQuery.tokens(query);
        if (tokens.isEmpty()) {
            return getAllTeachers();
        }

        StringBuilder jpql = new StringBuilder(
            "SELECT t FROM Teacher t "
            + "LEFT JOIN FETCH t.department d WHERE 1 = 1");
        Map<String, Object> params = new HashMap<>();

        for (int i = 0; i < tokens.size(); i++) {
            SearchQuery.Token token = tokens.get(i);
            SearchQuery.bind(params, i, token);
            jpql.append(" AND (")
                .append(SearchQuery.anyLike(i,
                    "t.fullName", "t.email", "t.phone",
                    "t.address", "d.departmentName",
                    "d.description"))
                .append(SearchQuery.numeric(i, token,
                    new String[] {"t.teacherId", "d.departmentId"},
                    null))
                .append(" OR EXISTS (SELECT c FROM Course c "
                    + "JOIN c.department cd "
                    + "WHERE c.teacher = t AND (")
                .append(SearchQuery.anyLike(i,
                    "c.courseName", "c.courseCode",
                    "cd.departmentName"))
                .append(SearchQuery.numeric(i, token,
                    new String[] {"c.courseId", "c.creditHours"},
                    null))
                .append(")) OR EXISTS (SELECT e FROM Enrollment e "
                    + "JOIN e.course c JOIN e.student s "
                    + "WHERE c.teacher = t AND (")
                .append(SearchQuery.anyLike(i,
                    "s.fullName", "s.email", "e.academicYear",
                    "e.enrollmentStatus"))
                .append(SearchQuery.numeric(i, token,
                    new String[] {"s.studentId", "e.enrollmentId"},
                    null))
                .append(SearchQuery.date(i, token,
                    "e.enrollmentDate"))
                .append(")))");
        }
        jpql.append(" ORDER BY t.fullName");

        var typed = em.createQuery(jpql.toString(), Teacher.class);
        SearchQuery.applyParams(typed, jpql.toString(), params);
        return typed.getResultList();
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

    // Fast dashboard count: COUNT in the database instead of
    // loading every row (and its joins) just to call size().
    public long countTeachers() {
        return em.createQuery(
            "SELECT COUNT(x) FROM Teacher x", Long.class)
            .getSingleResult();
    }
}
