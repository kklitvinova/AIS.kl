package lt.viko.ais.service;

import lt.viko.ais.data.Database;
import lt.viko.ais.domain.Grade;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GradeRepository implements IGradeRepository {

    @Override
    public List<Grade> getAll() {
        List<Grade> grades = new ArrayList<>();
        String sql = "SELECT * FROM grades ORDER BY grade_date DESC";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                grades.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all grades: " + e.getMessage());
            e.printStackTrace();
        }
        return grades;
    }

    @Override
    public List<Grade> getByStudentId(int studentId) {
        List<Grade> grades = new ArrayList<>();
        String sql = "SELECT * FROM grades WHERE student_id = ? ORDER BY grade_date DESC";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                grades.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting grades for student " + studentId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return grades;
    }

    @Override
    public List<Grade> getByTeacherId(int teacherId) {
        List<Grade> grades = new ArrayList<>();
        String sql = "SELECT * FROM grades WHERE teacher_id = ? ORDER BY grade_date DESC";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, teacherId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                grades.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting grades for teacher " + teacherId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return grades;
    }

    @Override
    public void add(Grade grade) {
        String sql = "INSERT INTO grades (student_id, subject_id, teacher_id, value, grade_date, comment) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            System.out.println("=== Adding Grade to Database ===");
            System.out.println("Student ID: " + grade.getStudentId());
            System.out.println("Subject ID: " + grade.getSubjectId());
            System.out.println("Teacher ID: " + grade.getTeacherId());
            System.out.println("Value: " + grade.getValue());
            System.out.println("Date: " + grade.getDate());
            System.out.println("Comment: " + grade.getComment());

            stmt.setInt(1, grade.getStudentId());
            stmt.setInt(2, grade.getSubjectId());
            stmt.setInt(3, grade.getTeacherId());
            stmt.setInt(4, grade.getValue());
            stmt.setString(5, grade.getDate());
            stmt.setString(6, grade.getComment());

            int rowsAffected = stmt.executeUpdate();
            System.out.println("Rows affected: " + rowsAffected);

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int generatedId = rs.getInt(1);
                grade.setId(generatedId);
                System.out.println("Generated grade ID: " + generatedId);
            }

            System.out.println("✓ Grade added successfully to database!");

        } catch (SQLException e) {
            System.err.println("❌ ERROR adding grade: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to add grade: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Grade grade) {
        String sql = "UPDATE grades SET value = ?, grade_date = ?, comment = ? WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, grade.getValue());
            stmt.setString(2, grade.getDate());
            stmt.setString(3, grade.getComment());
            stmt.setInt(4, grade.getId());

            int rowsAffected = stmt.executeUpdate();
            System.out.println("Updated grade ID " + grade.getId() + ", rows affected: " + rowsAffected);

        } catch (SQLException e) {
            System.err.println("Error updating grade: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to update grade: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM grades WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            System.out.println("Deleted grade ID " + id + ", rows affected: " + rowsAffected);

        } catch (SQLException e) {
            System.err.println("Error deleting grade: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to delete grade: " + e.getMessage(), e);
        }
    }

    private Grade mapRow(ResultSet rs) throws SQLException {
        return new Grade(
                rs.getInt("id"),
                rs.getInt("student_id"),
                rs.getInt("subject_id"),
                rs.getInt("teacher_id"),
                rs.getInt("value"),
                rs.getString("grade_date"),
                rs.getString("comment")
        );
    }
}