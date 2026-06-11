# 📊 GradeTracker — Student Grade Management System

A full-stack Student Grade Tracker with a **Java HTTP backend** and a polished **HTML/CSS/JS frontend**.

---

## 🏗 Project Structure

```
grade-tracker/
├── src/main/java/com/gradetracker/
│   ├── Main.java          ← HTTP server + routing
│   ├── GradeTracker.java  ← Business logic
│   ├── Student.java       ← Student model
│   └── SimpleJson.java    ← Minimal JSON parser
├── webapp/
│   └── index.html         ← Full frontend (single file)
├── run.sh                 ← Linux/macOS launcher
├── run.bat                ← Windows launcher
└── README.md
```

---

## ⚡ Quick Start

### Requirements
- **Java JDK 11 or higher** (must include `javac`)
  - Ubuntu/Debian: `sudo apt install default-jdk`
  - macOS: `brew install openjdk`
  - Windows: Download from [adoptium.net](https://adoptium.net)

### Run

**Linux / macOS:**
```bash
chmod +x run.sh
./run.sh
```

**Windows:**
```
run.bat
```

Then open `webapp/index.html` in your browser (or visit `http://localhost:8080`).

---

## 🌐 REST API

| Method | Endpoint                  | Description              |
|--------|---------------------------|--------------------------|
| GET    | `/api/students`           | List all students        |
| GET    | `/api/students/:id`       | Get student by ID        |
| POST   | `/api/students`           | Add new student          |
| PUT    | `/api/students/:id`       | Update student name      |
| DELETE | `/api/students/:id`       | Delete a student         |
| POST   | `/api/grades`             | Add grade to student     |
| GET    | `/api/summary`            | Class-wide statistics    |

### Example: Add a student
```bash
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{"name":"Jane Doe"}'
```

### Example: Add a grade
```bash
curl -X POST http://localhost:8080/api/grades \
  -H "Content-Type: application/json" \
  -d '{"studentId":"S001","grade":"92"}'
```

---

## 📐 Java Architecture

| Class | Role |
|-------|------|
| `Student` | Stores name, ID, and an `ArrayList<Double>` of grades. Computes average, highest, lowest, and letter grade. |
| `GradeTracker` | Manages a `LinkedHashMap<String, Student>`. Handles CRUD and class-wide statistics. |
| `Main` | Starts a `com.sun.net.httpserver.HttpServer` on port 8080. Routes requests to inner handler classes. Serves static files from `webapp/`. |
| `SimpleJson` | Regex-based key extractor — no external libraries needed. |

---

## ✨ Features

- **Add / delete students** with auto-generated IDs (S001, S002…)
- **Add grades** (0–100 validated on backend and frontend)
- **Per-student stats**: average, highest, lowest, letter grade
- **Class-wide summary**: total students, class average, top student
- **Grade distribution chart** (A–F bar chart)
- **Live-updating UI** with toast notifications
- **Demo data** pre-loaded on startup
- **No external libraries** — pure Java standard library + vanilla JS

---

## 🎨 Grade Scale

| Letter | Range |
|--------|-------|
| A      | 90–100 |
| B      | 80–89  |
| C      | 70–79  |
| D      | 60–69  |
| F      | 0–59   |
