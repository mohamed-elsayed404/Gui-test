package grading;
import java.util.ArrayList;
import java.util.HashMap;

//Helper class( Answers questions about students and courses (who is in a course, top students,
//students at risk, sorting...). It keeps no data of its own
// GradingSystem gives it the collections (students, courses, enrollments) every time it is called.)
public class StudentQueryManager {
    // At risk = a graded course with final score 50 or less (rule in the Excel).
    private static final double AT_RISK_MARK = 50.0;
    // Tiny tolerance for decimal errors, same idea as in GradeCalculator.
    private static final double EPSILON = 1e-9;
    private StudentQueryManager() { }   // all methods are static: no objects needed
    // Students enrolled in a course
    public static ArrayList<Student> getStudentsInCourse(String courseCode,
            ArrayList<Enrollment> enrollments, HashMap<String, Student> students) {
        ArrayList<Student> result = new ArrayList<>();
        if (enrollments == null || students == null) {
            return result;
        }
        for (Enrollment e : enrollments) {
            if (e.getCourseCode().equals(courseCode)) {
                Student s = students.get(e.getStudentId());
                if (s != null) {
                    result.add(s);
                }
            }
        }
        return result;
    }

    // Courses of an instructor
    public static ArrayList<Course> getCoursesOfInstructor(String instructorId,
            HashMap<String, Course> courses) {

        ArrayList<Course> result = new ArrayList<>();
        if (courses == null) {
            return result;
        }
        for (Course c : courses.values()) {
            Instructor i = c.getInstructor();
            if (i != null && i.getId().equals(instructorId)) {
                result.add(c);
            }
        }
        // Sort by course code so the order is always the same.
        result.sort((a, b) -> a.getCode().compareTo(b.getCode()));
        return result;
    }

    // Checks if instructor teaches this course
    public static boolean isInstructorOf(String instructorId, String courseCode,
            HashMap<String, Course> courses) {
        if (courses == null) {
            return false;
        }
        Course c = courses.get(courseCode);
        if (c == null || c.getInstructor() == null) {
            return false;
        }
        return c.getInstructor().getId().equals(instructorId);
    }
    //Top n students of a course (highest final score first)
    public static ArrayList<Student> getTopStudents(String courseCode, int n,
            HashMap<String, Course> courses, ArrayList<Enrollment> enrollments,
            HashMap<String, Student> students) {
        ArrayList<Student> result = new ArrayList<>();
        if (courses == null || enrollments == null || students == null || n <= 0) {
            return result;
        }
        Course course = courses.get(courseCode);
        if (course == null) {
            return result;
        }

        // Step 1: collect the graded enrollments of this course.
        ArrayList<Enrollment> graded = new ArrayList<>();
        for (Enrollment e : enrollments) {
            if (e.getCourseCode().equals(courseCode) && e.isGraded()
                    && students.get(e.getStudentId()) != null) {
                graded.add(e);
            }
        }

        // Step 2: sort them from the highest score to the lowest (Comparator).
        // If two scores are equal, the student name decides (A before B).
        graded.sort((a, b) -> {
            int byScore = Double.compare(b.getFinalScore(course), a.getFinalScore(course));
            if (byScore != 0) {
                return byScore;
            }
            String nameA = students.get(a.getStudentId()).getName();
            String nameB = students.get(b.getStudentId()).getName();
            return nameA.compareToIgnoreCase(nameB);
        });

        // Step 3: take the first n students.
        for (int i = 0; i < graded.size() && i < n; i++) {
            result.add(students.get(graded.get(i).getStudentId()));
        }
        return result;
    }

    // Students at risk: a graded course with final score 50 or less
    public static ArrayList<Student> getStudentsAtRisk(HashMap<String, Course> courses,
            ArrayList<Enrollment> enrollments, HashMap<String, Student> students) {
        ArrayList<Student> result = new ArrayList<>();
        if (courses == null || enrollments == null || students == null) {
            return result;
        }
        for (Enrollment e : enrollments) {
            Course course = courses.get(e.getCourseCode());
            Student s = students.get(e.getStudentId());
            if (course == null || s == null) {
                continue;
            }
            if (!e.isGraded()) {
                continue;               // no mark yet: not counted
            }
            if (e.getFinalScore(course) <= AT_RISK_MARK + EPSILON && !result.contains(s)) {
                result.add(s);          // each student is added only once
            }
        }
        return result;
    }

