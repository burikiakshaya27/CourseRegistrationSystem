CREATE DATABASE IF NOT EXISTS course_registration;
USE course_registration;

-- Tables are also created automatically when the web application starts.
CREATE TABLE IF NOT EXISTS students (
  id INT PRIMARY KEY, name VARCHAR(100) NOT NULL, department VARCHAR(60) NOT NULL
);
CREATE TABLE IF NOT EXISTS courses (
  code VARCHAR(20) PRIMARY KEY, title VARCHAR(120) NOT NULL, capacity INT NOT NULL CHECK (capacity > 0)
);
CREATE TABLE IF NOT EXISTS registrations (
  student_id INT NOT NULL, course_code VARCHAR(20) NOT NULL,
  registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY(student_id, course_code),
  FOREIGN KEY(student_id) REFERENCES students(id) ON DELETE CASCADE,
  FOREIGN KEY(course_code) REFERENCES courses(code) ON DELETE CASCADE
);
