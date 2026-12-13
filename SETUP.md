# Setup & Deployment Guide

This guide covers everything you need to run **Blood Donor Network** locally on Windows, connect it to **filess.io (MySQL)**, or deploy it live on **Render**.

---

## 1. Local Setup on Windows

### Prerequisites
- **Java 17+** (`java -version`)
- **Maven 3.9+** (`mvn -version`)

### Option A: Zero-Setup Preview (In-Memory H2)
Run immediately without installing MySQL:
```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=h2"
```
Open <http://localhost:8080>.

### Option B: Local MySQL
1. Start MySQL on `localhost:3306` (default user/pass: `root` / `root`, or set `DB_USER` and `DB_PASSWORD`).
2. Run with the `local` profile:
   ```powershell
   mvn spring-boot:run "-Dspring-boot.run.profiles=local"
   ```

### Run Unit Tests
```powershell
mvn test -B
```

---

## 2. Database Setup on filess.io (MySQL)

1. Go to <https://filess.io>, sign in, and click **Create Database** (Free Plan).
2. Select **MySQL**, pick a region close to you, and create the database.
3. Copy these 5 values from the database **Details / Connection** page:
   - `DB_HOST` (e.g. `cr79wo.h.filess.io`)
   - `DB_PORT` (e.g. `3306` or the custom port shown)
   - `DB_NAME`
   - `DB_USER`
   - `DB_PASSWORD`

> **Free Plan Limits:** Max 5 concurrent connections (`maximum-pool-size=2` and `open-in-view=false` are already configured in this project).

To test connecting to filess.io from Windows PowerShell:
```powershell
$env:SPRING_PROFILES_ACTIVE="mysql"
$env:DB_HOST="your-host.filess.io"
$env:DB_PORT="3306"
$env:DB_NAME="your_database_name"
$env:DB_USER="your_database_user"
$env:DB_PASSWORD="your_database_password"
mvn spring-boot:run
```

---

## 3. Live Deployment on Render (Docker)

1. Push your code (including `Dockerfile`) to GitHub.
2. Go to <https://render.com> → **New +** → **Web Service** → connect your GitHub repository.
3. Configure the service:
   - **Root Directory:** *(leave blank)*
   - **Language / Runtime:** `Docker`
   - **Dockerfile Path:** `./Dockerfile`
   - **Instance Type:** `Free`
4. Add these **Environment Variables**:
   - `SPRING_PROFILES_ACTIVE` = `mysql`
   - `DB_HOST` = `<your-filess-host>`
   - `DB_PORT` = `<your-filess-port>`
   - `DB_NAME` = `<your-filess-db-name>`
   - `DB_USER` = `<your-filess-username>`
   - `DB_PASSWORD` = `<your-filess-password>`
5. Click **Deploy Web Service**. Hibernate will create all tables and `DataSeeder` will seed demo accounts automatically on first boot.
