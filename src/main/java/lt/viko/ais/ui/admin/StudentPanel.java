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
import lt.viko.ais.domain.Group;
import lt.viko.ais.domain.Role;
import lt.viko.ais.domain.Student;
import lt.viko.ais.domain.User;
import lt.viko.ais.service.*;

import java.util.List;

public class StudentPanel {

    @FXML private TableView<Student> table;
    @FXML private TableColumn<Student, Integer> idColumn;
    @FXML private TableColumn<Student, String> firstNameColumn;
    @FXML private TableColumn<Student, String> lastNameColumn;
    @FXML private TableColumn<Student, String> emailColumn;
    @FXML private TableColumn<Student, String> groupColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<Group> groupFilter;
    @FXML private Label totalLabel;

    private final IStudentRepository studentRepo = new StudentRepository();
    private final IGroupRepository groupRepo = new GroupRepository();
    private final IUserRepository userRepo = new UserRepository();
    private final ObservableList<Student> allStudents = FXCollections.observableArrayList();
    private FilteredList<Student> filteredData;

    @FXML
    private void initialize() {
        setupTable();
        setupFilters();
        loadStudents();
        loadGroupFilter();
    }

    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

        groupColumn.setCellValueFactory(cellData -> {
            Group group = cellData.getValue().getGroup();
            return new javafx.beans.property.SimpleStringProperty(
                    group != null ? group.getName() : "No group"
            );
        });

