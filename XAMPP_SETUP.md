# Connect Employee Management System to XAMPP MySQL

The application is **not** connected until you complete these 3 steps.

## Step 1 — Start MySQL in XAMPP

1. Open **XAMPP Control Panel**
2. Click **Start** next to **MySQL** (should show green / Running)
3. Default port: **3306**

## Step 2 — Create database and tables (phpMyAdmin)

1. In XAMPP, click **Admin** next to MySQL (opens phpMyAdmin), or go to:  
   http://localhost/phpmyadmin
2. Click **Import** tab
3. Choose file: `database/schema.sql` from this project folder
4. Click **Go** at the bottom

You should see database **ems_db** with tables **users** and **employees**, plus sample login data.

**Alternative (SQL tab):** Open **SQL** tab, paste contents of `database/schema.sql`, click **Go**.

## Step 3 — Match `db.properties` to your XAMPP

File: `src/main/resources/db.properties`

| XAMPP setting | Value in file |
|---------------|---------------|
| Host | `localhost` (in db.url) |
| Port | `3306` (in db.url) |
| Username | `root` |
| Password | **empty** — leave `db.password=` blank |

If you set a MySQL root password in XAMPP:

```properties
db.password=your_password_here
```

## Step 4 — Rebuild and run the app

After changing `db.properties`, rebuild the WAR and redeploy on Tomcat so the new settings are included.

## Test that database is connected

1. Deploy app on Tomcat and open login page
2. Login as **admin** / **admin123**
3. If you see the employee list on the dashboard → database is connected
4. If you see *"Unable to authenticate"* or *"Failed to load employee records"* → MySQL is not running or schema was not imported

## Common XAMPP issues

| Problem | Fix |
|---------|-----|
| MySQL won't start | Port 3306 in use — stop other MySQL services or change port in XAMPP |
| Access denied for user 'root' | Set correct password in `db.properties` |
| Unknown database 'ems_db' | Run `schema.sql` in phpMyAdmin |
| ClassNotFoundException MySQL driver | Rebuild WAR with Maven (`mvn package`) — driver is in pom.xml |

## Quick check in phpMyAdmin

- Database list should include **ems_db**
- Table **users** should have row: username `admin`
- Table **employees** should have 5 sample rows
