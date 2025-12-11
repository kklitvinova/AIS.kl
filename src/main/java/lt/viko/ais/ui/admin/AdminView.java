package lt.viko.ais.ui.admin;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

public class AdminView {

    @FXML private StackPane contentPane;
    @FXML private Button studentsBtn;
    @FXML private Button teachersBtn;
    @FXML private Button groupsBtn;
    @FXML private Button subjectsBtn;
    @FXML private Button assignTeacherBtn;
    @FXML private Button assignGroupBtn;

    @FXML
    private void initialize() {
        showStudents();
    }

    private void setContent(Node node) {
        contentPane.getChildren().setAll(node);
    }

    private void setActiveButton(Button activeBtn) {
        studentsBtn.getStyleClass().remove("sidebar-button-active");
        teachersBtn.getStyleClass().remove("sidebar-button-active");
        groupsBtn.getStyleClass().remove("sidebar-button-active");
        subjectsBtn.getStyleClass().remove("sidebar-button-active");
        assignTeacherBtn.getStyleClass().remove("sidebar-button-active");
        assignGroupBtn.getStyleClass().remove("sidebar-button-active");

        activeBtn.getStyleClass().add("sidebar-button-active");
    }

    @FXML
    private void showStudents() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/studentpanel.fxml"));
            Node node = loader.load();
            setContent(node);
            setActiveButton(studentsBtn);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to load student panel: " + e.getMessage());
        }
    }

    @FXML
    private void showTeachers() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/teacherpanel.fxml"));
            Node node = loader.load();
            setContent(node);
            setActiveButton(teachersBtn);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to load teacher panel: " + e.getMessage());
        }
    }

    @FXML
    private void showGroups() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/grouppanel.fxml"));
            Node node = loader.load();
            setContent(node);
            setActiveButton(groupsBtn);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to load group panel: " + e.getMessage());
        }
    }

    @FXML
    private void showSubjects() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/subjectpanel.fxml"));
            Node node = loader.load();
            setContent(node);
            setActiveButton(subjectsBtn);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to load subject panel: " + e.getMessage());
        }
    }

    @FXML
    private void showAssignTeacher() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/assignteacherpanel.fxml"));
            Node node = loader.load();
            setContent(node);
            setActiveButton(assignTeacherBtn);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to load assign teacher panel: " + e.getMessage());
        }
    }

    @FXML
    private void showAssignGroup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/assigngrouppanel.fxml"));
            Node node = loader.load();
            setContent(node);
            setActiveButton(assignGroupBtn);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to load assign group panel: " + e.getMessage());
        }
    }

    @FXML
    private void logout() {
        contentPane.getScene().getWindow().hide();
    }
}