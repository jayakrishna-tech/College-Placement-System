-- Schema mirroring college_placement_db.sql for H2 MySQL-mode tests and demo profile
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS eligibility_results;
DROP TABLE IF EXISTS company_departments;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS companies;
DROP TABLE IF EXISTS departments;

CREATE TABLE departments (
  department_id INT AUTO_INCREMENT PRIMARY KEY,
  department_name VARCHAR(120) NOT NULL,
  department_code VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS students (
  student_id INT AUTO_INCREMENT PRIMARY KEY,
  register_number VARCHAR(30) NOT NULL UNIQUE,
  student_name VARCHAR(100) NOT NULL,
  email VARCHAR(150) UNIQUE,
  department_id INT NOT NULL,
  batch_year SMALLINT NOT NULL,
  tenth_percentage DECIMAL(5,2) NOT NULL,
  twelfth_percentage DECIMAL(5,2) NOT NULL,
  cgpa DECIMAL(4,2) NOT NULL,
  active_backlogs INT NOT NULL DEFAULT 0,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_student_department FOREIGN KEY (department_id) REFERENCES departments(department_id),
  CONSTRAINT chk_tenth CHECK (tenth_percentage BETWEEN 0 AND 100),
  CONSTRAINT chk_twelfth CHECK (twelfth_percentage BETWEEN 0 AND 100),
  CONSTRAINT chk_cgpa CHECK (cgpa BETWEEN 0 AND 10)
);

CREATE TABLE IF NOT EXISTS companies (
  company_id INT AUTO_INCREMENT PRIMARY KEY,
  company_name VARCHAR(100) NOT NULL,
  job_role VARCHAR(120) NOT NULL,
  min_tenth DECIMAL(5,2) NOT NULL DEFAULT 0,
  min_twelfth DECIMAL(5,2) NOT NULL DEFAULT 0,
  min_cgpa DECIMAL(4,2) NOT NULL DEFAULT 0,
  max_active_backlogs INT NOT NULL DEFAULT 0,
  criteria_notes VARCHAR(255),
  CONSTRAINT chk_company_marks CHECK (min_tenth BETWEEN 0 AND 100 AND min_twelfth BETWEEN 0 AND 100),
  CONSTRAINT chk_company_cgpa CHECK (min_cgpa BETWEEN 0 AND 10)
);

CREATE TABLE IF NOT EXISTS company_departments (
  company_id INT NOT NULL,
  department_id INT NOT NULL,
  PRIMARY KEY (company_id, department_id),
  FOREIGN KEY (company_id) REFERENCES companies(company_id) ON DELETE CASCADE,
  FOREIGN KEY (department_id) REFERENCES departments(department_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS eligibility_results (
  result_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  student_id INT NOT NULL,
  company_id INT NOT NULL,
  eligibility_status VARCHAR(20) NOT NULL,
  rejection_reason VARCHAR(500) NULL,
  checked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_student_company UNIQUE (student_id, company_id),
  FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
  FOREIGN KEY (company_id) REFERENCES companies(company_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS users (
  user_id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(60) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(150) NULL,
  role VARCHAR(20) NOT NULL,
  student_id INT NULL UNIQUE,
  enabled BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_user_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);
