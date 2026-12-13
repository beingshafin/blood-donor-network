# Blood Donor Network

A Spring Boot web application that connects hospitals needing blood with eligible donors in the same district. Built as a university OOP course project.

**Tech stack:** Java 17, Maven, Spring Boot 3.4.1, Spring Web, Spring Data JPA (Hibernate), Spring Security, Thymeleaf, Bean Validation, Bootstrap 5 (CDN). Passwords are hashed with BCrypt.

**Databases:** MySQL (primary, free hosting on filess.io) and PostgreSQL (secondary). Switching databases requires **only changing the Spring profile** — no code changes.

> **Windows Users:** See [WINDOWS_SETUP.md](WINDOWS_SETUP.md) for step-by-step Windows installation, dependencies, environment variables, and run/test commands.

---

## Project Tree View

```text
blood-donor-network/
├── .env.example
├── .gitignore
├── pom.xml
├── README.md
├── WINDOWS_SETUP.md
└── src/
    ├── main/
    │   ├── java/com/blooddonor/
    │   │   ├── BloodDonorApplication.java
    │   │   ├── config/
    │   │   │   ├── DataSeeder.java
    │   │   │   └── SecurityConfig.java
    │   │   ├── controller/
    │   │   │   ├── AdminController.java
    │   │   │   ├── AuthController.java
    │   │   │   ├── DonorController.java
    │   │   │   ├── GlobalModelAdvice.java
    │   │   │   ├── HomeController.java
    │   │   │   └── HospitalController.java
    │   │   ├── dto/
    │   │   │   ├── BloodRequestForm.java
    │   │   │   ├── DonorProfileForm.java
    │   │   │   ├── DonorRegistrationForm.java
    │   │   │   └── HospitalRegistrationForm.java
    │   │   ├── entity/
    │   │   │   ├── Admin.java
    │   │   │   ├── BloodGroup.java
    │   │   │   ├── BloodRequest.java
    │   │   │   ├── District.java
    │   │   │   ├── Donation.java
    │   │   │   ├── Donor.java
    │   │   │   ├── Hospital.java
    │   │   │   ├── RequestResponse.java
    │   │   │   ├── RequestStatus.java
    │   │   │   ├── Role.java
    │   │   │   ├── Urgency.java
    │   │   │   └── User.java
    │   │   ├── exception/
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   ├── NotEligibleException.java
    │   │   │   └── ResourceNotFoundException.java
    │   │   ├── repository/
    │   │   │   ├── BloodRequestRepository.java
    │   │   │   ├── DonationRepository.java
    │   │   │   ├── DonorRepository.java
    │   │   │   ├── HospitalRepository.java
    │   │   │   ├── RequestResponseRepository.java
    │   │   │   └── UserRepository.java
    │   │   ├── service/
    │   │   │   ├── AdminService.java
    │   │   │   ├── CurrentUserService.java
    │   │   │   ├── CustomUserDetailsService.java
    │   │   │   ├── DonorMatchingService.java
    │   │   │   ├── RegistrationService.java
    │   │   │   └── RequestService.java
    │   │   └── util/
    │   │       └── BloodCompatibility.java
    │   └── resources/
    │       ├── application.properties
    │       ├── application-local.properties
    │       ├── application-mysql.properties
    │       ├── application-postgres.properties
    │       ├── static/css/
    │       │   └── style.css
    │       └── templates/
    │           ├── error.html
    │           ├── index.html
    │           ├── layout.html
    │           ├── login.html
    │           ├── register-donor.html
    │           ├── register-hospital.html
    │           ├── admin/
    │           │   ├── dashboard.html
    │           │   ├── requests.html
    │           │   └── users.html
    │           ├── donor/
    │           │   ├── dashboard.html
    │           │   ├── history.html
    │           │   ├── profile.html
    │           │   └── requests.html
    │           └── hospital/
    │               ├── dashboard.html
    │               ├── new-request.html
    │               └── request-detail.html
    └── test/java/com/blooddonor/
        └── BloodCompatibilityTest.java
```

