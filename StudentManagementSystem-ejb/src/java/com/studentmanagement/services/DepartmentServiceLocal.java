package com.studentmanagement.services;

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
}