    // Total and average grade of one student (used for sorting)
    // Sum of the final scores of all the courses the student is enrolled in.
    public static double getTotalGrades(String studentId, HashMap<String, Course> courses,
            ArrayList<Enrollment> enrollments) {

        double total = 0;
        if (courses == null || enrollments == null) {
            return total;
        }
        for (Enrollment e : enrollments) {
            Course course = courses.get(e.getCourseCode());
            if (e.getStudentId().equals(studentId) && course != null && e.isGraded()) {
                total = total + e.getFinalScore(course);
            }
        }
        return total;
    }

    // Average of the final scores of the student's courses (0 if none).
    public static double getAverageGrade(String studentId, HashMap<String, Course> courses,
            ArrayList<Enrollment> enrollments) {

        if (courses == null || enrollments == null) {
            return 0;
        }
        int count = 0;
        for (Enrollment e : enrollments) {
            if (e.getStudentId().equals(studentId) && courses.get(e.getCourseCode()) != null
                    && e.isGraded()) {
                count++;
            }
        }
        if (count == 0) {
            return 0;               // avoid dividing by 0
        }
        return getTotalGrades(studentId, courses, enrollments) / count;
    }
    //Information of all courses (for the administrator)
    public static String getAllCoursesInfo(HashMap<String, Course> courses,
            ArrayList<Enrollment> enrollments) {
        if (courses == null || courses.isEmpty()) {
            return "No courses.";
        }
        ArrayList<Course> list = new ArrayList<>(courses.values());
        list.sort((a, b) -> a.getCode().compareTo(b.getCode()));
        StringBuilder sb = new StringBuilder();
        for (Course c : list) {
            int enrolled = 0;
            if (enrollments != null) {
                for (Enrollment e : enrollments) {
                    if (e.getCourseCode().equals(c.getCode())) {
                        enrolled++;
                    }
                }
            }
            String instructorName = (c.getInstructor() == null)
                    ? "Not assigned" : c.getInstructor().getName();
            sb.append("Course ").append(c.getCode()).append(" - ").append(c.getTitle()).append("\n");
            sb.append("  Instructor: ").append(instructorName).append("\n");
            sb.append("  Assessments: ").append(c.getAssessments().size()).append(" (total weight ")
                    .append(c.getTotalWeight()).append(")\n");
            sb.append("  Withdraw deadline: ").append(c.getWithdrawDeadline()).append("\n");
            sb.append("  Enrolled students: ").append(enrolled).append("\n");
        }
        return sb.toString();
    }
//Sorting uses Comparator
    // All students sorted by name (A to Z, ignoring capital letters).
    public static ArrayList<Student> sortByName(HashMap<String, Student> students) {
        ArrayList<Student> list = new ArrayList<>();
        if (students == null) {
            return list;
        }
        list.addAll(students.values());
        list.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        return list;
    }

    /** All students sorted by average grade, highest first. Equal averages: by name. */
    public static ArrayList<Student> sortByAverage(HashMap<String, Student> students,
            HashMap<String, Course> courses, ArrayList<Enrollment> enrollments) {

        ArrayList<Student> list = new ArrayList<>();
        if (students == null) {
            return list;
        }
        list.addAll(students.values());

        // Calculate each average once, then use it while sorting.
        HashMap<String, Double> averages = new HashMap<>();
        for (Student s : list) {
            averages.put(s.getId(), getAverageGrade(s.getId(), courses, enrollments));
        }

        list.sort((a, b) -> {
            int byAverage = Double.compare(averages.get(b.getId()), averages.get(a.getId()));
            if (byAverage != 0) {
                return byAverage;
            }
            return a.getName().compareToIgnoreCase(b.getName());
        });
        return list;
    }
}