        table.setSortPolicy(tv -> {
            tv.getItems().sort(tv.getComparator());
            return true;
        });
    }

    private void setupFilters() {
        filteredData = new FilteredList<>(allStudents, p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateFilters();
        });

        groupFilter.setOnAction(e -> updateFilters());

        SortedList<Student> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sortedData);
    }

    private void updateFilters() {
        filteredData.setPredicate(student -> {
            String searchText = searchField.getText();
            boolean matchesSearch = true;

            if (searchText != null && !searchText.trim().isEmpty()) {
                String lowerCaseFilter = searchText.toLowerCase();
                matchesSearch = student.getFirstName().toLowerCase().contains(lowerCaseFilter)
                        || student.getLastName().toLowerCase().contains(lowerCaseFilter)
                        || String.valueOf(student.getStudentId()).contains(lowerCaseFilter)
                        || (student.getEmail() != null && student.getEmail().toLowerCase().contains(lowerCaseFilter));
            }

            Group selectedGroup = groupFilter.getValue();
            boolean matchesGroup = true;

            if (selectedGroup != null) {
                matchesGroup = student.getGroup() != null
                        && student.getGroup().getId() == selectedGroup.getId();
            }

            return matchesSearch && matchesGroup;
        });

        updateTotalLabel();
    }

    private void updateTotalLabel() {
        int filtered = filteredData.size();
        int total = allStudents.size();
        if (filtered == total) {
            totalLabel.setText(String.format("Total: %d students", total));
        } else {
            totalLabel.setText(String.format("Showing: %d of %d students", filtered, total));
        }
    }

    private void loadStudents() {
        allStudents.clear();
        List<Student> all = studentRepo.getAll();
        allStudents.addAll(all);
        updateTotalLabel();
    }

    private void loadGroupFilter() {
        List<Group> groups = groupRepo.getAll();
        groupFilter.getItems().clear();
        groupFilter.getItems().add(null);
        groupFilter.getItems().addAll(groups);
        groupFilter.setPromptText("All groups");

        groupFilter.setButtonCell(new ListCell<Group>() {
            @Override
            protected void updateItem(Group item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("All groups");
                } else {
                    setText(item.getName());
                }
            }
        });
    }

    @FXML
    private void onClearFilters() {
        searchField.clear();
        groupFilter.setValue(null);
        updateFilters();
    }

    @FXML
    private void onAdd() {
        Dialog<Student> dialog = new Dialog<>();
        dialog.setTitle("Add Student");
        dialog.setHeaderText("Enter student information");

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
        TextField emailField = new TextField();
        emailField.setPromptText("Email (optional)");

        ComboBox<Group> groupCombo = new ComboBox<>();
        groupCombo.setItems(FXCollections.observableArrayList(groupRepo.getAll()));
        groupCombo.setPromptText("Select Group (Optional)");

        Label infoLabel = new Label("Login will be created automatically:\nUsername = first name (lowercase)\nPassword = last name (lowercase)");
        infoLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 11px;");

        grid.add(new Label("First Name:"), 0, 0);
        grid.add(firstNameField, 1, 0);
        grid.add(new Label("Last Name:"), 0, 1);
        grid.add(lastNameField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Group:"), 0, 3);
        grid.add(groupCombo, 1, 3);
        grid.add(infoLabel, 0, 4, 2, 1);

        dialog.getDialogPane().setContent(grid);
        firstNameField.requestFocus();

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                String firstName = firstNameField.getText().trim();
                String lastName = lastNameField.getText().trim();
                String email = emailField.getText().trim();

                if (firstName.isEmpty() || lastName.isEmpty()) {
                    showError("First name and last name are required!");
                    return null;
                }

                String username = firstName.toLowerCase();
                String password = lastName.toLowerCase();

                User existingUser = userRepo.findByUsername(username);
                if (existingUser != null) {
                    showError("A user with username '" + username + "' already exists!\nPlease use a different first name.");
                    return null;
                }

                Student student = new Student();
                student.setFirstName(firstName);
                student.setLastName(lastName);
                student.setEmail(email.isEmpty() ? null : email);

                Group selectedGroup = groupCombo.getValue();
                if (selectedGroup != null) {
                    student.setGroup(selectedGroup);
                }

                student.setUsername(username);
                student.setPassword(password);
                student.setRole(Role.STUDENT);

                return student;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(student -> {
            try {
                System.out.println("=== Creating new student ===");
                System.out.println("Name: " + student.getFirstName() + " " + student.getLastName());
                System.out.println("Username: " + student.getUsername());
                System.out.println("Password: " + student.getPassword());

                User user = new User();
                user.setFirstName(student.getFirstName());
                user.setLastName(student.getLastName());
                user.setUsername(student.getUsername());
                user.setPassword(student.getPassword());
                user.setRole(Role.STUDENT);

                userRepo.add(user);
                System.out.println("✓ User created with ID: " + user.getId());

                student.setId(user.getId()); // Set the user_id
                studentRepo.add(student);
                System.out.println("✓ Student created with ID: " + student.getStudentId());

                updateStudentUserId(student.getStudentId(), user.getId());

                loadStudents();
                showSuccess(String.format("✓ Student added successfully!\n\nLogin credentials:\nUsername: %s\nPassword: %s",
                        user.getUsername(), user.getPassword()));
            } catch (Exception e) {
                System.err.println("❌ Failed to add student: " + e.getMessage());
                e.printStackTrace();
                showError("Failed to add student: " + e.getMessage());
            }
        });
    }

    private void updateStudentUserId(int studentId, int userId) {
        String sql = "UPDATE students SET user_id = ? WHERE id = ?";
        try (java.sql.Connection conn = lt.viko.ais.data.Database.getConnection();
             java.sql.PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, studentId);
            stmt.executeUpdate();
            System.out.println("✓ Updated student record with user_id: " + userId);

        } catch (java.sql.SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to update student user_id: " + e.getMessage());
        }
    }

    @FXML
    private void onEdit() {
        Student selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Please select a student to edit.");
            return;
        }

        Dialog<Student> dialog = new Dialog<>();
        dialog.setTitle("Edit Student");
        dialog.setHeaderText("Edit student: " + selected.getFirstName() + " " + selected.getLastName());

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField firstNameField = new TextField(selected.getFirstName());
        TextField lastNameField = new TextField(selected.getLastName());
        TextField emailField = new TextField(selected.getEmail() != null ? selected.getEmail() : "");

        ComboBox<Group> groupCombo = new ComboBox<>();
        groupCombo.setItems(FXCollections.observableArrayList(groupRepo.getAll()));
        if (selected.getGroup() != null) {
            groupCombo.setValue(selected.getGroup());
        }

        grid.add(new Label("First Name:"), 0, 0);
        grid.add(firstNameField, 1, 0);
        grid.add(new Label("Last Name:"), 0, 1);
        grid.add(lastNameField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Group:"), 0, 3);
        grid.add(groupCombo, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                String firstName = firstNameField.getText().trim();
                String lastName = lastNameField.getText().trim();
                String email = emailField.getText().trim();

                if (firstName.isEmpty() || lastName.isEmpty()) {
                    showError("First name and last name are required!");
                    return null;
                }

                selected.setFirstName(firstName);
                selected.setLastName(lastName);
                selected.setEmail(email.isEmpty() ? null : email);

                Group selectedGroup = groupCombo.getValue();
                selected.setGroup(selectedGroup);

                return selected;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(student -> {
            try {
                studentRepo.update(student);

                if (student.getId() > 0) {
                    User user = userRepo.findById(student.getId());
                    if (user != null) {
                        user.setFirstName(student.getFirstName());
                        user.setLastName(student.getLastName());
                        userRepo.update(user);
                    }
                }

                loadStudents();
                showSuccess("✓ Student updated successfully!");
            } catch (Exception e) {
                showError("Failed to update student: " + e.getMessage());
            }
        });
    }

    @FXML
    private void onDelete() {
        Student selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Please select a student to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete student?");
        confirm.setContentText(String.format("Are you sure you want to delete %s %s?\nThis will also remove their user account and all grades.",
                selected.getFirstName(), selected.getLastName()));

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    studentRepo.delete(selected.getStudentId());
                    loadStudents();
                    showSuccess("✓ Student deleted successfully!");
                } catch (Exception e) {
                    showError("Failed to delete student: " + e.getMessage());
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