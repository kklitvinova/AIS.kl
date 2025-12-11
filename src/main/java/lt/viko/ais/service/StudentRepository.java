package lt.viko.ais.service;

import lt.viko.ais.data.Database;
import lt.viko.ais.domain.Group;
import lt.viko.ais.domain.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentRepository implements IStudentRepository {

    @Override
    public List<Student> getAll() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT s.*, g.name as group_name, " +
                "u.username, u.password " +
                "FROM students s " +
                "LEFT JOIN groups g ON s.group_id = g.id " +
                "LEFT JOIN users u ON s.user_id = u.id";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                students.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    @Override
    public Student getById(int id) {
        String sql = "SELECT s.*, g.name as group_name, " +
                "u.username, u.password " +
                "FROM students s " +
                "LEFT JOIN groups g ON s.group_id = g.id " +
                "LEFT JOIN users u ON s.user_id = u.id " +
                "WHERE s.id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Student getByUserId(int userId) {
        String sql = "SELECT s.*, g.name as group_name, " +
                "u.username, u.password " +
                "FROM students s " +
                "LEFT JOIN groups g ON s.group_id = g.id " +
                "LEFT JOIN users u ON s.user_id = u.id " +
                "WHERE s.user_id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void add(Student student) {
        String sql = "INSERT INTO students (user_id, group_id, first_name, last_name, email) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setObject(1, null);
            stmt.setObject(2, student.getGroupId() > 0 ? student.getGroupId() : null);
            stmt.setString(3, student.getFirstName());
            stmt.setString(4, student.getLastName());
            stmt.setString(5, student.getEmail());
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                student.setStudentId(rs.getInt(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to add student: " + e.getMessage());
        }
    }

    @Override
    public void update(Student student) {
        String sql = "UPDATE students SET group_id = ?, first_name = ?, last_name = ?, email = ? " +
                "WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, student.getGroupId() > 0 ? student.getGroupId() : null);
            stmt.setString(2, student.getFirstName());
            stmt.setString(3, student.getLastName());
            stmt.setString(4, student.getEmail());
            stmt.setInt(5, student.getStudentId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to update student: " + e.getMessage());
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to delete student: " + e.getMessage());
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();

        s.setStudentId(rs.getInt("id"));
        s.setEmail(rs.getString("email"));

        int userId = rs.getInt("user_id");
        if (!rs.wasNull()) {
            s.setId(userId);
            s.setUsername(rs.getString("username"));
            s.setPassword(rs.getString("password"));
        }

        s.setFirstName(rs.getString("first_name"));
        s.setLastName(rs.getString("last_name"));

        int groupId = rs.getInt("group_id");
        if (!rs.wasNull()) {
            Group g = new Group();
            g.setId(groupId);
            g.setName(rs.getString("group_name"));
            s.setGroup(g);
        }

        return s;
    }
}