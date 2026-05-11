# DepEd Basic Education Early Registration System

A Java Swing desktop application for managing DepEd Basic Education Early Registration Forms with MySQL (XAMPP) backend.

---

## System Requirements

- **Java JDK 17 or higher** (Java 21 recommended)
- **XAMPP** with MySQL service running
- **MySQL Connector/J** JAR (see Setup below)

---

## Quick Setup

### Step 1: Download MySQL Connector/J

1. Go to: https://dev.mysql.com/downloads/connector/j/
2. Select **Platform Independent** → Download the `.zip` file
3. Extract and find `mysql-connector-j-8.x.x.jar`
4. Copy it into the `lib/` folder
5. Rename it to: `mysql-connector.jar`

### Step 2: Start XAMPP MySQL

1. Open XAMPP Control Panel
2. Click **Start** next to **MySQL**
3. Ensure it shows **Running**

### Step 3: Run the Application

**Windows:**
```
Double-click run.bat
```
or in Command Prompt:
```
run.bat
```

**Linux/Mac:**
```bash
chmod +x run.sh
./run.sh
```

The system will **automatically create** the `deped_registration` database and tables on first run.

---

## Features

### Core Functions
- ✅ **Add** new learner registrations with complete form fields
- ✅ **Edit** existing records
- ✅ **Delete** records with confirmation
- ✅ **Search** by name, LRN, grade level, or school year
- ✅ **Export/Print** the official DepEd form (8.5×14 Legal, narrow margins)

### Form Fields (Complete)
All fields from the official DepEd Basic Education Early Registration Form:
- School Year, Grade Level, Track & Strand (SHS)
- Learner Reference Number (LRN)
- ELP attendance (Kindergarten)
- Complete personal information (name, birthdate, age, sex, religion)
- Indigenous Peoples / PWD classification
- Complete address (House No., Sitio/Street, Barangay, Municipality/City, Province)
- Father's, Mother's Maiden, and Legal Guardian's names
- Contact number

### Export to Form
- Generates the **official DepEd form layout** on **8.5×14 (Legal) paper**
- **Portrait orientation** with **narrow margins (0.5 inch)**
- Includes the **DepEd logo**
- All data is filled in the correct positions
- Includes certification statement and signature lines
- Use **"Print to PDF"** in the print dialog to save as PDF

---

## Database Configuration

Default XAMPP settings (edit `src/com/deped/registration/util/DatabaseConfig.java` to change):

| Setting | Default |
|---------|---------|
| Host | localhost |
| Port | 3306 |
| Database | deped_registration |
| Username | root |
| Password | *(blank)* |

---

## Project Structure

```
DepEdRegistration/
├── src/
│   └── com/deped/registration/
│       ├── Main.java                  # Entry point
│       ├── model/
│       │   └── Learner.java           # Data model
│       ├── util/
│       │   └── DatabaseConfig.java    # DB connection & auto-setup
│       ├── dao/
│       │   └── LearnerDAO.java        # CRUD operations
│       ├── ui/
│       │   ├── MainWindow.java        # Main application window
│       │   └── RegistrationDialog.java# Add/Edit form dialog
│       └── export/
│           └── FormExporter.java      # PDF form generation
├── lib/
│   └── mysql-connector.jar            # ← YOU MUST ADD THIS
├── resources/
│   └── logo.jpg                       # DepEd logo
├── run.bat                            # Windows run script
├── run.sh                             # Linux/Mac run script
└── README.md
```

---

## Troubleshooting

**"Failed to connect to database"**
- Ensure XAMPP MySQL is started (green in XAMPP Control Panel)
- Check if MySQL is on port 3306 (default)
- If you set a MySQL root password in XAMPP, edit `DatabaseConfig.java` and set the password

**"Class not found: com.mysql.cj.jdbc.Driver"**
- The `mysql-connector.jar` is missing or misnamed in the `lib/` folder

**Logo not showing**
- Ensure `resources/logo.jpg` exists in the same directory as `run.bat`/`run.sh`




# Navigate to the project folder
cd "c:\Users\ranie\Downloads\DepEd_Registration_System\DepEdRegistration"
# Run it directly (bypasses the .bat file)
java -cp "out;lib\*" com.deped.registration.Main



& "C:\Users\admin\.antigravity\extensions\redhat.java-1.54.0-win32-x64\jre\21.0.10-win32-x86_64\bin\java.exe" -cp "out;lib\*" com.deped.registration.Main


& "C:\Users\admin\.antigravity\extensions\redhat.java-1.54.0-win32-x64\jre\21.0.10-win32-x86_64\bin\java.exe" -cp "out;lib\*" com.deped.registration.Main

& "C:\Users\admin\.antigravity\extensions\redhat.java-1.54.0-win32-x64\jre\21.0.10-win32-x86_64\bin\java.exe" -cp "out;lib\*" com.deped.registration.Main

