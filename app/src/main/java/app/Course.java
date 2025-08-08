package app;

public class Course {
  private String code;
  private String name;
  private int maxStudentAmount;

  // Per-course enrolled count
  private int currentEnrolled;

  // Legacy global counter kept for compatibility (unused now)
  static private int totalEnrolledStudents;

  public Course(String code, String name, int maxStudentAmount) {
    this.code = code;
    this.name = name;
    this.maxStudentAmount = maxStudentAmount;
  }

  static public int getTotalEnrolledStudents() {
    return Course.totalEnrolledStudents;
  }

  static public void incrementTotalEnrolledStudents() {
    Course.totalEnrolledStudents++;
  }

  public String getCode() {
    return this.code;
  }

  public String getName() {
    return this.name;
  }

  public int getMaxStudentAmount() {
    return this.maxStudentAmount;
  }

  public int getCurrentEnrolled() {
    return currentEnrolled;
  }

  public boolean isFull() {
    return currentEnrolled >= maxStudentAmount;
  }

  public boolean canEnroll() {
    return !isFull();
  }

  public void incrementCurrentEnrolled() {
    this.currentEnrolled++;
  }

  @Override
  public String toString() {
    return code + " - " + name + " (" + currentEnrolled + "/" + maxStudentAmount + ")";
  }
}