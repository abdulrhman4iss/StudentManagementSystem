package com.studentmanagement.services;

import com.studentmanagement.entities.Course;
import com.studentmanagement.entities.Department;
import jakarta.ejb.Local;
import java.util.List;

@Local
public interface DepartmentServiceLocal {

    void addDepartment(Department department);

    List<Department> getAllDepartments();

    /**
     * Search departments by name (substring, case-insensitive).
     * An empty query returns all departments.
     */
    List<Department> searchDepartments(String query);

    Department getDepartmentById(int id);

    void updateDepartment(int id, String name, String description);

    /**
     * Counts the rows still linked to a department, in order:
     * students, teachers, courses. Used to explain why a
     * department cannot be deleted (all links are RESTRICT).
     */
    int[] countLinked(int departmentId);

    void deleteDepartment(int id);

    /**
     * Create a department together with its courses (مواد القسم)
     * in ONE transaction. Every course is validated first
     * (duplicate code inside the list or against the database,
     * teacher must exist): if anything is wrong, nothing is
     * saved and an IllegalArgumentException with a bilingual
     * message is thrown.
     */
    Department addDepartmentWithCourses(
        Department department, List<Course> courses);

    /**
     * Update a department and add new courses to it in ONE
     * transaction, with the same validation as above.
     */
    void updateDepartmentWithCourses(
        int id, String name, String description,
        List<Course> newCourses);
}