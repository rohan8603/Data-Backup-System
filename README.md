# 📦 Data Backup System (Java)

## 🔹 Project Overview
This project is a Java-based Data Backup System that allows users to securely create, manage, restore, and maintain backups in multiple formats. It supports serialization, compression, version control, recovery points, file comparison, scheduling, and data export/import.

This system is designed to demonstrate real-world backup management concepts and is suitable for academic projects and internships.

---

## 🚀 Features

✔ Object Serialization (Binary backups)  
✔ File Compression using GZIP  
✔ CSV Import & Export  
✔ JSON Export (No external libraries)  
✔ Backup Version Management  
✔ Recovery Point Management  
✔ File Comparison & CSV Merge Utilities  
✔ Automatic Backup Scheduling  
✔ Cleanup of Old Backups  

---

## 🛠 Technologies Used

- Language: Java (JDK 8+)
- File Handling: Java IO & NIO
- Serialization: Java Serializable
- Compression: GZIP Streams
- Scheduling: ScheduledExecutorService
- Data Formats: Binary, CSV, JSON

---

## 📁 Project Structure

project-root/
│
├── backups/
│   ├── backup_YYYYMMDD_HHMMSS.dat
│   ├── backup_YYYYMMDD_HHMMSS.dat.gz
│   ├── backup_YYYYMMDD_HHMMSS.csv
│   └── backup_YYYYMMDD_HHMMSS.json
│
├── versions/
│   └── version_<backupId>.dat
│
├── recovery_points/
│   └── recovery_<backupId>.dat
│
└── BackupSystemDemo.java

---

## ⚙️ Setup Instructions

### Requirements
- Java JDK 8 or above
- Any code editor (VS Code, IntelliJ, Eclipse, etc.)

### Steps to Run

1. Open terminal in the project directory.
2. Compile the program:
   javac BackupSystemDemo.java
3. Run the program:
   java BackupSystemDemo
4. Backup files will be created automatically inside the project folders.

---

## 🖥 Sample Output

Backup created successfully!
Files created:
  • backups/backup_20260121_143210.dat
  • backups/backup_20260121_143210.dat.gz
  • backups/backup_20260121_143210.csv
  • backups/backup_20260121_143210.json

Automatic backup scheduled every 10 minutes.

---

## 🔄 Feature Explanation

1. Object Serialization:
Stores complex objects into binary files using Java Serializable.

2. CSV Import & Export:
Allows backup data to be exported and imported using CSV format.

3. JSON Export:
Exports backup data into JSON format without using external libraries.

4. Version Management:
Each backup creates a version snapshot for rollback and auditing.

5. Recovery Point Management:
Stores stable restore points for disaster recovery.

6. Automatic Backup Scheduling:
Uses ScheduledExecutorService to schedule backups at fixed intervals.

7. File Compression:
Uses GZIP to reduce storage size of backups.

8. File Comparison & Merge:
Compares backup files and merges CSV files if required.

---

## 🎯 Use Case

This system can be used for:
- Academic projects
- Internship demonstrations
- Data protection simulations
- System backup modeling
- Learning serialization and file systems in Java

---

## 👤 Author

Name: Rohan kumar  
Role: B.Tech Student (2nd Year)  
