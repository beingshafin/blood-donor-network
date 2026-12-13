# Windows Installation & Run Guide

This guide covers everything you need to install, configure, and run **Blood Donor Network** on Windows.

---

## 1. Prerequisites & Dependencies

Install the following tools on Windows:

1. **Java Development Kit (JDK) 17** (required by `pom.xml`)
   - Download **Eclipse Temurin JDK 17** (or Oracle JDK 17) from <https://adoptium.net/>.
   - During installation, check **"Add to PATH"** and **"Set JAVA_HOME variable"**.
   - Verify in PowerShell:
     ```powershell
     java -version
     ```
     *(Should show version `17.x.x`)*

2. **Apache Maven (3.8+)**
   - Download the binary zip from <https://maven.apache.org/download.cgi>.
   - Extract it (e.g., `C:\Program Files\Apache\maven`) and add its `bin` folder to your Windows `PATH` environment variable.
   - Verify in PowerShell:
     ```powershell
     mvn -version
     ```

3. **Database (Choose One)**
   - **Option A — Cloud MySQL (Default, no local install needed):** Create a free MySQL database on <https://filess.io> and copy your `host`, `port`, `database name`, `username`, and `password`.
   - **Option B — Local MySQL (Offline / Viva backup):** Install MySQL Community Server for Windows from <https://dev.mysql.com/downloads/installer/> and ensure the MySQL service is running.
   - **Option C — PostgreSQL:** Use a cloud PostgreSQL instance (e.g., Supabase or filess.io) or local PostgreSQL.

4. **Git (Optional, for cloning)**
   - Download from <https://git-scm.com/download/win>.

---

## 2. Running the Application (Windows PowerShell)

Open PowerShell in the project root (`d:\Collection\Agents\blood-donor-network`).

### Option A: Default `mysql` Profile (filess.io / Cloud MySQL)
```powershell
$env:SPRING_PROFILES_ACTIVE="mysql"
$env:DB_HOST="your-host.filess.io"
$env:DB_PORT="3306"
$env:DB_NAME="your_database_name"
$env:DB_USER="your_database_user"
$env:DB_PASSWORD="your_database_password"
mvn spring-boot:run
```

### Option B: `local` Profile (Local MySQL)
Requires MySQL running locally on port `3306`. Defaults to `root` / `root` (override with `$env:DB_USER` and `$env:DB_PASSWORD` if different). The database `blood_donor_db` is created automatically.
```powershell
$env:SPRING_PROFILES_ACTIVE="local"
mvn spring-boot:run
```

### Option C: `postgres` Profile (PostgreSQL)
```powershell
$env:SPRING_PROFILES_ACTIVE="postgres"
$env:DB_HOST="your-postgres-host"
$env:DB_PORT="5432"
$env:DB_NAME="your_database_name"
$env:DB_USER="your_database_user"
$env:DB_PASSWORD="your_database_password"
$env:DB_SSLMODE="prefer"   # Use "require" for Supabase
mvn spring-boot:run
```

Once started, open your browser and go to:
**<http://localhost:8080>**

---

## 3. Useful Maven Commands

| Task | PowerShell Command |
|------|--------------------|
| **Run unit tests** | `mvn test` |
| **Clean & build JAR** | `mvn clean package` |
| **Run built JAR** | `java -jar target\blood-donor-network-1.0.0.jar` |
| **Stop the server** | Press `Ctrl + C` in the terminal |

---

## 4. Common Windows Troubleshooting

- **`mvn` is not recognized:** Ensure Maven's `bin` directory is added to your System `PATH`, then restart PowerShell.
- **`JAVA_HOME` not set or wrong version:** Set `JAVA_HOME` in Windows Environment Variables to your JDK 17 folder (e.g., `C:\Program Files\Eclipse Adoptium\jdk-17...`) and restart PowerShell.
- **Port 8080 already in use:** Stop the other process using port 8080 or run with `--server.port=8081`:
  ```powershell
  mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
  ```
- **Too many connections (filess.io):** The free plan allows at most 5 concurrent connections. Stop any other running instances of the app, or switch to the `local` profile.
