
// ‏شرح الملف | File explanation: DepartmentServiceBean - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).
package com.studentmanagement.services;

import com.studentmanagement.entities.Course;
import com.studentmanagement.entities.Department;
import com.studentmanagement.entities.Teacher;
import jakarta.ejb.Stateless;
import jakarta.ejb.EJB;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class DepartmentServiceBean {

    @EJB
    private GradeNotificationServiceBean notificationService;

    @PersistenceContext(unitName = "StudentManagementPU")
    private EntityManager em;

    public void addDepartment(Department department) {
        em.persist(department);
            notificationService.sendGradeNotification("Department added: " + department.getDepartmentName() + " (id " + department.getDepartmentId() + ")");
    }

    public List<Department> getAllDepartments() {
        return em.createQuery(
            "SELECT d FROM Department d", Department.class
        ).getResultList();
    }

    // Search departments by ANYTHING: name, ID, description,
    // and - through EXISTS subqueries - their students,
    // teachers and courses.
    public List<Department> searchDepartments(String query) {

        List<SearchQuery.Token> tokens = SearchQuery.tokens(query);
        if (tokens.isEmpty()) {
            return getAllDepartments();
        }

        StringBuilder jpql = new StringBuilder(
            "SELECT d FROM Department d WHERE 1 = 1");
        Map<String, Object> params = new HashMap<>();

        for (int i = 0; i < tokens.size(); i++) {
            SearchQuery.Token token = tokens.get(i);
            SearchQuery.bind(params, i, token);
            jpql.append(" AND (")
                .append(SearchQuery.anyLike(i,
                    "d.departmentName", "d.description"))
                .append(SearchQuery.numeric(i, token,
                    new String[] {"d.departmentId"}, null))
                .append(" OR EXISTS (SELECT s FROM Student s "
                    + "WHERE s.department = d AND (")
                .append(SearchQuery.anyLike(i,
                    "s.fullName", "s.email", "s.phone",
                    "s.academicLevel"))
                .append(SearchQuery.numeric(i, token,
                    new String[] {"s.studentId"}, null))
                .append(")) OR EXISTS (SELECT t FROM Teacher t "
                    + "WHERE t.department = d AND (")
                .append(SearchQuery.anyLike(i,
                    "t.fullName", "t.email", "t.phone"))
                .append(SearchQuery.numeric(i, token,
                    new String[] {"t.teacherId"}, null))
                .append(")) OR EXISTS (SELECT c FROM Course c "
                    + "WHERE c.department = d AND (")
                .append(SearchQuery.anyLike(i,
                    "c.courseName", "c.courseCode"))
                .append(SearchQuery.numeric(i, token,
                    new String[] {"c.courseId", "c.creditHours"},
                    null))
                .append(")))");
        }
        jpql.append(" ORDER BY d.departmentName");

        var typed = em.createQuery(
            jpql.toString(), Department.class);
        SearchQuery.applyParams(typed, jpql.toString(), params);
        return typed.getResultList();
    }

    public Department getDepartmentById(int id) {
        return em.find(Department.class, id);
    }

    public void updateDepartment(int id, String name, String description) {

        Department department = em.find(Department.class, id);

        if (department != null) {
            department.setDepartmentName(name);
            department.setDescription(description);
        }
            notificationService.sendGradeNotification("Department updated: " + name + " (id " + id + ")");
    }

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

    public void deleteDepartment(int id) {

        Department department = em.find(Department.class, id);

        if (department == null) {
            return;
        }

        // Students/Teachers/Courses FKs are RESTRICT.
        int[] linked = countLinked(id);
        if (linked[0] > 0 || linked[1] > 0 || linked[2] > 0) {
            throw new IllegalArgumentException(
                "Cannot delete this department: it still has "
                + linked[0] + " student(s), " + linked[1]
                + " teacher(s) and " + linked[2] + " course(s). "
                + "\u2014 \u0644\u0627 \u064a\u0645\u0643\u0646 \u062d\u0630\u0641 \u0647\u0630\u0627 \u0627\u0644\u0642\u0633\u0645: "
                + "\u0645\u0627 \u0632\u0627\u0644 \u0645\u0631\u062a\u0628\u0637\u064b\u0627 \u0628\u0640 "
                + linked[0] + " \u0637\u0627\u0644\u0628\u060c " + linked[1]
                + " \u0623\u0633\u062a\u0627\u0630\u060c " + linked[2] + " \u0643\u0648\u0631\u0633.");
        }

        em.remove(department);
            notificationService.sendGradeNotification("Department deleted: " + department.getDepartmentName() + " (id " + id + ")");
    }

    // Validate course rows BEFORE saving anything, so a bad row
    // (duplicate code, missing teacher) never leaves a
    // half-saved department behind.
    private void validateNewCourses(List<Course> courses) {

        if (courses == null) {
            return;
        }

        Set<String> seenCodes = new HashSet<>();

        for (Course course : courses) {

            String code = course.getCourseCode() == null
                ? "" : course.getCourseCode().trim();

            if (!seenCodes.add(code.toLowerCase())) {
                throw new IllegalArgumentException(
                    "Course code \"" + code + "\" is repeated "
                    + "in the list. Each course needs its own "
                    + "code. Nothing was saved. "
                    + "\u2014 \u0631\u0645\u0632 \u0627\u0644\u0645\u0627\u062f\u0629 \"" + code
                    + "\" \u0645\u0643\u0631\u0631 \u0641\u064a \u0627\u0644\u0642\u0627\u0626\u0645\u0629. "
                    + "\u0644\u0643\u0644 \u0645\u0627\u062f\u0629 \u0631\u0645\u0632\u0647\u0627 \u0627\u0644\u062e\u0627\u0635. "
                    + "\u0644\u0645 \u064a\u062a\u0645 \u062d\u0641\u0638 \u0634\u064a\u0621.");
            }

            Long existing = em.createQuery(
                "SELECT COUNT(c) FROM Course c "
                + "WHERE LOWER(c.courseCode) = :code",
                Long.class
            )
            .setParameter("code", code.toLowerCase())
            .getSingleResult();

            if (existing > 0) {
                throw new IllegalArgumentException(
                    "Course code \"" + code + "\" already "
                    + "exists. Choose a different code. "
                    + "Nothing was saved. "
                    + "\u2014 \u0631\u0645\u0632 \u0627\u0644\u0645\u0627\u062f\u0629 \"" + code
                    + "\" \u0645\u0648\u062c\u0648\u062f \u0645\u0633\u0628\u0642\u064b\u0627. "
                    + "\u0627\u062e\u062a\u0631 \u0631\u0645\u0632\u064b\u0627 \u0622\u062e\u0631. "
                    + "\u0644\u0645 \u064a\u062a\u0645 \u062d\u0641\u0638 \u0634\u064a\u0621.");
            }

            int teacherId = course.getTeacher() == null
                ? 0 : course.getTeacher().getTeacherId();

            if (em.find(Teacher.class, teacherId) == null) {
                throw new IllegalArgumentException(
                    "Please choose a teacher for course \""
                    + course.getCourseName() + "\". "
                    + "Nothing was saved. "
                    + "\u2014 \u0627\u062e\u062a\u0631 \u0623\u0633\u062a\u0627\u0630\u064b\u0627 \u0644\u0644\u0645\u0627\u062f\u0629 \""
                    + course.getCourseName()
                    + "\". \u0644\u0645 \u064a\u062a\u0645 \u062d\u0641\u0638 \u0634\u064a\u0621.");
            }
        }
    }

    private void persistCourses(
            Department department, List<Course> courses) {

        if (courses == null) {
            return;
        }

        for (Course course : courses) {
            course.setDepartment(department);
            course.setTeacher(em.getReference(
                Teacher.class,
                course.getTeacher().getTeacherId()));
            em.persist(course);
        }
    }

    public Department addDepartmentWithCourses(
            Department department, List<Course> courses) {

        validateNewCourses(courses);

        em.persist(department);
        em.flush();

        persistCourses(department, courses);

notificationService.sendGradeNotification("Department added: " + department.getDepartmentName() + " (id " + department.getDepartmentId() + ")");
        return department;
    }

    public void updateDepartmentWithCourses(
            int id, String name, String description,
            List<Course> newCourses) {

        Department department = em.find(Department.class, id);

        if (department == null) {
            throw new IllegalArgumentException(
                "Department not found. Nothing was saved. "
                + "\u2014 \u0627\u0644\u0642\u0633\u0645 \u063a\u064a\u0631 \u0645\u0648\u062c\u0648\u062f. "
                + "\u0644\u0645 \u064a\u062a\u0645 \u062d\u0641\u0638 \u0634\u064a\u0621.");
        }

        validateNewCourses(newCourses);

        department.setDepartmentName(name);
        department.setDescription(description);

        persistCourses(department, newCourses);
            notificationService.sendGradeNotification("Department updated: " + name + " (id " + id + ")");
    }

    // Fast dashboard count: COUNT in the database instead of
    // loading every row (and its joins) just to call size().
    public long countDepartments() {
        return em.createQuery(
            "SELECT COUNT(x) FROM Department x", Long.class)
            .getSingleResult();
    }
}
