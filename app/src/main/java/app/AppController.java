package app;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AppController {
  // Inputs
  @FXML private TextField courseCodeField;
  @FXML private TextField courseNameField;
  @FXML private TextField courseMaxField;
  @FXML private TextField studentNameField;
  @FXML private TextField gradeField;

  // Lists
  @FXML private ListView<Student> studentsListView;
  @FXML private ListView<Course> coursesListView;

  // New: student details
  @FXML private ListView<Course> studentCoursesListView;
  @FXML private ListView<String> gradesListView;

  // New: course details
  @FXML private ComboBox<Student> eligibleStudentsCombo;
  @FXML private ListView<Student> courseEnrolledStudentsListView;

  // Output
  @FXML private Label statusLabel;
  @FXML private Label overallLabel;

  private final ObservableList<Student> students = FXCollections.observableArrayList();
  private final ObservableList<Course> courses = FXCollections.observableArrayList();

  // Backing observable lists for details views
  private final ObservableList<Course> studentCourses = FXCollections.observableArrayList();
  private final ObservableList<String> grades = FXCollections.observableArrayList();
  private final ObservableList<Student> courseStudents = FXCollections.observableArrayList();
  private final ObservableList<Student> eligibleStudents = FXCollections.observableArrayList();

  @FXML
  private void initialize() {
    studentsListView.setItems(students);
    coursesListView.setItems(courses);

    if (studentCoursesListView != null) {
      studentCoursesListView.setItems(studentCourses);
    }
    if (gradesListView != null) {
      gradesListView.setItems(grades);
    }
    if (courseEnrolledStudentsListView != null) {
      courseEnrolledStudentsListView.setItems(courseStudents);
    }
    if (eligibleStudentsCombo != null) {
      eligibleStudentsCombo.setItems(eligibleStudents);
    }

    studentsListView.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> refreshStudentDetails());
    coursesListView.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
      refreshEligibleStudents();
      refreshCourseStudents();
    });
  }

  @FXML
  private void onAddCourse() {
    String code = safeTrim(courseCodeField.getText());
    String name = safeTrim(courseNameField.getText());
    String maxStr = safeTrim(courseMaxField.getText());

    if (code.isEmpty() || name.isEmpty() || maxStr.isEmpty()) {
      showError("Please fill code, name, and max.");
      setStatus("Please fill code, name, and max.", true);
      return;
    }

    try {
      int max = Integer.parseInt(maxStr);
      if (max <= 0) throw new NumberFormatException();
      Course c = new Course(code, name, max);
      CourseManagement.addCourse(c);
      courses.add(c);
      courseCodeField.clear();
      courseNameField.clear();
      courseMaxField.clear();
      setStatus("Course added: " + c, false);
      refreshEligibleStudents();
    } catch (NumberFormatException e) {
      showError("Max must be a positive integer.");
      setStatus("Max must be a positive integer.", true);
    }
  }

  @FXML
  private void onAddStudent() {
    String name = safeTrim(studentNameField.getText());
    if (name.isEmpty()) {
      showError("Please enter student name.");
      setStatus("Please enter student name.", true);
      return;
    }
    Student s = new Student(name);
    students.add(s);
    studentNameField.clear();
    setStatus("Student added: " + s.getName(), false);
    refreshEligibleStudents();
  }

  @FXML
  private void onUpdateStudent() {
    Student s = studentsListView.getSelectionModel().getSelectedItem();
    if (s == null) {
      showError("Select a student to update.");
      setStatus("Select a student to update.", true);
      return;
    }
    String newName = safeTrim(studentNameField.getText());
    if (newName.isEmpty()) {
      showError("Name cannot be empty.");
      setStatus("Name cannot be empty.", true);
      return;
    }
    s.setName(newName);
    studentsListView.refresh();
    setStatus("Updated student name to: " + s.getName(), false);
    refreshStudentDetails();
  }

  @FXML
  private void onEnrollStudentInCourse() {
    Course c = coursesListView.getSelectionModel().getSelectedItem();
    if (c == null) {
      showError("Select a course.");
      setStatus("Select a course.", true);
      return;
    }
    Student chosen = eligibleStudentsCombo != null ? eligibleStudentsCombo.getValue() : null;
    Student s = chosen != null ? chosen : studentsListView.getSelectionModel().getSelectedItem();
    if (s == null) {
      showError("Select a student (or choose from Eligible Students).");
      setStatus("Select a student.", true);
      return;
    }
    try {
      CourseManagement.enrollStudent(s, c);
      setStatus("Enrolled " + s.getName() + " in " + c.getName(), false);
      refreshStudentDetails();
      refreshEligibleStudents();
      refreshCourseStudents();
      if (eligibleStudentsCombo != null) eligibleStudentsCombo.getSelectionModel().clearSelection();
    } catch (RuntimeException ex) {
      showError(ex.getMessage());
      setStatus(ex.getMessage(), true);
    }
  }

  @FXML
  private void onAssignGrade() {
    Student s = studentsListView.getSelectionModel().getSelectedItem();
    if (s == null) {
      showError("Select a student.");
      setStatus("Select a student.", true);
      return;
    }
    Course selectedFromStudent = studentCoursesListView != null ? studentCoursesListView.getSelectionModel().getSelectedItem() : null;
    Course c = selectedFromStudent != null ? selectedFromStudent : coursesListView.getSelectionModel().getSelectedItem();
    if (c == null) {
      showError("Select a course (preferably from the student's enrolled courses).");
      setStatus("Select a course.", true);
      return;
    }
    String gradeStr = safeTrim(gradeField.getText());
    if (gradeStr.isEmpty()) {
      showError("Enter a grade.");
      setStatus("Enter a grade.", true);
      return;
    }
    try {
      double g = Double.parseDouble(gradeStr);
      if (g < 0 || g > 100) {
        showError("Grade must be between 0 and 100.");
        setStatus("Grade must be between 0 and 100.", true);
        return;
      }
      CourseManagement.assignGrade(s, c, g);
      gradeField.clear();
      setStatus("Assigned grade " + g + " to " + s.getName() + " for " + c.getName(), false);
      refreshStudentDetails();
    } catch (NumberFormatException e) {
      showError("Grade must be a number.");
      setStatus("Grade must be a number.", true);
    } catch (RuntimeException ex) {
      showError(ex.getMessage());
      setStatus(ex.getMessage(), true);
    }
  }

  @FXML
  private void onCalculateOverallGrade() {
    Student s = studentsListView.getSelectionModel().getSelectedItem();
    if (s == null) {
      showError("Select a student.");
      setStatus("Select a student.", true);
      return;
    }
    double overall = CourseManagement.calculateOverallGrade(s);
    overallLabel.setText(String.format("Overall: %.2f", overall));
    setStatus("Calculated overall grade for " + s.getName(), false);
  }

  @FXML
  private void onExit() {
    System.exit(0);
  }

  private void refreshStudentDetails() {
    Student s = studentsListView.getSelectionModel().getSelectedItem();
    studentCourses.clear();
    grades.clear();
    if (s == null) {
      if (studentNameField != null) studentNameField.clear();
      overallLabel.setText("Overall: -");
      return;
    }
    if (studentNameField != null) studentNameField.setText(s.getName());

    List<Course> enrolled = s.getEnrolledCourses();
    studentCourses.addAll(enrolled);

    for (Map.Entry<Course, Double> e : s.getGrades().entrySet()) {
      Course c = e.getKey();
      Double g = e.getValue();
      grades.add(c.getCode() + " - " + c.getName() + ": " + String.format("%.2f", g));
    }

    double overall = CourseManagement.calculateOverallGrade(s);
    overallLabel.setText(String.format("Overall: %.2f", overall));
  }

  private void refreshEligibleStudents() {
    if (eligibleStudentsCombo == null) return;
    eligibleStudents.clear();
    Course c = coursesListView.getSelectionModel().getSelectedItem();
    if (c == null || c.isFull()) return;

    for (Student s : students) {
      if (!s.isEnrolled(c)) {
        eligibleStudents.add(s);
      }
    }
  }

  private void refreshCourseStudents() {
    if (courseEnrolledStudentsListView == null) return;
    courseStudents.clear();
    Course c = coursesListView.getSelectionModel().getSelectedItem();
    if (c == null) return;

    for (Student s : students) {
      if (s.isEnrolled(c)) {
        courseStudents.add(s);
      }
    }
  }

  private void setStatus(String msg, boolean error) {
    statusLabel.setText(msg);
    statusLabel.setStyle(error ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
  }

  private void showError(String msg) {
    Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
    alert.setHeaderText("Input/Error");
    alert.showAndWait();
  }

  private static String safeTrim(String s) {
    return s == null ? "" : s.trim();
  }
}