package grading;
import java.time.LocalDate;
import java.util.HashMap;

// Grade rules are delegated to GradeCalculator.

public class Enrollment {
    private String studentId;
    private String courseCode;
    private HashMap<String, Double> marks;   // assessment name -> mark
    private Double overallGrade;             // null if not set directly
    private LocalDate enrollDate;
// Creates an enrollment dated today with no marks.
    public Enrollment(String studentId, String courseCode) {
        if (studentId == null || studentId.trim().isEmpty()
                || courseCode == null || courseCode.trim().isEmpty()) {
            throw new IllegalArgumentException("studentId and courseCode must not be empty.");
        }
        this.studentId = studentId;
        this.courseCode = courseCode;
        this.marks = new HashMap<>();
        this.overallGrade = null;
        this.enrollDate = LocalDate.now();
    }

/**
 * Stores the mark of one assessment.
 * Throws InvalidMarkException if the name is empty or the mark is below 0.
 * NOTE: the upper limit (maxScore) needs the Course, so call
* GradeCalculator.validateMark(course, name, mark) first (GradingSystem does this).
*/
    public void setMark(String assessmentName, double mark) throws InvalidMarkException {
        if (assessmentName == null || assessmentName.trim().isEmpty()) {
            throw new InvalidMarkException("Assessment name must not be empty.");
        }
        GradeCalculator.validateMark(mark);
        marks.put(assessmentName.trim(), mark);
        overallGrade = null;
    }
// Stores the direct course grade (0 to 100); throws InvalidMarkException otherwise.
    public void setOverallGrade(double grade) throws InvalidMarkException {
        GradeCalculator.validateOverallGrade(grade);
        this.overallGrade = grade;
    }
// Mark of one assessment, or null if none is recorded.
    public Double getMark(String assessmentName) {
        if (assessmentName == null) return null;
        Double mark = marks.get(assessmentName.trim());
        if (mark != null) return mark;
        for (String name : marks.keySet())
            if (name.equalsIgnoreCase(assessmentName.trim())) return marks.get(name);
        return null;
    }
// True if any assessment mark or the overall grade is recorded.
    public boolean isGraded() {
        return overallGrade != null || !marks.isEmpty();
    }
//OverallGrade if set, otherwise the sum of mark / maxScore x weight (missing = 0).
    public double getFinalScore(Course course) {
        return GradeCalculator.calculateFinalScore(course, marks, overallGrade);
    }
//Letter grade (A to F) of the final score.
    public String getLetterGrade(Course course) {
        return GradeCalculator.calculateLetterGrade(getFinalScore(course));
    }
    public String getStudentId() { return studentId; }
    public String getCourseCode() { return courseCode; }
    public LocalDate getEnrollDate() { return enrollDate; }
    public void setEnrollDate(LocalDate date) { if (date != null) enrollDate = date; }
    public Double getOverallGrade() { return overallGrade; }
    public HashMap<String, Double> getMarks() { return new HashMap<>(marks); }
}