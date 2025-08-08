## Student Management System (JavaFX)

A simple JavaFX app to manage courses, students, enrollments, and grades. You can:
- **Add courses** with code, name, and max students
- **Add students**
- **Enroll students** into courses
- **Assign grades** per student/course
- **Calculate overall grade** per student (average of assigned grades)

### Quick start

- macOS/Linux:
  ```bash
  ./gradlew :app:run
  ```
- Windows:
  ```bat
  gradlew.bat :app:run
  ```

Notes:
- Uses Gradle toolchains (via the Foojay resolver) to automatically download JDK 24, so you don’t need to install it manually.
- The JavaFX plugin bundles required modules (`javafx.controls`, `javafx.fxml`).

### How to use (UI)
1. In `Courses` panel: enter Code, Name, Max → click “Add Course”.
2. In `Students` panel: enter Name → click “Add Student”.
3. Select a student and a course → click “Enroll Selected Student in Selected Course”.
4. Enter a numeric grade → click “Assign Grade to Selected Student/Course”.
5. Select a student → click “Calculate Overall Grade for Selected Student”.

### GUI components and handlers

- Courses panel
  - `courseCodeField`, `courseNameField`, `courseMaxField` → `onAddCourse()`
  - `coursesListView`: shows all courses; selecting a course updates eligible/enrolled students lists
  - `eligibleStudentsCombo` + “Enroll Selected” → `onEnrollStudentInCourse()` (filtered by not-yet-enrolled; respects course capacity)
  - `courseEnrolledStudentsListView`: shows students enrolled in the selected course

- Students panel
  - `studentNameField` → `onAddStudent()` / `onUpdateStudent()` (update renames the selected student)
  - `studentsListView`: shows all students; selecting a student updates details below
  - `studentCoursesListView`: enrolled courses for selected student
  - `gradesListView`: per-course grades for selected student

- Actions panel
  - “Enroll Selected Student in Selected Course” → `onEnrollStudentInCourse()` (also works with the eligible dropdown)
  - Grade input `gradeField` + “Assign Grade …” → `onAssignGrade()` (only for courses the student is enrolled in)
  - “Calculate Overall Grade …” → `onCalculateOverallGrade()`

### Validation and error handling
- Input validation for course max (>0) and grade (0–100).
- Enrollment prevents duplicates and enforces course capacity; errors are shown in dialogs and status bar.
- Grade assignment requires the student be enrolled in the selected course.
- UI updates live when you select students/courses, enroll, rename, or assign grades.

### Build, run, and test

- Run the app:
  - macOS/Linux: `./gradlew :app:run`
  - Windows: `gradlew.bat :app:run`

- Run tests:
  - macOS/Linux: `./gradlew :app:test`
  - Windows: `gradlew.bat :app:test`

### Project structure
- `app/src/main/java/app/App.java`: JavaFX `Application` entry point; loads `app.fxml`.
- `app/src/main/java/app/AppController.java`: UI logic (add/enroll/grade/calculate).
- `app/src/main/java/app/Student.java`: Student model (id, name, enrolled courses, grades).
- `app/src/main/java/app/Course.java`: Course model (code, name, max; tracks total enrolled).
- `app/src/main/java/app/CourseManagement.java`: Domain operations (add course, enroll, assign, compute overall average).
- `app/src/main/resources/app/app.fxml`: UI layout.
- `app/build.gradle`: JavaFX setup, toolchain (JDK 24), tests.

### Technical notes
- JavaFX version: 23.0.1; modules: `javafx.controls`, `javafx.fxml`.
- Toolchain: Java 24 (`java { toolchain { languageVersion = of(24) } }`) via Foojay resolver (see `settings.gradle`).
- Main class: `app.App`.
- Overall grade calculation is a simple mean of all grades assigned to the student.
