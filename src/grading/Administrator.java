package grading;
public class Administrator extends Person {
    public Administrator(String id, String name, String email, String phone) {
        super(id, name, email, phone);
    }
    @Override
    public Role getRole() { return Role.ADMIN; }
}