---

## Architecture & Workflow Flowchart (Mermaid)

```mermaid
flowchart TD
    A[User / Browser] -->|HTTP Request| B[Spring Security Filter Chain]
    B -->|Unauthenticated| C[Home / Login / Register Pages]
    B -->|Authenticated| D{Role-Based Dashboard}

    D -->|ROLE_DONOR| E[DonorController]
    D -->|ROLE_HOSPITAL| F[HospitalController]
    D -->|ROLE_ADMIN| G[AdminController]

    E --> E1[View Profile & Eligibility]
    E --> E2[Browse Compatible Open Requests]
    E --> E3[Respond / Pledge to Request]
    E --> E4[View Donation History]

    F --> F1[Create Blood Request]
    F --> F2[DonorMatchingService]
    F2 -->|Filter by BloodCompatibility + District + 90-day Rule| F3[Exact & Compatible Donors]
    F --> F4[Mark Request Fulfilled & Record Donations]

    G --> G1[Verify / Manage Hospitals & Users]
    G --> G2[Monitor All Blood Requests]

    E & F & G --> S[Service Layer]
    S --> R[Spring Data JPA Repositories]
    R --> DB[(MySQL / PostgreSQL Database)]
```

---

## Complete File Structure Breakdown

### Root Configuration & Documentation
- **`pom.xml`**: Maven project configuration. Defines Java 17, Spring Boot `3.4.1`, and dependencies (`spring-boot-starter-web`, `data-jpa`, `security`, `thymeleaf`, `validation`, `mysql-connector-j`, `postgresql`, `spring-boot-starter-test`).
- **`.env.example`**: Template for database environment variables (`SPRING_PROFILES_ACTIVE`, `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `DB_SSLMODE`).
- **`.gitignore`**: Excludes `target/`, IDE files, `.env`, and OS artifacts from Git.
- **`README.md`**: Main project overview, tree view, architecture flowchart, and file breakdown.
- **`WINDOWS_SETUP.md`**: Complete Windows installation, dependency setup, and PowerShell/CMD run guide.

### Entry Point & Configuration (`src/main/java/com/blooddonor/`)
- **`BloodDonorApplication.java`**: Main Spring Boot entry point (`@SpringBootApplication`).
- **`config/SecurityConfig.java`**: Configures Spring Security, BCrypt password encoder, public/role-protected routes, and polymorphic login success redirect (`user.getDashboardUrl()`).
- **`config/DataSeeder.java`**: Runs on startup (`CommandLineRunner`) and seeds 1 admin, 3 verified hospitals, 40 donors, and 4 sample open requests if the `users` table is empty.

### Entities & Enums (`entity/`)
- **`User.java`**: Abstract `@Entity` (`InheritanceType.JOINED`) holding shared fields (`id`, `name`, `email`, `password`, `phone`, `role`, `createdAt`) and abstract `getDashboardUrl()`.
- **`Donor.java`**: Extends `User`. Adds `bloodGroup`, `district`, `available`, `lastDonationDate`, and helper methods `isEligibleNow()` / `daysUntilEligible()` (90-day rule).
- **`Hospital.java`**: Extends `User`. Adds `hospitalName`, `district`, `address`, `verified`.
- **`Admin.java`**: Extends `User`. Represents system administrators.
- **`BloodRequest.java`**: Represents a hospital's blood request (`bloodGroup`, `district`, `unitsNeeded`, `urgency`, `status`, `notes`, `createdAt`).
- **`RequestResponse.java`**: Tracks a donor's response/pledge to a specific `BloodRequest`.
- **`Donation.java`**: Records a completed donation linking a `Donor` and a `BloodRequest`.
- **Enums**:
  - `BloodGroup.java`: `A+`, `A-`, `B+`, `B-`, `AB+`, `AB-`, `O+`, `O-`.
  - `District.java`: All 64 districts of Bangladesh.
  - `Role.java`: `DONOR`, `HOSPITAL`, `ADMIN`.
  - `Urgency.java`: `NORMAL`, `URGENT`, `CRITICAL`.
  - `RequestStatus.java`: `OPEN`, `FULFILLED`, `CANCELLED`.

### Data Transfer Objects (`dto/`)
- **`DonorRegistrationForm.java`**: Validated form for donor sign-up.
- **`HospitalRegistrationForm.java`**: Validated form for hospital sign-up.
- **`DonorProfileForm.java`**: Validated form for updating donor availability, phone, and district.
- **`BloodRequestForm.java`**: Validated form for hospitals creating a new blood request.

### Repositories (`repository/`)
Spring Data JPA interfaces for database access:
- `UserRepository.java`
- `DonorRepository.java`
- `HospitalRepository.java`
- `BloodRequestRepository.java`
- `RequestResponseRepository.java`
- `DonationRepository.java`

### Services (`service/`)
- **`CustomUserDetailsService.java`**: Loads `User` by email for Spring Security authentication.
- **`CurrentUserService.java`**: Resolves the currently logged-in `User`, `Donor`, or `Hospital`.
- **`RegistrationService.java`**: Handles donor and hospital registration with BCrypt password hashing.
- **`DonorMatchingService.java`**: Core matching engine. Finds donors in the same district who are available, compatible via `BloodCompatibility`, and eligible (never donated or `lastDonationDate <= today - 90 days`), split into exact vs. compatible matches.
- **`RequestService.java`**: Creates blood requests, records donor responses, and fulfills requests (creating `Donation` records and resetting donors' 90-day clocks).
- **`AdminService.java`**: Admin operations for verifying hospitals, managing users, and viewing system-wide requests.

### Controllers (`controller/`)
- **`HomeController.java`**: Public landing page (`/`).
- **`AuthController.java`**: Login and donor/hospital registration pages.
- **`DonorController.java`**: Donor dashboard, profile updates, compatible open requests, responding to requests, and donation history.
- **`HospitalController.java`**: Hospital dashboard, creating blood requests, viewing matched donors, and marking requests fulfilled.
- **`AdminController.java`**: Admin dashboard, user/hospital management, and request oversight.
- **`GlobalModelAdvice.java`**: Injects common model attributes (e.g., current user) into Thymeleaf views.

### Exceptions & Utilities (`exception/`, `util/`)
- **`GlobalExceptionHandler.java`**: `@ControllerAdvice` that catches exceptions and renders `error.html`.
- **`NotEligibleException.java`**: Thrown when an ineligible donor attempts an action.
- **`ResourceNotFoundException.java`**: Thrown when a requested entity ID does not exist.
- **`util/BloodCompatibility.java`**: Static ABO/Rh compatibility matrix (`donorGroupsFor(...)`).

### Resources & Templates (`src/main/resources/`)
- **`application.properties`**: Base configuration (default profile `mysql`, HikariCP pool size `2`, `open-in-view=false`).
- **`application-mysql.properties`**: Remote MySQL configuration (e.g., filess.io).
- **`application-local.properties`**: Local MySQL configuration (`blood_donor_db`).
- **`application-postgres.properties`**: PostgreSQL configuration (e.g., Supabase / filess.io).
- **`static/css/style.css`**: Custom styling on top of Bootstrap 5.
- **`templates/`**: Thymeleaf HTML views (`layout.html`, `index.html`, `login.html`, `error.html`, `register-donor.html`, `register-hospital.html`, plus `admin/`, `donor/`, and `hospital/` subfolders).

### Tests (`src/test/java/com/blooddonor/`)
- **`BloodCompatibilityTest.java`**: JUnit 5 unit tests verifying ABO/Rh blood group compatibility rules.

---

## Demo Login Credentials (Seeded Automatically)

| Role     | Email                                                 | Password      |
|----------|-------------------------------------------------------|---------------|
| Admin    | `admin@blooddonor.local`                              | `admin123`    |
| Hospital | `hospital1@blooddonor.local` (`hospital2`, `hospital3`) | `hospital123` |
| Donor    | `donor1@blooddonor.local` … `donor40@blooddonor.local` | `donor123`    |
