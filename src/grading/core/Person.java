package grading.core;
public abstract class Person {
    private String id;
    private String name;
    private String email;
    private String phone;

    protected Person(String id, String name, String email, String phone) {
        this.id = normalizeId(required(id, "ID"));
        setName(name); setEmail(email); setPhone(phone);
    }
    public String getId()    { return id; }
    public String getName()  { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    public void setName(String name)   { this.name = required(name, "Name"); }
    public void setEmail(String email) { this.email = validEmail(email); }
    public void setPhone(String phone) { this.phone = validPhone(phone); }

    static String normalizeId(String value) {
        return value == null ? null : value.trim().toUpperCase(java.util.Locale.ROOT);
    }

    static String required(String value, String label) {
        if (value == null || value.trim().isEmpty())
            throw new IllegalArgumentException(label + " is required.");
        return value.trim();
    }

    static String validEmail(String value) {
        String email = required(value, "Email");
        if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new IllegalArgumentException("Invalid email address.");
        return email;
    }

    static String validPhone(String value) {
        String phone = required(value, "Phone");
        if (!phone.matches("\\+?[0-9 ()-]+") || phone.replaceAll("[^0-9]", "").length() < 7
                || phone.replaceAll("[^0-9]", "").length() > 15)
            throw new IllegalArgumentException("Invalid phone number (7 to 15 digits required).");
        return phone;
    }

    public abstract Role getRole();
    @Override
    public String toString() {
        return "[" + getRole() + "] ID: " + id + " | Name: " + name
             + " | Email: " + email + " | Phone: " + phone;
    }
}
