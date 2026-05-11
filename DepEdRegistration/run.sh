#!/bin/bash
echo "============================================================"
echo "  DepEd Basic Education Early Registration System"
echo "  Build and Run Script"
echo "============================================================"
echo

# Check MySQL connector
if [ ! -f "lib/mysql-connector.jar" ]; then
    echo "[ERROR] MySQL Connector JAR not found!"
    echo
    echo "Please download mysql-connector-j-8.x.x.jar from:"
    echo "  https://dev.mysql.com/downloads/connector/j/"
    echo
    echo "Place it in the 'lib' folder and rename it to:"
    echo "  mysql-connector.jar"
    exit 1
fi

echo "[1/3] Compiling Java source files..."
mkdir -p out

javac -cp "lib/*" \
      -d out \
      -encoding UTF-8 \
      src/com/deped/registration/model/Learner.java \
      src/com/deped/registration/util/DatabaseConfig.java \
      src/com/deped/registration/dao/LearnerDAO.java \
      src/com/deped/registration/export/FormExporter.java \
      src/com/deped/registration/ui/RegistrationDialog.java \
      src/com/deped/registration/ui/SchoolGuidelinesDialog.java \
      src/com/deped/registration/ui/MainWindow.java \
      src/com/deped/registration/Main.java

if [ $? -ne 0 ]; then
    echo "[ERROR] Compilation failed!"
    exit 1
fi

echo "[2/3] Copying resources..."
mkdir -p out/resources
cp resources/logo.jpg out/resources/logo.jpg 2>/dev/null || true

echo "[3/3] Launching application..."
echo
echo "NOTE: Make sure MySQL (XAMPP) is running."
echo

java -cp "out:lib/*" com.deped.registration.Main
