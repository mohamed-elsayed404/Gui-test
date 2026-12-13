package grading;

import java.util.*;
import java.nio.file.*;

public class Main {
    private static final GradingSystem system = new GradingSystem();
    private static final Administrator ADMIN = new Administrator("A001", "Admin",
    "admin@sbme.edu.eg", "01000000000");

// Main and main menu
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        boolean safeToSave = true;
        Path dataDir = Paths.get("data");
        boolean hasSavedFiles = Files.exists(dataDir.resolve("students.csv"))
                || Files.exists(dataDir.resolve("instructors.csv"))
                || Files.exists(dataDir.resolve("courses.csv"))
                || Files.exists(dataDir.resolve("enrollments.csv"));
        try {
            if (hasSavedFiles) {
                system.loadFromFile("data");
                System.out.println("Data loaded.");
            } else {
                system.loadSampleData();
                System.out.println("Sample data loaded.");
            }
        } catch (Exception e) {
            safeToSave = false;
            System.out.println("Could not load saved data. Files were not overwritten: " + e.getMessage());
        }
        try {
            showMainMenu(sc);
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Goodbye!");
        }
        if (safeToSave) {
            try {
                system.saveToFile("data");
                System.out.println("Data saved.");
            } catch (Exception e) {
                System.out.println("Could not save the data: " + e.getMessage());
            }
        }
    }
    private static void showMainMenu(Scanner sc) {
        while (true) {
            System.out.println("\n1. Student   2. Instructor   3. Administrator   0. Exit");
            int role = readInt(sc, "Login as: ");
            if (role < 0 || role > 3) {
                System.out.println("Invalid choice!.");
                continue;
            }
            if (role == 0) return;
            try {
                String id = login(sc, role);
                if (role == 1) {
                    Student student = system.getStudent(id);
                    System.out.println("Welcome, " + student.getName() + " | ID: " + student.getId());
                    studentMenu(sc, id);
                } else if (role == 2) {
                    Instructor instructor = system.getInstructor(id);
                    System.out.println("Welcome, " + instructor.getName() + " | ID: " + instructor.getId()
                            + " | Academic title: " + instructor.getTitle());
                    instructorMenu(sc, id);
                } else {
                    System.out.println("Welcome, " + ADMIN.getName() + " | ID: " + ADMIN.getId());
                    adminMenu(sc);
                }
            } catch (NoSuchElementException e) {
                throw e;
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
// Login and Student Menu
    private static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }
    private static double readDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
    private static String readLine(Scanner sc, String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }
    private static String login(Scanner sc, int role) throws Exception {
        String id = readLine(sc, "Enter your ID: ");
        if (role == 1) system.getStudent(id);
        else if (role == 2) system.getInstructor(id);
        else if (role != 3 || !ADMIN.getId().equals(id)) throw new Exception("Invalid role or ID.");
        return id;
    }
    private static void studentMenu(Scanner sc, String id) {
        while (true) {
            System.out.println("\n1.My ID  2.Total/average  3.Course grade  4.Transcript  5.Register  6.Withdraw  7.My courses  8.Assessment grades  0.Logout");
            int choice = readInt(sc, "Choose: ");
            if (choice == 0) return;
            try {
                switch (choice) {
                    case 1: System.out.println("Your ID: " + id); break;
                    case 2: System.out.printf(Locale.US, "Total: %.2f   Average: %.2f%n",
                            system.getTotalGrades(id), system.getAverageGrade(id)); break;
                    case 3: System.out.printf(Locale.US, "Grade: %.2f%n",
                            system.getCourseGrade(id, readLine(sc, "Course code: "))); break;
                    case 4: System.out.println(system.getStudentTranscript(id)); break;
                    case 5: showCourses(system.getAllCourses());
                            system.enrollStudent(id, readLine(sc, "Course code: "));
                            System.out.println("Registered."); break;
                    case 6: system.withdrawStudent(id, readLine(sc, "Course code: "));
                            System.out.println("Withdrawn."); break;
                    case 7: showCourses(system.getStudentCourses(id)); break;
                    case 8:
                        for (Enrollment e : system.getStudentEnrollments(id)) {
                            Course c = system.getCourse(e.getCourseCode());
                            System.out.println(c.getCode() + " - " + c.getTitle());
                            if (c.getAssessments().isEmpty()) System.out.println("  No assessments.");
                            for (Assessment a : c.getAssessments()) {
                                Double mark = e.getMark(a.getName());
                                System.out.println("  " + a.getName() + ": "
                                        + (mark == null ? "Not graded" : mark + "/" + a.getMaxScore()));
                            }
                        }
                        break;
                    default: System.out.println("Invalid choice.");
                }
            } catch (NoSuchElementException e) {
                throw e;
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

// Admin Menu
    private static void adminMenu(Scanner sc) {
        while (true) {
            System.out.println("\n1.Courses info  2.Add course  3.Delete course  4.Assign instructor  5.Students at risk  6.Add student  7.Add instructor  8.List people  9.Add assessment  10.Register student  11.Save  12.Load  13.Edit student  14.Edit instructor  15.Edit course  16.Sort students by name  17.Sort students by average  0.Logout");
            int choice = readInt(sc, "Choose: ");
            if (choice == 0) return;
            try {
                switch (choice) {
                    case 1: System.out.println(system.getAllCoursesInfo()); break;
                    case 2:
                        Course newCourse = new Course(readLine(sc, "Course code: "), readLine(sc, "Title: "));
                        system.addCourse(newCourse);
                        System.out.println("Course added.");
                        if (!system.getAllInstructors().isEmpty()
                                && readLine(sc, "Assign an instructor now? (y/n): ").equalsIgnoreCase("y")) {
                            showInstructors(system.getAllInstructors());
                            system.assignInstructor(readLine(sc, "Instructor ID: "), newCourse.getCode());
                        }
                        break;
                    case 3: system.deleteCourse(readLine(sc, "Course code: "));
                            System.out.println("Course deleted."); break;
                    case 4: system.assignInstructor(readLine(sc, "Instructor ID: "), readLine(sc, "Course code: "));
                            System.out.println("Instructor assigned."); break;
                    case 5: showStudents(system.getStudentsAtRisk()); break;
                    case 6:
                        system.addStudent(new Student(readLine(sc, "Student ID: "), readLine(sc, "Name: "),
                                readLine(sc, "Email: "), readLine(sc, "Phone: ")));
                        System.out.println("Student added."); break;
                    case 7:
                        String instructorId = readLine(sc, "Instructor ID: ");
                        String instructorName = readLine(sc, "Name: ");
                        String instructorEmail = readLine(sc, "Email: ");
                        String instructorPhone = readLine(sc, "Phone: ");
                        String titleText = readLine(sc, "Academic title " + Arrays.toString(AcademicTitle.values()) + ": ");
                        AcademicTitle academicTitle = AcademicTitle.valueOf(titleText.trim().toUpperCase(Locale.ROOT));
                        String department = readLine(sc, "Department: ");
                        system.addInstructor(new Instructor(instructorId, instructorName, instructorEmail,
                                instructorPhone, academicTitle, department));
                        System.out.println("Instructor added."); break;
                    case 8:
                        showPeople(); break;
                    case 9:
                        String courseCode = readLine(sc, "Course code: ");
                        system.getCourse(courseCode);
                        System.out.println("Assessment types: " + Arrays.toString(AssessmentType.values()));
                        AssessmentType type = AssessmentType.valueOf(readLine(sc, "Type: ").trim().toUpperCase(Locale.ROOT));
                                                String assessmentName = readLine(sc, "Assessment name: ");
                        double max = readDouble(sc, "Maximum mark: ");
                        double weight = readDouble(sc, "Weight (%): ");
                        system.addAssessment(courseCode, new Assessment(assessmentName, type, max, weight));
                        System.out.println("Assessment added."); break;
                    case 10:
                        system.enrollStudentByAdmin(readLine(sc, "Student ID: "), readLine(sc, "Course code: "));
                        System.out.println("Student registered."); break;
                    case 11: system.saveToFile("data"); System.out.println("Saved in folder 'data'."); break;
                    case 12: system.loadFromFile("data"); System.out.println("Loaded from folder 'data'."); break;
                    case 13:
                        String studentEditId = readLine(sc, "Student ID: ");
                        system.editStudent(studentEditId, readLine(sc, "New name: "),
                                readLine(sc, "New email: "), readLine(sc, "New phone: "));
                        System.out.println("Student updated."); break;
                    case 14:
                        String instructorEditId = readLine(sc, "Instructor ID: ");
                        System.out.println("Academic titles: " + Arrays.toString(AcademicTitle.values()));
                        AcademicTitle newTitle = AcademicTitle.valueOf(
                                readLine(sc, "New academic title: ").trim().toUpperCase(Locale.ROOT));
                        system.editInstructor(instructorEditId, readLine(sc, "New name: "),
                                readLine(sc, "New email: "), readLine(sc, "New phone: "), newTitle,
                                readLine(sc, "New department: "));
                        System.out.println("Instructor updated."); break;
                    case 15:
                        system.editCourse(readLine(sc, "Course code: "), readLine(sc, "New course title: "));
                        System.out.println("Course updated."); break;
                    case 16: showStudents(system.getStudentsSortedByName()); break;
                    case 17: showStudents(system.getStudentsSortedByAverage()); break;
                    default: System.out.println("Invalid choice.");
                }
            } catch (NoSuchElementException e) {
                throw e;
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

//Instructor Menu
    private static void instructorMenu(Scanner sc, String id) {
        while (true) {
            System.out.println("\n1.My courses  2.Students in course  3.Set course grade  4.Set assessment mark  5.Statistics  6.Top students  0.Logout");
            int choice = readInt(sc, "Choose: ");
            if (choice == 0) return;
            try {
                if (choice == 1) {
                    showCourses(system.getCoursesOfInstructor(id));
                    if (system.getCoursesOfInstructor(id).isEmpty()) System.out.println("You are not assigned to any courses.");
                    continue;
                }
                if (choice < 1 || choice > 6) {
                    System.out.println("Invalid choice.");
                    continue;
                }
                String code = readLine(sc, "Course code: ");
                if (!system.isInstructorOf(id, code)) throw new Exception("You do not teach " + code + ".");
                switch (choice) {
                    case 2: showStudentDetails(system.getStudentsInCourse(code), code); break;
                    case 3: system.recordMark(readLine(sc, "Student ID: "), code, readDouble(sc, "Grade (0-100): "));
                            System.out.println("Saved."); break;
                    case 4:
                        Course selectedCourse = system.getCourse(code);
                        if (selectedCourse.getAssessments().isEmpty()) {
                            System.out.println("This course has no assessments. Ask the administrator to add them.");
                            break;
                        }
                        List<Assessment> assessments = selectedCourse.getAssessments();
                        for (int i = 0; i < assessments.size(); i++)
                            System.out.println((i + 1) + ". " + assessments.get(i).getName()
                                    + " (" + assessments.get(i).getType() + ", max "
                                    + assessments.get(i).getMaxScore() + ")");
                        int assessmentChoice = readInt(sc, "Choose assessment: ");
                        if (assessmentChoice < 1 || assessmentChoice > assessments.size())
                            throw new Exception("Invalid assessment choice.");
                        Assessment selected = assessments.get(assessmentChoice - 1);
                        system.recordMark(readLine(sc, "Student ID: "), code,
                                selected.getName(), readDouble(sc, "Mark: "));
                        System.out.println("Saved."); break;
                    case 5: CourseStatistics stats = system.getCourseStatistics(code);
                            System.out.println(stats);
                            System.out.println(stats.getHistogram()); break;
                    case 6: showStudents(system.getTopStudents(code, readInt(sc, "How many? "))); break;
                    // case 7:
                    //     System.out.println("Total courses: " + system.getCoursesOfInstructor(id).size());
                    //     break;
                }
            } catch (NoSuchElementException e) {
                throw e;
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

// Print Code with its Title (For Courses and Students)
    private static void showCourses(List<Course> list) {
        for (Course c : list) System.out.println("  " + c.getCode() + " - " + c.getTitle());
    }
    private static void showStudents(List<Student> list) {
        for (Student s : list) System.out.println("  " + s.getId() + " - " + s.getName());
    }

    private static void showStudentDetails(List<Student> list, String courseCode) {
        for (Student student : list) {
            System.out.println(student.getId() + " | " + student.getName() + " | "
                    + student.getEmail() + " | " + student.getPhone());
            try {
                Enrollment enrollment = null;
                for (Enrollment item : system.getStudentEnrollments(student.getId()))
                    if (item.getCourseCode().equals(courseCode)) enrollment = item;
                if (enrollment == null || !enrollment.isGraded())
                    System.out.println("  Grade: Not graded yet");
                else System.out.printf(Locale.US, "  Grade in %s: %.2f%n",
                        courseCode, system.getCourseGrade(student.getId(), courseCode));
            } catch (Exception e) {
                System.out.println("  Grade: " + e.getMessage());
            }
        }
    }

    private static void showInstructors(List<Instructor> list) {
        for (Instructor i : list)
            System.out.println("  " + i.getId() + " - " + i.getName() + " (" + i.getTitle() + ")");
    }

    private static void showPeople() {
        System.out.println("STUDENTS");
        for (Student s : system.getAllStudents()) {
            System.out.println(s.getId() + " | " + s.getName() + " | " + s.getEmail()
                    + " | " + s.getPhone() + " | Courses: " + s.getRegisteredCourses());
            try { System.out.println(system.getStudentTranscript(s.getId())); }
            catch (Exception e) { System.out.println("Grades unavailable: " + e.getMessage()); }
        }
        System.out.println("INSTRUCTORS");
        for (Instructor i : system.getAllInstructors()) {
            System.out.println(i.getId() + " | " + i.getName() + " | " + i.getEmail()
                    + " | " + i.getPhone() + " | " + i.getTitle() + " | " + i.getDepartment());
            try { showCourses(system.getCoursesOfInstructor(i.getId())); }
            catch (Exception e) { System.out.println("Courses unavailable: " + e.getMessage()); }
        }
    }
}