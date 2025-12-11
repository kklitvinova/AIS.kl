package lt.viko.ais.ui.admin;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import lt.viko.ais.domain.Subject;
import lt.viko.ais.domain.Teacher;
import lt.viko.ais.service.*;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class AssignTeacherPanel {

    @FXML private ComboBox<Teacher> teacherCombo;
    @FXML private ComboBox<Subject> subjectCombo;
    @FXML private Label statusLabel;

    private final ITeacherRepository teacherRepo = new TeacherRepository();
    private final ISubjectRepository subjectRepo = new SubjectRepository();

    @FXML
    private void initialize() {
        loadTeachers();
        loadSubjects();
    }

    private void loadTeachers() {
        teacherCombo.setItems(FXCollections.observableArrayList(teacherRepo.getAll()));
    }

    private void loadSubjects() {
        subjectCombo.setItems(FXCollections.observableArrayList(subjectRepo.getAll()));
    }

    @FXML
    private void onAssign() {
        Teacher teacher = teacherCombo.getValue();
        Subject subject = subjectCombo.getValue();

        if (teacher == null || subject == null) {
            statusLabel.setText("Please select both teacher and subject");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        try {
            String sql = "INSERT OR IGNORE INTO teacher_subjects (teacher_id, subject_id) VALUES (?, ?)";
            try (Connection conn = lt.viko.ais.data.Database.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, teacher.getTeacherId());
                stmt.setInt(2, subject.getId());
                stmt.executeUpdate();

                statusLabel.setText("Assignment successful!");
                statusLabel.setStyle("-fx-text-fill: green;");
            }
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }
}
