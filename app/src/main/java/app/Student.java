package app;

import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Student {
  private int id;
  private String name;
  private List<Course> enrolledCourses;
  private Map<Course, Double> grades;
  private static int idCounter = 0;

  public Student(String name) {
    this.id = idCounter++;
    this.name = name;
    this.enrolledCourses = new ArrayList<>();
    this.grades = new HashMap<>();
  }

  public int getId() {
    return id;
  }

  public String getName() {
    return this.name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public List<Course> getEnrolledCourses() {
    return new ArrayList<>(enrolledCourses);
  }

  public boolean isEnrolled(Course course) {
    return enrolledCourses.contains(course);
  }

  public void enrollInCourse(Course course) {
    if (enrolledCourses.contains(course)) return;
    enrolledCourses.add(course);
    course.incrementCurrentEnrolled();
  }

  public void assignGrade(Course course, double grade) {
    grades.put(course, grade);
  }

  public Map<Course, Double> getGrades() {
    return grades;
  }

  @Override
  public String toString() {
    return name;
  }
}