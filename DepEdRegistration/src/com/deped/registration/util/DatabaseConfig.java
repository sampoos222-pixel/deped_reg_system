package com.deped.registration.util;

import java.sql.*;

public class DatabaseConfig {

    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DB_NAME = "deped_registration";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // XAMPP default

    public static String getConnectionUrl() {
        return "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Manila";
    }

    public static String getRootUrl() {
        return "jdbc:mysql://" + HOST + ":" + PORT
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Manila";
    }

    public static String getUser() { return USER; }
    public static String getPassword() { return PASSWORD; }
    public static String getDbName() { return DB_NAME; }

    public static void initializeDatabase() throws Exception {
        // Step 1: Create database if not exists
        try (Connection conn = DriverManager.getConnection(getRootUrl(), USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + DB_NAME + "` "
                    + "CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            System.out.println("[DB] Database '" + DB_NAME + "' ensured.");
        }

        // Step 2: Create tables
        try (Connection conn = DriverManager.getConnection(getConnectionUrl(), USER, PASSWORD);
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS `learners` (
                    `id`                    INT AUTO_INCREMENT PRIMARY KEY,
                    `lrn`                   VARCHAR(20),
                    `school_year_from`      VARCHAR(4),
                    `school_year_to`        VARCHAR(4),
                    `grade_level`           VARCHAR(30),
                    `track_strand`          VARCHAR(100),
                    `attended_elp`          TINYINT(1) DEFAULT 0,
                    `elp_specify`           VARCHAR(200),
                    `last_name`             VARCHAR(100) NOT NULL,
                    `first_name`            VARCHAR(100) NOT NULL,
                    `middle_name`           VARCHAR(100),
                    `extension_name`        VARCHAR(20),
                    `birthdate`             DATE,
                    `age`                   INT,
                    `sex`                   ENUM('Male','Female'),
                    `religion`              VARCHAR(100),
                    `is_ip`                 TINYINT(1) DEFAULT 0,
                    `ip_specify`            VARCHAR(200),
                    `is_pwd`                TINYINT(1) DEFAULT 0,
                    `pwd_specify`           VARCHAR(200),
                    `house_no`              VARCHAR(50),
                    `sitio_street`          VARCHAR(200),
                    `barangay`              VARCHAR(100),
                    `municipality_city`     VARCHAR(100),
                    `province`              VARCHAR(100),
                    `father_last`           VARCHAR(100),
                    `father_first`          VARCHAR(100),
                    `father_middle`         VARCHAR(100),
                    `father_extension`      VARCHAR(20),
                    `mother_last`           VARCHAR(100),
                    `mother_first`          VARCHAR(100),
                    `mother_middle`         VARCHAR(100),
                    `mother_extension`      VARCHAR(20),
                    `guardian_last`         VARCHAR(100),
                    `guardian_first`        VARCHAR(100),
                    `guardian_middle`       VARCHAR(100),
                    `guardian_extension`    VARCHAR(20),
                    `contact_number`        VARCHAR(30),
                    `date_registered`       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    `date_updated`          TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    INDEX idx_lrn (`lrn`),
                    INDEX idx_name (`last_name`, `first_name`)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
            """);

            System.out.println("[DB] Table 'learners' ensured.");
        }
    }
}
