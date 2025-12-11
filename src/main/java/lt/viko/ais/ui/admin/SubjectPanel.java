package lt.viko.ais.ui.admin;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import lt.viko.ais.domain.Subject;
import lt.viko.ais.domain.Teacher;
import lt.viko.ais.service.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class SubjectPanel {

    @FXML private TableView<SubjectDisplay> table;
    @FXML private TableColumn<SubjectDisplay, Integer> idColumn;
    @FXML private TableColumn<SubjectDisplay, String> nameColumn;
    @FXML private TableColumn<SubjectDisplay, String> teacherColumn;

    private final ISubjectRepository subjectRepo = new SubjectRepository();
    private final ITeacherRepository teacherRepo = new TeacherRepository();
    private final ObservableList<SubjectDisplay> data = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        teacherColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTeacherName()));

        table.setItems(data);
        loadSubjects();
    }

    private void loadSubjects() {
        data.clear();
        List<Subject> subjects = subjectRepo.getAll();

        for (Subject subject : subjects) {
            String teacherName = getAssignedTeacher(subject.getId());
            data.add(new SubjectDisplay(
                    subject.getId(),
                    subject.getName(),
                    teacherName
            ));
        }
    }

    private String getAssignedTeacher(int subjectId) {
        try (Connection conn = lt.viko.ais.data.Database.getConnection()) {
            String sql = "SELECT t.id FROM teacher_subjects ts " +
                    "JOIN teachers t ON ts.teacher_id = t.id " +
                    "WHERE ts.subject_id = ? LIMIT 1";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, subjectId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int teacherId = rs.getInt("id");
                Teacher teacher = teacherRepo.getById(teacherId);
                if (teacher != null) {
                    return teacher.getFirstName() + " " + teacher.getLastName();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "Not assigned";
    }

    @FXML
    private void onRefresh() {
        loadSubjects();
    }

    @FXML
    private void onAdd() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add Subject");
        dialog.setHeaderText("Enter subject name");
        dialog.setContentText("Name:");

        dialog.showAndWait().ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                Subject subject = new Subject(0, name.trim());
                subjectRepo.add(subject);
                loadSubjects();
                showInfo("Subject added successfully!");
            }
        });
    }

    @FXML
    private void onEdit() {
        SubjectDisplay selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Please select a subject to edit.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selected.getName());
        dialog.setTitle("Edit Subject");
        dialog.setHeaderText("Edit subject name");
        dialog.setContentText("Name:");

        dialog.showAndWait().ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                Subject subject = new Subject(selected.getId(), name.trim());
                subjectRepo.update(subject);
                loadSubjects();
                showInfo("Subject updated successfully!");
            }
        });
    }

    @FXML
    private void onDelete() {
        SubjectDisplay selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Please select a subject to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete subject " + selected.getName() + "?");
        confirm.setContentText("This will also remove all related assignments and grades.");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                subjectRepo.delete(selected.getId());
                loadSubjects();
                showInfo("Subject deleted successfully!");
            }
        });
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public static class SubjectDisplay {
        private int id;
        private String name;
        private String teacherName;

        public SubjectDisplay(int id, String name, String teacherName) {
            this.id = id;
            this.name = name;
            this.teacherName = teacherName;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getTeacherName() { return teacherName; }
    }
}