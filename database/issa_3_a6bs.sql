CREATE DATABASE IF NOT EXISTS student_management_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE student_management_db;


-- 1. Users Table
CREATE TABLE IF NOT EXISTS Users (
    User_ID INT AUTO_INCREMENT PRIMARY KEY,
    Username VARCHAR(100) NOT NULL UNIQUE,
    Password_Hash VARCHAR(255) NOT NULL,
    Role ENUM('Admin', 'Employee') NOT NULL,
    Email VARCHAR(150) NOT NULL UNIQUE
) ENGINE=InnoDB;


-- 2. Departments Table
CREATE TABLE IF NOT EXISTS Departments (
    Department_ID INT AUTO_INCREMENT PRIMARY KEY,
    Department_Name VARCHAR(150) NOT NULL,
    Department_Description TEXT
) ENGINE=InnoDB;


-- 3. Students Table
CREATE TABLE IF NOT EXISTS Students (
    Student_ID INT AUTO_INCREMENT PRIMARY KEY,
    Full_Name VARCHAR(150) NOT NULL,
    Email VARCHAR(150) NOT NULL UNIQUE,
    Phone VARCHAR(30),
    Address VARCHAR(255),
    Department_ID INT NOT NULL,
    Academic_Level VARCHAR(50),

    CONSTRAINT fk_students_department
    FOREIGN KEY (Department_ID)
    REFERENCES Departments(Department_ID)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
) ENGINE=InnoDB;


-- 4. Teachers Table
CREATE TABLE IF NOT EXISTS Teachers (
    Teacher_ID INT AUTO_INCREMENT PRIMARY KEY,
    Full_Name VARCHAR(150) NOT NULL,
    Email VARCHAR(150) NOT NULL UNIQUE,
    Phone VARCHAR(30),
    Address VARCHAR(255),
    Department_ID INT NOT NULL,

    CONSTRAINT fk_teachers_department
    FOREIGN KEY (Department_ID)
    REFERENCES Departments(Department_ID)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
) ENGINE=InnoDB;


-- 5. Courses Table
CREATE TABLE IF NOT EXISTS Courses (
    Course_ID INT AUTO_INCREMENT PRIMARY KEY,
    Course_Name VARCHAR(150) NOT NULL,
    Course_Code VARCHAR(50) NOT NULL UNIQUE,
    Credit_Hours TINYINT UNSIGNED NOT NULL,
    Department_ID INT NOT NULL,
    Teacher_ID INT NOT NULL,

    CONSTRAINT fk_courses_department
    FOREIGN KEY (Department_ID)
    REFERENCES Departments(Department_ID)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,

    CONSTRAINT fk_courses_teacher
    FOREIGN KEY (Teacher_ID)
    REFERENCES Teachers(Teacher_ID)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
) ENGINE=InnoDB;


-- 6. Enrollments Table
CREATE TABLE IF NOT EXISTS Enrollments (
    Enrollment_ID INT AUTO_INCREMENT PRIMARY KEY,
    Student_ID INT NOT NULL,
    Course_ID INT NOT NULL,
    Academic_Year VARCHAR(20) NOT NULL,
    Semester VARCHAR(30) NOT NULL,
    Enrollment_Date DATE NOT NULL,
    Enrollment_Status VARCHAR(30) NOT NULL DEFAULT 'Registered',

    CONSTRAINT fk_enrollments_student
    FOREIGN KEY (Student_ID)
    REFERENCES Students(Student_ID)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,

    CONSTRAINT fk_enrollments_course
    FOREIGN KEY (Course_ID)
    REFERENCES Courses(Course_ID)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,

    CONSTRAINT unique_student_course
    UNIQUE (Student_ID, Course_ID, Academic_Year, Semester)
) ENGINE=InnoDB;


-- 7. Grades Table
CREATE TABLE IF NOT EXISTS Grades (
    Grade_ID INT AUTO_INCREMENT PRIMARY KEY,
    Enrollment_ID INT NOT NULL UNIQUE,
    Score DECIMAL(5,2),
    Letter_Grade VARCHAR(5),
    Grade_Points DECIMAL(4,2),

    CONSTRAINT fk_grades_enrollment
    FOREIGN KEY (Enrollment_ID)
    REFERENCES Enrollments(Enrollment_ID)
    ON UPDATE CASCADE
    ON DELETE CASCADE
) ENGINE=InnoDB;


-- Initial Admin and Employee Accounts
INSERT INTO Users (Username, Password_Hash, Role, Email)
VALUES
(
    'admin',
    SHA2('Admin@123', 256),
    'Admin',
    'admin@sms.local'
),

(
    'employee',
    SHA2('Employee@123', 256),
    'Employee',
    'employee@sms.local'
);
select *from Departments;
 

SELECT
    e.Enrollment_ID,
    s.Student_ID,
    s.Full_Name,
    s.Academic_Level,
    c.Course_Name,
    t.Full_Name AS Teacher_Name
FROM Enrollments e
JOIN Students s ON e.Student_ID = s.Student_ID
JOIN Courses c ON e.Course_ID = c.Course_ID
JOIN Teachers t ON c.Teacher_ID = t.Teacher_ID
ORDER BY s.Student_ID, c.Course_Name;

ALTER TABLE Grades
MODIFY COLUMN Letter_Grade VARCHAR(30);
