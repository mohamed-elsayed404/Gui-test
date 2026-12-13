package grading;
import java.util.ArrayList;
import java.util.HashMap;

// It CALCULATES the statistics of one course and returns them
//inside a CourseStatistics object. It keeps no data of its own.

public class StatisticsManager {
    // Pass = final score MORE than 50 
    private static final double PASS_MARK = 50.0;

    // Tiny tolerance for decimal errors, same idea as in GradeCalculator.
    private static final double EPSILON = 1e-9;
    private StatisticsManager() { }   // no objects needed: all methods are static

    // Calculates the statistics of one course.
    //Only enrollments of this course that are graded are counted.
    public static CourseStatistics calculate(Course course, ArrayList<Enrollment> enrollments) {
        if (course == null) {
            throw new IllegalArgumentException("course must not be null.");
        }
        // 1) Start the distribution with 0 for every letter.
        HashMap<String, Integer> distribution = new HashMap<>();
        for (String grade : CourseStatistics.GRADES) {
            distribution.put(grade, 0);
        }
        double sum = 0;
        double highest = 0;
        double lowest = 0;
        int count = 0;     // how many students we counted
        int passed = 0;    // how many of them passed
        if (enrollments != null) {
            for (Enrollment e : enrollments) {
                // 2) Skip enrollments of other courses.
                if (!e.getCourseCode().equals(course.getCode())) {
                    continue;
                }
                // 3) Skip students with no mark yet.
                if (!e.isGraded()) {
                    continue;
                }
                double score = e.getFinalScore(course);
                // 4) The first student sets highest and lowest, the others compare.
                if (count == 0) {
                    highest = score;
                    lowest = score;
                } else {
                    if (score > highest) {
                        highest = score;
                    }
                    if (score < lowest) {
                        lowest = score;
                    }
                }
                sum = sum + score;
                count++;
                if (score > PASS_MARK + EPSILON) {
                    passed++;
                }
                // 5) Add 1 to the counter of this student's letter.
                String letter = e.getLetterGrade(course);
                distribution.put(letter, distribution.get(letter) + 1);
            }
        }
        // 6) Nobody graded yet: return zeros (to avoid dividing by 0).
        if (count == 0) {
            return new CourseStatistics(course.getCode(), 0, 0, 0, 0, distribution);
        }
        double average = sum / count;
        double passRate = passed * 100.0 / count;
        return new CourseStatistics(course.getCode(), average, highest, lowest,
                passRate, distribution);
    }
}