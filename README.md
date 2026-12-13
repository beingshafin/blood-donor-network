<div align="center">

# Blood Donor Network

A Spring Boot web application connecting hospitals needing blood with eligible donors in the same district — matched by ABO/Rh compatibility and the 90-day donation rule.

![Java](https://img.shields.io/badge/Java-17-b91c1c?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-filess.io-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-UI-005F0F?style=for-the-badge&logo=thymeleaf&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Render-2496ED?style=for-the-badge&logo=docker&logoColor=white)

[🚀 Quick Start](SETUP.md) •
[🏗️ Architecture](#architecture--workflow-flowchart-mermaid) •
[📁 Project Tree](#project-tree-view-with-member-ownership) •
[👥 Team Roles](#team-role-division-5-members) •
[📖 Viva Cheat Sheet](VIVA_CHEATSHEET.md)

</div>

---

**Tech stack:** Java 17, Maven, Spring Boot 3.4.1, Spring Web, Spring Data JPA (Hibernate), Spring Security (BCrypt), Thymeleaf, Bean Validation, Custom CSS (Light/Dark mode).

**Databases:** MySQL (primary, hosted on filess.io), PostgreSQL (secondary), and H2 (in-memory local preview). Switching databases requires **only changing the Spring profile** — see [SETUP.md](SETUP.md).

---

## Project Tree View (with Member Ownership)

```text
blood-donor-network/
├── .env.example                            # [Member 1] Template for DB environment variables
├── .gitignore                              # Excludes target/, .env, and IDE files from Git
├── Dockerfile                              # [Member 5] Multi-stage Docker build for Render
├── pom.xml                                 # [Member 5] Maven dependencies & Java 17 config
├── README.md                               # Project overview, architecture & team roles
├── SETUP.md                                # [Member 5] Windows, filess.io & Render setup guide
├── VIVA_CHEATSHEET.md                      # 5-page viva preparation guide
└── src/
    ├── main/
    │   ├── java/com/blooddonor/
    │   │   ├── BloodDonorApplication.java  # Main Spring Boot entry point
    │   │   ├── config/                     # [Member 3] App security & startup seeding
    │   │   │   ├── DataSeeder.java         # Seeds demo admin, hospitals, donors & requests
    │   │   │   └── SecurityConfig.java     # BCrypt, login rules & role-based URL access
    │   │   ├── controller/                 # [Member 4] HTTP request handlers (MVC)
    │   │   │   ├── AdminController.java    # Admin dashboard, hospital verification & lists
    │   │   │   ├── AuthController.java     # Donor & hospital registration endpoints
    │   │   │   ├── DonorController.java    # Donor dashboard, requests, profile & history
    │   │   │   ├── GlobalModelAdvice.java  # [Member 3] Injects currentEmail/Role into navbar
    │   │   │   ├── HomeController.java     # Public homepage (/) and login (/login)
    │   │   │   └── HospitalController.java # Hospital dashboard, new requests & fulfilment
    │   │   ├── dto/                        # [Member 4] Validated form objects
    │   │   │   ├── BloodRequestForm.java   # New blood request form + validation
    │   │   │   ├── DonorProfileForm.java   # Donor profile edit form + validation
    │   │   │   ├── DonorRegistrationForm.java    # Donor sign-up form
    │   │   │   └── HospitalRegistrationForm.java # Hospital sign-up form
    │   │   ├── entity/                     # [Member 1] JPA database tables & enums
    │   │   │   ├── Admin.java              # Admin user entity (extends User)
    │   │   │   ├── BloodGroup.java         # Enum: A+, A-, B+, B-, AB+, AB-, O+, O-
    │   │   │   ├── BloodRequest.java       # Hospital blood request table
    │   │   │   ├── District.java           # Enum: 64 districts of Bangladesh
    │   │   │   ├── Donation.java           # Completed donation record table
    │   │   │   ├── Donor.java              # Donor entity + 90-day eligibility methods
    │   │   │   ├── Hospital.java           # Hospital entity + verified flag
    │   │   │   ├── RequestResponse.java    # Donor "I can donate" response table
    │   │   │   ├── RequestStatus.java      # Enum: OPEN, FULFILLED, CANCELLED
    │   │   │   ├── Role.java               # Enum: DONOR, HOSPITAL, ADMIN
    │   │   │   ├── Urgency.java            # Enum: CRITICAL, MEDIUM, LOW
    │   │   │   └── User.java               # Abstract base entity (InheritanceType.JOINED)
    │   │   ├── exception/                  # [Member 2] Custom error handling
    │   │   │   ├── GlobalExceptionHandler.java   # Catches errors & shows error.html
    │   │   │   ├── NotEligibleException.java     # Thrown when donor is ineligible
    │   │   │   └── ResourceNotFoundException.java # Thrown when ID is not found
    │   │   ├── repository/                 # [Member 1] Spring Data JPA DB queries
    │   │   │   ├── BloodRequestRepository.java    # Queries for blood requests
    │   │   │   ├── DonationRepository.java        # Queries for donation history
    │   │   │   ├── DonorRepository.java           # Eligible donor matching query
    │   │   │   ├── HospitalRepository.java        # Hospital lookup & sorting
    │   │   │   ├── RequestResponseRepository.java # Donor response lookup & toggle
    │   │   │   └── UserRepository.java            # User lookup by email
    │   │   ├── service/                    # Business logic layer
    │   │   │   ├── AdminService.java              # [Member 2] Verify hospitals & stats
    │   │   │   ├── CurrentUserService.java        # [Member 3] Gets logged-in user/role
    │   │   │   ├── CustomUserDetailsService.java  # [Member 3] Loads user for Spring Security
    │   │   │   ├── DonorMatchingService.java      # [Member 2] Exact & compatible matching
    │   │   │   ├── RegistrationService.java       # [Member 3] Registers & hashes passwords
    │   │   │   └── RequestService.java            # [Member 2] Request lifecycle & fulfilment
    │   │   └── util/
    │   │       └── BloodCompatibility.java        # [Member 2] ABO/Rh compatibility matrix
    │   └── resources/
    │       ├── application.properties             # [Member 1] Base config & active profile
    │       ├── application-h2.properties          # [Member 1] In-memory H2 preview config
    │       ├── application-local.properties       # [Member 1] Local MySQL config
    │       ├── application-mysql.properties       # [Member 1] Remote MySQL (filess.io) config
    │       ├── application-postgres.properties    # [Member 1] PostgreSQL config
    │       ├── static/css/
    │       │   └── style.css                      # [Member 5] Custom design system & dark mode
    │       └── templates/                         # [Member 5] Thymeleaf HTML views
    │           ├── error.html                     # Friendly error page
    │           ├── index.html                     # Landing page + compatibility chart
    │           ├── layout.html                    # Shared navbar, favicon, theme & footer
    │           ├── login.html                     # Sign-in page
    │           ├── register-donor.html            # Donor registration page
    │           ├── register-hospital.html         # Hospital registration page
    │           ├── admin/                         # Admin portal pages
    │           │   ├── dashboard.html             # Stats & hospital verification
    │           │   ├── requests.html              # All blood requests
    │           │   └── users.html                 # All registered users
    │           ├── donor/                         # Donor portal pages
    │           │   ├── dashboard.html             # Summary, eligibility & open requests
    │           │   ├── history.html               # Past donations
    │           │   ├── profile.html               # Edit donor profile
    │           │   └── requests.html              # District requests (+ incompatible toggle)
    │           └── hospital/                      # Hospital portal pages
    │               ├── dashboard.html             # Hospital requests list
    │               ├── new-request.html           # Post a new blood request
    │               └── request-detail.html        # Matched & responded donors
    └── test/java/com/blooddonor/
        └── BloodCompatibilityTest.java            # [Member 2] Unit tests for ABO/Rh rules
```

---

## Architecture & Workflow Flowchart (Mermaid)

```mermaid
flowchart TD
    A["User / Browser (Thymeleaf UI + Dark Mode) — Member 5"] -->|HTTP Request| B["Spring Security Filter Chain (BCrypt + Roles) — Member 3"]
    B -->|Unauthenticated| C["Home / Login / Register Pages — Member 4"]
    B -->|Authenticated| D{"Role-Based Dashboard"}

    D -->|ROLE_DONOR| E["DonorController — Member 4"]
    D -->|ROLE_HOSPITAL| F["HospitalController — Member 4"]
    D -->|ROLE_ADMIN| G["AdminController — Member 4"]

    E --> E1["View Eligibility & Donation Summary"]
    E --> E2["Browse Open / Incompatible Requests"]
    E --> E3["Toggle 'Marked for donation'"]

    F --> F1["Create Blood Request"]
    F --> F2["DonorMatchingService — Member 2"]
    F2 -->|BloodCompatibility + District + 90-Day Rule| F3["Exact & Compatible Donors"]
    F --> F4["Mark Fulfilled & Record Donations"]

    G --> G1["Verify Hospitals & Manage Users"]
    G --> G2["Monitor All Blood Requests"]

    E & F & G --> S["Service Layer — Member 2 & 3"]
    S --> R["JPA Repositories & Entities — Member 1"]
    R --> DB[("MySQL on filess.io / Render — Member 1 & 5")]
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

---

## Team Role Division (5 Members)

| Member | Role | Responsibilities | Owned Files |
|---|---|---|---|
| **Member 1** | **Database & Domain Architect** | MySQL schema design, JPA entities, table relationships, and data access repositories | `entity/*`, `repository/*`, `application.properties`, `application-mysql.properties` |
| **Member 2** | **Core Business Logic & Matching** | 90-day donation eligibility rule, ABO/Rh compatibility matrix, request matching, and exception handling | `service/DonorMatchingService.java`, `service/RequestService.java`, `util/BloodCompatibility.java`, `exception/*`, `BloodCompatibilityTest.java` |
| **Member 3** | **Security & Data Seeding** | Authentication, BCrypt password hashing, role-based access control, and demo data seeding | `config/SecurityConfig.java`, `config/DataSeeder.java`, `service/CustomUserDetailsService.java`, `service/CurrentUserService.java`, `controller/GlobalModelAdvice.java` |
| **Member 4** | **Web Controllers & Validation** | MVC routing, form validation (DTOs), donor/hospital/admin workflows, and redirects | `controller/HomeController.java`, `controller/AuthController.java`, `controller/DonorController.java`, `controller/HospitalController.java`, `controller/AdminController.java`, `dto/*` |
| **Member 5** | **Frontend UI/UX & DevOps** | Thymeleaf HTML pages, custom CSS design system, dark/light mode, Dockerization, and Render/filess.io deployment | `templates/**`, `static/css/style.css`, `Dockerfile`, `pom.xml`, `SETUP.md` |
