package lt.viko.ais.ui.admin;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import lt.viko.ais.domain.Group;
import lt.viko.ais.domain.Subject;
import lt.viko.ais.service.*;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class AssignGroupPanel {

    @FXML private ComboBox<Group> groupCombo;
    @FXML private ComboBox<Subject> subjectCombo;
    @FXML private Label statusLabel;

    private final IGroupRepository groupRepo = new GroupRepository();
    private final ISubjectRepository subjectRepo = new SubjectRepository();

    @FXML
    private void initialize() {
        loadGroups();
        loadSubjects();
    }

    private void loadGroups() {
        groupCombo.setItems(FXCollections.observableArrayList(groupRepo.getAll()));
    }

    private void loadSubjects() {
        subjectCombo.setItems(FXCollections.observableArrayList(subjectRepo.getAll()));
    }

    @FXML
    private void onAssign() {
        Group group = groupCombo.getValue();
        Subject subject = subjectCombo.getValue();

        if (group == null || subject == null) {
            statusLabel.setText("Please select both group and subject");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        try {
            String sql = "INSERT OR IGNORE INTO group_subjects (group_id, subject_id) VALUES (?, ?)";
            try (Connection conn = lt.viko.ais.data.Database.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, group.getId());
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