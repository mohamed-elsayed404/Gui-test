package grading;
import java.util.ArrayList;
public class Instructor extends Person {
    private AcademicTitle title;
    private String department;
    private ArrayList<String> coursesTaught;
    public Instructor(String id, String name, String email, String phone, AcademicTitle title, String department) {
        super(id, name, email, phone);
        this.title = title;
        this.department = department;
        this.coursesTaught = new ArrayList<>();
    }
    @Override
    public Role getRole() { return Role.INSTRUCTOR; }
    public AcademicTitle getTitle() {
        return title;
    }
    public void setTitle(AcademicTitle title) {
        this.title = title;
    }
    public String getDepartment() {
        return department;
    }
    public void setDepartment(String department) {
        this.department = department;
    }
    public ArrayList<String> getCoursesTaught() {
        return coursesTaught;
    }
    public void addCourse(String code) {
        if (code != null && !coursesTaught.contains(code)) {
            coursesTaught.add(code);
        }
    }
    public void removeCourse(String code) {
        coursesTaught.remove(code);
    }
    @Override
    public String toString() {
        return super.toString() + " | Title: " + title + " | Department: " + department;
    }
}
