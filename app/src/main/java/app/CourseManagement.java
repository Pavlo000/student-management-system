package app;

import java.util.Map;

public class CourseManagement {

  static public void addCourse(Course course) {
    // No-op list here; courses kept in UI list. Method kept for compatibility.
  }

  static public void enrollStudent(Student student, Course course) {
    if (student == null || course == null) {
      throw new IllegalArgumentException("Student and course must be selected.");
    }
    if (student.isEnrolled(course)) {
      throw new IllegalStateException("Student is already enrolled in this course.");
    }
    if (!course.canEnroll()) {
      throw new IllegalStateException("Course is full.");
    }
    student.enrollInCourse(course);
  }

  static public void assignGrade(Student student, Course course, double grade) {
    if (student == null || course == null) {
      throw new IllegalArgumentException("Student and course must be selected.");
    }
    if (!student.isEnrolled(course)) {
      throw new IllegalStateException("Student is not enrolled in the selected course.");
    }
    student.assignGrade(course, grade);
  }

  static public double calculateOverallGrade(Student student) {
    Map<Course, Double> grades = student.getGrades();
    double total = 0.0;

    if (grades.isEmpty()) return total;

    for (double g : grades.values()) {
      total += g;
    }

    return total / grades.size();
  }
}