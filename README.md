# 🐞 Bug Tracking System (Java Swing Desktop Application)

[![Java](https://img.shields.io/badge/Java-8%2F11%2F17-ED8B00.svg?logo=openjdk)](https://www.java.com/)
[![UI](https://img.shields.io/badge/GUI-Java%20Swing-007396.svg)](https://docs.oracle.com/javase/tutorial/uiswing/)
[![IDE](https://img.shields.io/badge/IDE-NetBeans%20%2F%20IntelliJ-1B6AC6.svg?logo=apache-netbeans)](https://netbeans.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

> An enterprise Object-Oriented Bug Tracking and Issue Management desktop software built in Java Swing. Implements Role-Based Access Control (RBAC) across 4 user profiles, automated binary data persistence, and project lifecycle management.

---

## 📌 Project Overview

Effective quality assurance requires clear communication between testers, developers, project managers, and administrators. 

**Bug Tracking System** provides a desktop solution with distinct tailored GUIs for every stakeholder role. The application avoids external database overhead by utilizing robust binary serialization (`.dat` files) with automated backups, ensuring portability and zero-configuration execution.

---

## 👥 Role-Based Workspaces & Features

### 1. 🛡️ Administrator (`AdminFrame.java`)
- Full user administration (create, update, activate/deactivate user accounts).
- System auditing and data backup restoration from `data/backups`.

### 2. 📊 Project Manager (`ProjectManagerFrame.java`)
- Create and assign new software projects.
- Allocate bugs and tickets to specific developers.
- Monitor resolution timelines and progress metrics across teams.

### 3. 🧪 Quality Assurance / Tester (`TesterFrame.java`)
- Submit comprehensive bug reports (Title, Detailed Reproduction Steps, Severity, Priority, Screenshots/Logs).
- Verify bug fixes and close or re-open issues.

### 4. 💻 Developer (`DeveloperFrame.java`)
- Dedicated queue of bugs assigned to the logged-in developer.
- Change issue states (`Open` ➡️ `In Progress` ➡️ `Fixed` / `Cannot Reproduce`).
- Add technical resolution notes.

---

## 🏗️ Architecture & Package Structure

The system is engineered using strict separation of concerns (MVC-inspired):

```
BugTrackingSystem/
├── src/
│   ├── main/
│   │   └── Main.java              # Application launch & initial bootstrap
│   ├── models/
│   │   ├── Bug.java               # Bug entity (ID, title, severity, status, timestamps)
│   │   ├── Project.java           # Project entity and assigned teams
│   │   └── User.java              # User credentials, roles, and profile data
│   ├── views/
│   │   ├── LoginFrame.java        # Secure authentication screen
│   │   ├── AdminFrame.java        # Administrator dashboard GUI
│   │   ├── ProjectManagerFrame.java # PM oversight & project creation GUI
│   │   ├── DeveloperFrame.java    # Developer assigned task GUI
│   │   └── TesterFrame.java       # QA bug reporting & verification GUI
│   ├── services/                  # Business logic, validation & filtering
│   └── enums/                     # Status, Severity, Priority, and Role enumerations
├── data/
│   ├── bugs.dat                   # Serialized binary database for bug tickets
│   ├── users.dat                  # Serialized binary database for system users
│   └── backups/                   # Automated data snapshot directory
├── nbproject/                     # NetBeans project configuration
├── build.xml                      # Apache Ant automated build script
└── manifest.mf                    # JAR execution manifest
```

---

## ⚙️ Prerequisites & Setup

### Prerequisites
- Java Development Kit (JDK 8 or higher)
- Apache NetBeans, IntelliJ IDEA, Eclipse, or Apache Ant

### Running the Application

#### Option 1: Using NetBeans or IntelliJ
1. Open the project folder in **NetBeans** or **IntelliJ IDEA**.
2. NetBeans will detect the `nbproject/` configuration automatically.
3. Build and Run `src/main/Main.java`.

#### Option 2: Using Apache Ant CLI
```bash
ant compile
ant run
```

#### Option 3: Compiling directly with `javac`
```bash
javac -d bin -sourcepath src src/main/Main.java
java -cp bin main.Main
```

---

## 👤 Author

Developed by **Mohamed Sayed** ([@Mosayed004](https://github.com/Mosayed004)).
Licensed under the **MIT License**.
