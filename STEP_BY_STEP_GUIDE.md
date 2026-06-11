# Step-by-Step Guide (Very Simple)

You already finished **database import**. Follow these steps in order.

---

## PART A — Keep database running (every time)

**Step 1.** Open **XAMPP Control Panel**

**Step 2.** Click **Start** on **MySQL**  
Wait until it shows **Running** (green).

**Step 3.** Check database exists (one time check):
- Open browser: http://localhost/phpmyadmin
- Left side: click **ems_db**
- You should see tables **users** and **employees**  
  (You already imported — good.)

---

## PART B — Install Maven (one time only)

Maven builds your project into a `.war` file for Tomcat.

**Step 4.** Press **Windows key**, type **PowerShell**, open it.

**Step 5.** Copy and paste this line, press **Enter**:

```
winget install Apache.Maven --accept-package-agreements --accept-source-agreements
```

**Step 6.** When finished, **close PowerShell** and open a **new** PowerShell window.

**Step 7.** Test Maven — paste and press Enter:

```
mvn -version
```

If you see version info (e.g. Apache Maven 3.x), Maven is ready.

---

## PART C — Build the project (one time, or after code changes)

**Step 8.** In PowerShell, paste these lines one by one:

```
cd C:\Users\mishr\employee-management-system
```

```
mvn clean package
```

**Step 9.** Wait until you see **BUILD SUCCESS**

**Step 10.** Your WAR file is here:

```
C:\Users\mishr\employee-management-system\target\employee-management-system.war
```

---

## PART D — Deploy on Tomcat (every time you rebuild)

**Step 11.** Open File Explorer and go to Tomcat folder:

```
C:\Program Files\Apache Software Foundation\Tomcat 11.0\webapps
```

(If Windows asks permission, click **Continue**.)

**Step 12.** Copy `employee-management-system.war` from Step 10 into the **webapps** folder.

**Step 13.** If an old folder `employee-management-system` already exists in webapps, **delete** that folder first, then copy the new WAR.

**Step 14.** Start Tomcat:
- Go to: `C:\Program Files\Apache Software Foundation\Tomcat 11.0\bin`
- Double-click **startup.bat**
- A black window opens — **do not close it** while using the app.

Wait 10–20 seconds for Tomcat to extract the WAR.

---

## PART E — Open the application in browser

**Step 15.** Open Chrome/Edge and type:

```
http://localhost:8080/employee-management-system/
```

**Step 16.** Login page should appear.

**Step 17.** Try login:

| Who | Username | Password |
|-----|----------|----------|
| Admin | admin | admin123 |
| Employee | rahul | emp123 |

- Admin → see all employees, add/edit/delete  
- Employee → see own profile only  

If this works, **database + Tomcat + app are all connected.**

---

## PART F — Stop servers when done

1. Close Tomcat black window (or run `bin\shutdown.bat`)
2. In XAMPP, click **Stop** on MySQL

---

## Common problems

| Problem | What to do |
|---------|------------|
| `mvn` not recognized | Close PowerShell, open new one after Maven install |
| BUILD FAILURE | Send screenshot of error |
| Page not found (404) | Tomcat not started, or WAR not in webapps |
| Login fails | MySQL not running in XAMPP, or wrong password in `db.properties` |
| Blank page / 500 error | Delete `webapps\employee-management-system` folder, copy WAR again, restart Tomcat |

---

## Database password (XAMPP)

File: `C:\Users\mishr\employee-management-system\src\main\resources\db.properties`

- Default XAMPP: password is **empty** → line should be: `db.password=`
- If you set a MySQL password in XAMPP, write it: `db.password=YourPassword`
- After changing this file, repeat **Part C** (build) and **Part D** (deploy).
