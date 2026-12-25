# College Placement Eligibility Management System

A full-stack Java 21 / Spring Boot 3.4 web application implementing OOP and SOLID principles to manage college placement eligibility against the existing MySQL database (`college_placement_db`).

## Technology Stack

- **Backend**: Java 21 LTS, Spring Boot 3.4.5, Spring MVC, Spring Data JPA / Hibernate, Spring Security 6, Maven
- **Frontend**: HTML5, CSS3, JavaScript, Bootstrap 5.3.3, Bootstrap Icons, Chart.js, Thymeleaf (served offline via WebJars)
- **Reports**: Apache POI (`.xlsx` Excel export), OpenPDF (`.pdf` placement reports)
- **Database**: MySQL (`college_placement_db` — 6 departments, 5 companies, 500 students, 2,500 eligibility results)

## Project Structure & OOP Architecture

```
src/main/java/com/college/placement/
├── config/          # SecurityConfig, SecurityBootstrapConfig
├── controller/      # Auth, AdminDashboard, StudentManagement, CompanyManagement, Eligibility, Report, StudentPortal, Profile
├── dto/             # StudentDto, CompanyDto, EligibilityResultDto, DashboardStatsDto, etc.
├── entity/          # BaseEntity, TimestampedEntity, Department, Student, Company, CompanyDepartment, EligibilityResult, User
├── exception/       # Custom exceptions + GlobalExceptionHandler
├── repository/      # Parameterized Spring Data JPA repositories
├── security/        # CustomUserDetails, CustomUserDetailsService, RoleBasedAuthenticationSuccessHandler
├── service/         # Interfaces: EligibilityService, StudentService, CompanyService, DepartmentService, DashboardService, ReportService, UserService
├── service/impl/    # Implementations (EligibilityServiceImpl, etc.)
├── service/strategy/# Polymorphic EligibilityEvaluationStrategy implementations
└── util/            # DtoMapper
```

### OOP Principles Applied
- **Encapsulation**: Private entity/DTO fields with getters/setters and service-level validation.
- **Inheritance**: Abstract `@MappedSuperclass` hierarchy (`BaseEntity<ID>` → `TimestampedEntity` → `Student`, `User`; `AbstractPercentageStrategy` → `TenthPercentageStrategy`, `TwelfthPercentageStrategy`).
- **Polymorphism**: Strategy pattern via `EligibilityEvaluationStrategy` (`DepartmentEligibilityStrategy`, `TenthPercentageStrategy`, `TwelfthPercentageStrategy`, `CgpaStrategy`, `ActiveBacklogsStrategy`).
- **Abstraction**: Service interfaces (`EligibilityService`, `StudentService`, etc.) decoupled from `service/impl/` classes.
- **Method Overloading**: `EligibilityService.evaluateAndSave(Integer, Integer)` and `evaluateAndSave(Student, Company)`.
- **Composition**: `Student` composes `Department`; `EligibilityResult` composes `Student` and `Company`; `EligibilityServiceImpl` composes the strategy list.

## Database Setup (MySQL)

1. Load the existing database schema and data (if not already loaded):
   ```sql
   SOURCE college_placement_db.sql;
   ```
2. Run the **additive** authentication table migration (does **not** alter or delete any existing table or student record):
   ```sql
   SOURCE database/01_create_users_table.sql;
   ```
3. Set environment variables (never hardcode database credentials in source code):

   **PowerShell:**
   ```powershell
   $env:DB_URL = "jdbc:mysql://localhost:3306/college_placement_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata&characterEncoding=UTF-8"
   $env:DB_USERNAME = "root"
   $env:DB_PASSWORD = "your_mysql_password"
   ```

## Running the Application

If Maven is not on your `PATH`, invoke it using `$env:MAVEN_HOME\bin\mvn.cmd`:

```powershell
# Compile & run tests (uses H2 in MySQL compatibility mode)
& "$env:MAVEN_HOME\bin\mvn.cmd" test

# Run against MySQL (college_placement_db)
& "$env:MAVEN_HOME\bin\mvn.cmd" spring-boot:run

# Optional: Run locally with in-memory demo profile (500 students from college_placement_db.sql) when MySQL is not installed
& "$env:MAVEN_HOME\bin\mvn.cmd" spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Open **http://localhost:8080** in your browser.

## Default Login Accounts (Configurable via Environment Variables)

| Role | Username | Default Password | Env Override |
|------|----------|------------------|--------------|
| Admin | `admin` | `Admin@123` | `APP_ADMIN_USERNAME`, `APP_ADMIN_PASSWORD` |
| Student | Register No (e.g. `COL20270001`) | `Student@123` | `APP_STUDENT_DEFAULT_PASSWORD` |

> Students are automatically scoped to their own academic record and eligibility results and cannot access `/admin/**` or `/reports/**`.

## Key Features

- **Admin Dashboard**: KPI cards, Chart.js bar & doughnut charts, department & company statistics, recent eligibility activity.
- **Student Management**: Search by name/register number/email, filter by department & batch year, sort, paginate, add/edit/delete (with confirmation modal), academic profile detail view.
- **Company Management**: Configurable minimum 10th %, minimum 12th %, minimum CGPA, maximum active backlogs, eligible departments selection, automatic recalculation on update.
- **Automatic Eligibility Checker**: Dynamic evaluation across all criteria including department restrictions; updates existing `(student_id, company_id)` rows without duplicates; clear rejection reasons for every failed criterion.
- **Reports & Exports**: Excel (`.xlsx`) downloads for eligible, not eligible, company-wise, and department-wise reports, plus filtered landscape PDF placement reports.
