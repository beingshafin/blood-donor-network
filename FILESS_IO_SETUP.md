# filess.io Setup Guide (MySQL & PostgreSQL)

This guide explains how to create a free **MySQL** or **PostgreSQL** database on **filess.io** and connect this Spring Boot project to it.

---

## 1. Create a Database on filess.io

1. Go to <https://filess.io> and sign up / log in.
2. Click **Create Database** (Free Plan).
3. Choose your database engine:
   - **MySQL** (primary / default profile)
   - **PostgreSQL** (secondary profile)
4. Select a region close to you and create the database.
5. Open the database **Details / Connection** page and copy these 5 values:
   - **Host** (e.g., `something.filess.io`)
   - **Port** (note: filess.io often uses a custom port, not always `3306` or `5432`)
   - **Database Name**
   - **Username**
   - **Password**

> **Important (Free Plan Limits):**
> - **5 concurrent connections max** — this app sets `maximum-pool-size=2` and `open-in-view=false` so at most 2 app instances can connect at once.
> - **10 MB storage max** — keep the schema lightweight (no file uploads or heavy logging).

---

## 2. Connect with MySQL (Default Profile)

In **Windows PowerShell**:

```powershell
$env:SPRING_PROFILES_ACTIVE="mysql"
$env:DB_HOST="your-host.filess.io"
$env:DB_PORT="3306"                  # Replace with exact port from filess.io
$env:DB_NAME="your_database_name"
$env:DB_USER="your_database_user"
$env:DB_PASSWORD="your_database_password"
mvn spring-boot:run
```

---

## 3. Connect with PostgreSQL

In **Windows PowerShell**:

```powershell
$env:SPRING_PROFILES_ACTIVE="postgres"
$env:DB_HOST="your-host.filess.io"
$env:DB_PORT="5432"                  # Replace with exact port from filess.io
$env:DB_NAME="your_database_name"
$env:DB_USER="your_database_user"
$env:DB_PASSWORD="your_database_password"
$env:DB_SSLMODE="prefer"             # Use "require" if your provider enforces SSL
mvn spring-boot:run
```

---

## 4. Verify Connection

1. Watch the console logs for `Started BloodDonor...Application` without connection errors.
2. Hibernate will automatically create all tables (`users`, `donors`, `hospitals`, `admins`, `blood_requests`, `request_responses`, `donations`) and `DataSeeder` will insert the demo data if `users` is empty.
3. Open <http://localhost:8080> in your browser.
