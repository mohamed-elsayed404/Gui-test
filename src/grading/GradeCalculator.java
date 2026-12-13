package grading;
import java.util.Map;
/**
 * Holds all grade rules: mark validation, final score calculation and
 * letter grade classification. It has only static methods and keeps no state.
 *
 * Uses only members listed in the Excel spec:
 *   Course.getAssessments(), Course.getAssessment(String)
 *   Assessment.getName(), getMaxScore(), getWeight()
 *   InvalidMarkException(String message)
 */
public final class GradeCalculator {
//Grade limits
    public static final double MIN_GRADE = 0.0;
    public static final double MAX_GRADE = 100.0;
// Tolerance so that 88.99999999999999 (floating point error) still counts as 89.
    private static final double EPSILON = 1e-9;
    private GradeCalculator() { }   // utility class: no objects
// Validation (Checks the part of the rule that needs no course)
//  Used by Enrollment.setMark(), which does not know the assessment's maxScore.
    public static void validateMark(double mark) throws InvalidMarkException {
        if (Double.isNaN(mark) || mark < 0) {
            throw new InvalidMarkException("Invalid mark " + mark + ": it cannot be below 0.");
        }
    }
//Full rule: 0 <= mark <= maxScore.
    public static void validateMark(double mark, double maxScore) throws InvalidMarkException {
        validateMark(mark);
        if (mark > maxScore) {
            throw new InvalidMarkException(
                    "Invalid mark " + mark + ": it cannot exceed the maximum score " + maxScore + ".");
        }
    }

/**
 * Full validation against a real course: the assessment must exist and
 * 0 <= mark <= its maxScore. GradingSystem.recordMark(studentId, courseCode,
 * assessmentName, mark) should call this BEFORE enrollment.setMark().
 */
    public static void validateMark(Course course, String assessmentName, double mark)
            throws InvalidMarkException {
        if (course == null) {
            throw new InvalidMarkException("Cannot validate the mark: course is null.");
        }
        Assessment a = (assessmentName == null) ? null : course.getAssessment(assessmentName);
        if (a == null) {
            throw new InvalidMarkException("Assessment '" + assessmentName
                    + "' does not exist in course " + course.getCode() + ".");
        }
        validateMark(mark, a.getMaxScore());
    }

// Overall grade must be between 0 and 100 (inclusive).
    public static void validateOverallGrade(double grade) throws InvalidMarkException {
        if (Double.isNaN(grade) || grade < MIN_GRADE || grade > MAX_GRADE) {
            throw new InvalidMarkException(
                    "Invalid overall grade " + grade + ": it must be between 0 and 100.");
        }
    }

    // Final score

// If overallGrade is not null, it is returned as is (instructor's direct grade).
// Otherwise: sum of (mark / maxScore x weight) over all assessments of the course.
//  An assessment with no mark counts as 0.
// null course or null marks map gives 0 (nothing can be calculated).
    public static double calculateFinalScore(Course course, Map<String, Double> marks, Double overallGrade) 
    {
        if (overallGrade != null) {
            return overallGrade;
        }
        if (course == null || course.getAssessments() == null) {
            return 0.0;
        }
        double total = 0.0;
        for (Assessment a : course.getAssessments()) {
            if (a == null || a.getMaxScore() <= 0) {
                continue;                       // avoid division by zero
            }
            Double mark = (marks == null) ? null : marks.get(a.getName());
            double m = (mark == null) ? 0.0 : mark;   // missing mark = 0
            total += (m / a.getMaxScore()) * a.getWeight();
        }
        return total;
    }

// Letter grade
// A: 89 or more , B: 76-88 , C: 67-75 , D: 50-66 , F: below 50.
//Decimal scores between the printed ranges (e.g. 88.5) fall in the lower 
// grade, because each grade is decided by its lower limit.
    public static String calculateLetterGrade(double score) {
        if (score >= 89 - EPSILON) return "A";
        if (score >= 76 - EPSILON) return "B";
        if (score >= 67 - EPSILON) return "C";
        if (score >= 50 - EPSILON) return "D";
        return "F";
    }
}
