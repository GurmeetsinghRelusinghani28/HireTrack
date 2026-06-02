# MySQL Setup Guide — HireTrack

## Prerequisites

- MySQL 8.0+ installed and running (Windows: **Services** → **MySQL80** → **Running**)
- MySQL client (`mysql`) on your PATH

## Fix: "Failed to obtain database connection"

This almost always means **`db.password` is wrong or still the placeholder**.

1. Open **`src/main/resources/config.properties`** (NOT `target/classes/config.properties`).
2. Set your real MySQL root password:

```properties
db.password=YOUR_ACTUAL_MYSQL_PASSWORD
```

3. Rebuild so the classpath picks it up:

```powershell
cd c:\HireTrack
mvn compile
```

4. Create the database if you have not yet (step 2 below).

## 1. Create database and tables

From the project root:

```bash
mysql -u root -p < src/main/resources/schema.sql
```

Or open MySQL Workbench and execute `src/main/resources/schema.sql`.

## 2. Configure credentials

Edit `src/main/resources/config.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/hiretrack?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.username=root
db.password=YOUR_MYSQL_PASSWORD
```

## 3. Verify connection

```sql
USE hiretrack;
SELECT COUNT(*) FROM application;
```

You should see sample rows (5 applications) after running the schema script.

## 4. Troubleshooting

| Issue | Fix |
|-------|-----|
| `Public Key Retrieval is not allowed` | Add `allowPublicKeyRetrieval=true` to JDBC URL (already in template). |
| `Access denied for user` | Check username/password in `config.properties`. |
| `Unknown database hiretrack` | Re-run `schema.sql`. |
| FK errors on delete job | Delete or reassign applications linked to that job first. |
