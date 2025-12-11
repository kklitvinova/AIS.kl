package lt.viko.ais.ui;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import lt.viko.ais.domain.Role;
import lt.viko.ais.domain.Student;
import lt.viko.ais.domain.Teacher;
import lt.viko.ais.domain.User;
import lt.viko.ais.service.*;
import lt.viko.ais.ui.student.StudentView;
import lt.viko.ais.ui.teacher.TeacherView;

import java.net.URL;

public class LoginView {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private VBox errorBox;

    private final IUserRepository userRepo = new UserRepository();
    private final ITeacherRepository teacherRepo = new TeacherRepository();
    private final IStudentRepository studentRepo = new StudentRepository();

    @FXML
    private void initialize() {

        passwordField.setOnAction(e -> onLoginClicked());


        if (errorBox != null) {
            errorBox.setVisible(false);
            errorBox.setManaged(false);
        }
    }

    @FXML
    private void onLoginClicked() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();


        hideError();


        if (username.isEmpty() && password.isEmpty()) {
            showError("⚠️ Please enter your username and password");
            return;
        }

        if (username.isEmpty()) {
            showError("⚠️ Username is required");
            usernameField.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            showError("⚠️ Password is required");
            passwordField.requestFocus();
            return;
        }

        User user = userRepo.findByUsername(username);

        if (user == null) {
            showError("❌ User not found. Please check your username.");
            shakeAnimation();
            return;
        }

        if (!user.getPassword().equals(password)) {
            showError("❌ Incorrect password. Please try again.");
            shakeAnimation();
            passwordField.clear();
            passwordField.requestFocus();
            return;
        }


        System.out.println("=== POLYMORPHISM DEMONSTRATION ===");
        System.out.println(user.showInformation());
        System.out.println("==================================");

        try {
            if (user.getRole() == Role.ADMIN) {
                openAdminView(user);
            } else if (user.getRole() == Role.TEACHER) {
                openTeacherView(user);
            } else if (user.getRole() == Role.STUDENT) {
                openStudentView(user);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("❌ Error opening application: " + e.getMessage());
        }
    }

    private void showError(String message) {
        if (errorBox != null && errorLabel != null) {
            errorLabel.setText(message);
            errorBox.setVisible(true);
            errorBox.setManaged(true);

            FadeTransition fade = new FadeTransition(Duration.millis(300), errorBox);
            fade.setFromValue(0.0);
            fade.setToValue(1.0);
            fade.play();
        }
    }

    private void hideError() {
        if (errorBox != null) {
            errorBox.setVisible(false);
            errorBox.setManaged(false);
        }
    }

    private void shakeAnimation() {
        if (errorBox != null && errorBox.isVisible()) {
            TranslateTransition shake = new TranslateTransition(Duration.millis(50), errorBox);
            shake.setFromX(0);
            shake.setByX(10);
            shake.setCycleCount(6);
            shake.setAutoReverse(true);
            shake.play();
        }
    }

    private void openAdminView(User user) {
        try {
            URL fxml = getClass().getResource("/adminview.fxml");
            if (fxml == null) {
                showError("❌ Admin view not found");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxml);
            Scene scene = new Scene(loader.load(), 1200, 700);

            URL css = getClass().getResource("/styles.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            Stage stage = new Stage();
            stage.setTitle("Admin Panel - " + user.getFirstName() + " " + user.getLastName());
            stage.setScene(scene);
            stage.setMaximized(true);
            stage.show();

            closeLoginWindow();

        } catch (Exception e) {
            e.printStackTrace();
            showError("❌ Failed to open admin panel: " + e.getMessage());
        }
    }

    private void openTeacherView(User user) {
        try {
            URL fxml = getClass().getResource("/teacherview.fxml");
            if (fxml == null) {
                showError("❌ Teacher view not found");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxml);
            Scene scene = new Scene(loader.load(), 1100, 700);

            URL css = getClass().getResource("/styles.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            TeacherView controller = loader.getController();
            Teacher teacher = teacherRepo.getByUserId(user.getId());

            if (teacher == null) {
                showError("❌ Teacher profile not found. Please contact administrator.");
                return;
            }

            controller.setTeacher(teacher);

            Stage stage = new Stage();
            stage.setTitle("Teacher Panel - " + teacher.getFirstName() + " " + teacher.getLastName());
            stage.setScene(scene);
            stage.setMaximized(true);
            stage.show();

            closeLoginWindow();

        } catch (Exception e) {
            e.printStackTrace();
            showError("❌ Failed to open teacher panel: " + e.getMessage());
        }
    }

    private void openStudentView(User user) {
        try {
            URL fxml = getClass().getResource("/studentview.fxml");
            if (fxml == null) {
                showError("❌ Student view not found");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxml);
            Scene scene = new Scene(loader.load(), 900, 600);

            URL css = getClass().getResource("/styles.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            StudentView controller = loader.getController();

            Student student = studentRepo.getByUserId(user.getId());

            if (student == null) {
                showError("❌ Student profile not found. Please contact administrator.");
                return;
            }

            controller.setUser(user);

            Stage stage = new Stage();
            stage.setTitle("Student Panel - " + user.getFirstName() + " " + user.getLastName());
            stage.setScene(scene);
            stage.setMaximized(false);
            stage.show();

            closeLoginWindow();

        } catch (Exception e) {
            e.printStackTrace();
            showError("❌ Failed to open student panel: " + e.getMessage());
        }
    }

    private void closeLoginWindow() {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.close();
    }
}