-- Additive migration for Spring Security authentication.
-- Does NOT modify or delete departments, students, companies,
-- company_departments, or eligibility_results.

USE college_placement_db;

CREATE TABLE IF NOT EXISTS users (
  user_id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(60) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(150) NULL,
  role ENUM('ADMIN', 'STUDENT') NOT NULL,
  student_id INT NULL UNIQUE,
  enabled TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_user_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);
