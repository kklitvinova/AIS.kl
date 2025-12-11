package lt.viko.ais.ui.admin;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import lt.viko.ais.domain.Role;
import lt.viko.ais.domain.Teacher;
import lt.viko.ais.domain.User;
import lt.viko.ais.service.*;

import java.util.List;

public class TeacherPanel {

    @FXML private TableView<Teacher> table;
    @FXML private TableColumn<Teacher, Integer> idColumn;
    @FXML private TableColumn<Teacher, String> firstNameColumn;
    @FXML private TableColumn<Teacher, String> lastNameColumn;
    @FXML private TableColumn<Teacher, String> usernameColumn;
    @FXML private TextField searchField;
    @FXML private Label totalLabel;

    private final ITeacherRepository teacherRepo = new TeacherRepository();
    private final IUserRepository userRepo = new UserRepository();
    private final ObservableList<Teacher> allTeachers = FXCollections.observableArrayList();
    private FilteredList<Teacher> filteredData;

    @FXML
    private void initialize() {
        setupTable();
        setupFilters();
        loadTeachers();
    }

    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("teacherId"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));

        table.setSortPolicy(tv -> {
            tv.getItems().sort(tv.getComparator());
            return true;
        });
    }

    private void setupFilters() {
        filteredData = new FilteredList<>(allTeachers, p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateFilters();
        });

        SortedList<Teacher> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sortedData);
    }

    private void updateFilters() {
        filteredData.setPredicate(teacher -> {
            String searchText = searchField.getText();

            if (searchText == null || searchText.trim().isEmpty()) {
                return true;
            }

            String lowerCaseFilter = searchText.toLowerCase();
            return teacher.getFirstName().toLowerCase().contains(lowerCaseFilter)
                    || teacher.getLastName().toLowerCase().contains(lowerCaseFilter)
                    || teacher.getUsername().toLowerCase().contains(lowerCaseFilter)
                    || String.valueOf(teacher.getTeacherId()).contains(lowerCaseFilter);
        });

        updateTotalLabel();
    }

    private void updateTotalLabel() {
        int filtered = filteredData.size();
        int total = allTeachers.size();
        if (filtered == total) {
            totalLabel.setText(String.format("Total: %d teachers", total));
        } else {
            totalLabel.setText(String.format("Showing: %d of %d teachers", filtered, total));
        }
    }

    private void loadTeachers() {
        allTeachers.clear();
        List<Teacher> all = teacherRepo.getAll();
        allTeachers.addAll(all);
        updateTotalLabel();
    }

    @FXML
    private void onClearFilters() {
        searchField.clear();
    }

    @FXML
    private void onAdd() {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Add Teacher");
        dialog.setHeaderText("Enter teacher information");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField firstNameField = new TextField();
        firstNameField.setPromptText("First Name");
        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Last Name");

        Label infoLabel = new Label("Username and password will be generated automatically:\n" +
                "Username = first name (lowercase)\n" +
                "Password = last name (lowercase)");
        infoLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 12px;");

        grid.add(new Label("First Name:"), 0, 0);
        grid.add(firstNameField, 1, 0);
        grid.add(new Label("Last Name:"), 0, 1);
        grid.add(lastNameField, 1, 1);
        grid.add(infoLabel, 0, 2, 2, 1);

        dialog.getDialogPane().setContent(grid);
        firstNameField.requestFocus();

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                String firstName = firstNameField.getText().trim();
                String lastName = lastNameField.getText().trim();

                if (firstName.isEmpty() || lastName.isEmpty()) {
                    showError("All fields are required!");
                    return null;
                }

                User user = new User(0, firstName, lastName,
                        firstName.toLowerCase(),
                        lastName.toLowerCase(),
                        Role.TEACHER);
                return user;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(user -> {
            try {
                userRepo.add(user);

                Teacher teacher = new Teacher(user.getId(), 0,
                        user.getFirstName(), user.getLastName(),
                        user.getUsername(), user.getPassword());
                teacherRepo.add(teacher);

                loadTeachers();
                showSuccess(String.format("✓ Teacher added successfully!\n\nLogin credentials:\nUsername: %s\nPassword: %s",
                        user.getUsername(), user.getPassword()));
            } catch (Exception e) {
                showError("Failed to add teacher: " + e.getMessage());
            }
        });
    }

    @FXML
    private void onEdit() {
        Teacher selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Please select a teacher to edit.");
            return;
        }

        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Edit Teacher");
        dialog.setHeaderText("Edit teacher: " + selected.getFirstName() + " " + selected.getLastName());

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField firstNameField = new TextField(selected.getFirstName());
        TextField lastNameField = new TextField(selected.getLastName());
        TextField usernameField = new TextField(selected.getUsername());
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Leave empty to keep current");

        grid.add(new Label("First Name:"), 0, 0);
        grid.add(firstNameField, 1, 0);
        grid.add(new Label("Last Name:"), 0, 1);
        grid.add(lastNameField, 1, 1);
        grid.add(new Label("Username:"), 0, 2);
        grid.add(usernameField, 1, 2);
        grid.add(new Label("New Password:"), 0, 3);
        grid.add(passwordField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                String firstName = firstNameField.getText().trim();
                String lastName = lastNameField.getText().trim();
                String username = usernameField.getText().trim();
                String password = passwordField.getText().trim();

                if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty()) {
                    showError("First name, last name and username are required!");
                    return null;
                }

                User user = userRepo.findById(selected.getId());
                if (user != null) {
                    user.setFirstName(firstName);
                    user.setLastName(lastName);
                    user.setUsername(username);
                    if (!password.isEmpty()) {
                        user.setPassword(password);
                    }
                }

                return user;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(user -> {
            try {
                userRepo.update(user);
                loadTeachers();
                showSuccess("✓ Teacher updated successfully!");
            } catch (Exception e) {
                showError("Failed to update teacher: " + e.getMessage());
            }
        });
    }

    @FXML
    private void onDelete() {
        Teacher selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Please select a teacher to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete teacher?");
        confirm.setContentText(String.format("Are you sure you want to delete %s %s?\n" +
                        "This will also remove:\n- Their user account\n- Subject assignments\n- All grades they've given",
                selected.getFirstName(), selected.getLastName()));

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    userRepo.delete(selected.getId());
                    loadTeachers();
                    showSuccess("✓ Teacher deleted successfully!");
                } catch (Exception e) {
                    showError("Failed to delete teacher: " + e.getMessage());
                }
            }
        });
    }

    private void showSuccess(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showWarning(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}