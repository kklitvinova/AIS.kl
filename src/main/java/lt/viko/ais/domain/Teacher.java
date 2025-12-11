package lt.viko.ais.domain;

public class Teacher extends User {
    private int teacherId;

    public Teacher(int id, int teacherId, String firstName, String lastName, String username, String password) {
        super(id, firstName, lastName, username, password, Role.TEACHER);
        this.teacherId = teacherId;
    }

    public int getTeacherId() {
        return teacherId;
    }
    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }

    @Override
    public String toString() {
        return "Teacher: " + getFirstName() + " " + getLastName();
    }
}
