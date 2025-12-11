package lt.viko.ais.domain;

/**
 * Grade class representing a student's grade in a subject
 * Demonstrates encapsulation with private fields and getters/setters
 */
public class Grade {
    private int id;
    private int studentId;
    private int subjectId;
    private int teacherId;
    private int value;
    private String date;
    private String comment;

    public Grade() {}

    public Grade(int id, int studentId, int subjectId, int teacherId, int value, String date) {
        this.id = id;
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.teacherId = teacherId;
        this.value = value;
        this.date = date;
        this.comment = null;
    }

    public Grade(int id, int studentId, int subjectId, int teacherId, int value, String date, String comment) {
        this.id = id;
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.teacherId = teacherId;
        this.value = value;
        this.date = date;
        this.comment = comment;
    }

    // Getters and Setters (Encapsulation)
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    @Override
    public String toString() {
        return String.format("Grade{id=%d, value=%d, date=%s, comment=%s}",
                id, value, date, comment != null ? comment : "No comment");
    }
}