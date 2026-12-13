package grading;
import java.util.ArrayList;
public class Student extends Person {
    private ArrayList<String> registeredCourses;
    private ArrayList<String> withdrawnCourses;
    private int withdrawalCount;
    public Student(String id, String name, String email, String phone) {
        super(id, name, email, phone);
        this.registeredCourses = new ArrayList<>();
        this.withdrawnCourses = new ArrayList<>();
        this.withdrawalCount = 0;
    }
    @Override
    public Role getRole() { return Role.STUDENT; }
    public ArrayList<String> getRegisteredCourses() { return registeredCourses; }
    public void addCourse(String code) {
        if (!registeredCourses.contains(code)) registeredCourses.add(code);
        withdrawnCourses.remove(code);
    }
    public void removeCourse(String code) { registeredCourses.remove(code); }
    public void withdrawCourse(String code) {
        removeCourse(code);
        if (!withdrawnCourses.contains(code)) {
            withdrawnCourses.add(code);
            withdrawalCount++;
        }
    }
    public void setWithdrawalCount(int count) { withdrawalCount = Math.max(withdrawalCount, count); }
    public boolean hasWithdrawn(String code) { return withdrawnCourses.contains(code); }
    public ArrayList<String> getWithdrawnCourses() { return new ArrayList<>(withdrawnCourses); }
    public int getWithdrawalCount() { return withdrawalCount; }
    public boolean isRegisteredIn(String code) { return registeredCourses.contains(code); }
}