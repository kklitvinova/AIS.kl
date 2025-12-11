package lt.viko.ais.domain;

/**
 * Student class demonstrating:
 * - Inheritance: extends User
 * - Polymorphism: overrides showInformation()
 * - Encapsulation: private fields with getters/setters
 */
public class Student extends User {
    private int studentId;
    private String email;
    private Group group;

    public Student() {
        super();
    }

    public Student(int id, int studentId, String firstName, String lastName,
                   String username, String password, String email, Group group) {
        super(id, firstName, lastName, username, password, Role.STUDENT);
        this.studentId = studentId;
        this.email = email;
        this.group = group;
    }

    /**
     * Polymorphic method override
     * Demonstrates different behavior for Student role
     */
    @Override
    public String showInformation() {
        String groupInfo = group != null ? group.getName() : "No group assigned";
        return "👨‍🎓 Student: " + getFirstName() + " " + getLastName() +
                " | Group: " + groupInfo + " | Email: " + (email != null ? email : "N/A");
    }

    // Getters and Setters
    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Group getGroup() {
        return group;
    }

    public void setGroup(Group group) {
        this.group = group;
    }

    public int getGroupId() {
        return group != null ? group.getId() : 0;
    }

    public void setGroupId(int groupId) {
        if (this.group == null) {
            this.group = new Group();
        }
        this.group.setId(groupId);
    }

    @Override
    public String toString() {
        return getFirstName() + " " + getLastName() +
                (group != null ? " (" + group.getName() + ")" : "");
    }
}