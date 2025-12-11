package lt.viko.ais.service;

import lt.viko.ais.data.Database;
import lt.viko.ais.domain.Teacher;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeacherRepository implements ITeacherRepository {

    @Override
    public List<Teacher> getAll() {
        List<Teacher> teachers = new ArrayList<>();
        String sql = "SELECT t.id as teacher_id, u.* FROM teachers t " +
                "JOIN users u ON t.user_id = u.id " +
                "ORDER BY u.last_name, u.first_name";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                teachers.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return teachers;
    }

    @Override
    public Teacher getById(int id) {
        String sql = "SELECT t.id as teacher_id, u.* FROM teachers t " +
                "JOIN users u ON t.user_id = u.id WHERE t.id = ?";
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
    public Teacher getByUserId(int userId) {
        String sql = "SELECT t.id as teacher_id, u.* FROM teachers t " +
                "JOIN users u ON t.user_id = u.id WHERE u.id = ?";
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
    public void add(Teacher teacher) {
        String sql = "INSERT INTO teachers (user_id) VALUES (?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, teacher.getId());
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                teacher.setTeacherId(rs.getInt(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to add teacher: " + e.getMessage());
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM teachers WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Teacher mapRow(ResultSet rs) throws SQLException {
        return new Teacher(
                rs.getInt("id"),
                rs.getInt("teacher_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("username"),
                rs.getString("password")
        );
    }
}