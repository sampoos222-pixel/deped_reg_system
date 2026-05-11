@echo off
title DepEd Registration System - Build & Run
color 1F

echo ============================================================
echo   DepEd Basic Education Early Registration System
echo   Build and Run Script
echo ============================================================
echo.

REM Check if java is in PATH, if not, try to find bundled Java
where java >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo [INFO] java not found in PATH. Searching for bundled Java...
    set "BUNDLED_JAVA_BIN=C:\Users\admin\.antigravity\extensions\redhat.java-1.54.0-win32-x64\jre\21.0.10-win32-x86_64\bin"
    if exist "C:\Users\admin\.antigravity\extensions\redhat.java-1.54.0-win32-x64\jre\21.0.10-win32-x86_64\bin\java.exe" (
        echo [INFO] Using bundled Java...
        set "PATH=C:\Users\admin\.antigravity\extensions\redhat.java-1.54.0-win32-x64\jre\21.0.10-win32-x86_64\bin;%PATH%"
    ) else (
        echo [ERROR] java is not installed or not in PATH.
        echo Please install JDK 11 or later.
        pause
        exit /b 1
    )
)

REM Check if javac is in PATH
where javac >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo [ERROR] javac not found! Please ensure you have a JDK installed.
    pause
    exit /b 1
)

REM Check if lib directory has MySQL connector
if not exist "lib\mysql-connector.jar" (
    echo [ERROR] MySQL Connector JAR not found!
    echo.
    echo Please download mysql-connector-j-8.x.x.jar from:
    echo   https://dev.mysql.com/downloads/connector/j/
    echo.
    echo Place it in the 'lib' folder and rename it to:
    echo   mysql-connector.jar
    echo.
    pause
    exit /b 1
)

echo [1/3] Compiling Java source files...
if not exist "out" mkdir out

javac -cp "lib\*" ^
      -d out ^
      -encoding UTF-8 ^
      src\com\deped\registration\model\Learner.java ^
      src\com\deped\registration\util\DatabaseConfig.java ^
      src\com\deped\registration\dao\LearnerDAO.java ^
      src\com\deped\registration\export\FormExporter.java ^
      src\com\deped\registration\ui\RegistrationDialog.java ^
      src\com\deped\registration\ui\SchoolGuidelinesDialog.java ^
      src\com\deped\registration\ui\MainWindow.java ^
      src\com\deped\registration\Main.java

if %ERRORLEVEL% neq 0 (
    echo [ERROR] Compilation failed!
    pause
    exit /b 1
)

echo [2/3] Copying resources...
if not exist "out\resources" mkdir out\resources
copy "resources\logo.jpg" "out\resources\logo.jpg" >nul 2>&1

echo [3/3] Launching application...
echo.
echo NOTE: Make sure XAMPP MySQL is running before proceeding.
echo.

java -cp "out;lib\*" com.deped.registration.Main

pause
