package grading;
import java.time.LocalDate;
import java.util.ArrayList;
public class Course{
    private String code;
    private String title;
    private Instructor instructor;
    private ArrayList<Assessment> assessments;
    private LocalDate withdrawDeadline;

// Constructor 1 (without explicit deadline - defaults to 30 days from today)
    public Course(String code, String title) {
        this.code = code;
        this.title = title;
        this.assessments = new ArrayList<>();
        this.withdrawDeadline = LocalDate.now().plusDays(30);
    }

// Constructor 2 (with explicit withdrawal deadline)
    public Course(String code, String title, LocalDate withdrawDeadline) {
        this.code = code;
        this.title = title;
        this.assessments = new ArrayList<>();
        this.withdrawDeadline = withdrawDeadline;
    }

// Getters
    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public ArrayList<Assessment> getAssessments() {
        return assessments;
    }

    public LocalDate getWithdrawDeadline() {
        return withdrawDeadline;
    }

    // Setters
    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setWithdrawDeadline(LocalDate withdrawDeadline) {
        this.withdrawDeadline = withdrawDeadline;
    }

// Assessment management
    public void addAssessment(Assessment assessment) {
        if (assessment == null) throw new IllegalArgumentException("Assessment is required.");
        if (assessment.getName() == null || assessment.getName().trim().isEmpty())
            throw new IllegalArgumentException("Assessment name is required.");
        if (getAssessment(assessment.getName()) != null)
            throw new IllegalArgumentException("Assessment already exists.");
        if (assessment.getWeight() <= 0 || assessment.getWeight() > 100)
            throw new IllegalArgumentException("Assessment weight must be between 0 and 100.");
        if (getTotalWeight() + assessment.getWeight() > 100.000001)
            throw new IllegalArgumentException("Assessment weights cannot exceed 100%.");
        assessments.add(assessment);
    }

    public Assessment getAssessment(String name) {
        for (Assessment a : assessments) {
            if (a.getName().equalsIgnoreCase(name)) {
                return a;
            }
        }
        return null;
    }

    public double getTotalWeight() {
        double total = 0.0;
        for (Assessment a : assessments) {
            total += a.getWeight();
        }
        return total;
    }

//  Check if today is on or before the withdrawal deadline
    public boolean canWithdraw() {
        if (withdrawDeadline == null) {
            return true;
        }
        return !LocalDate.now().isAfter(withdrawDeadline);
    }

    @Override
    public String toString() {
        String instructorName = (instructor != null) ? instructor.getName() : "Unassigned";
        return code + " - " + title + " (Instructor: " + instructorName + ")";
    }
}