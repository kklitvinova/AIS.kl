package lt.viko.ais.ui.teacher;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import lt.viko.ais.domain.*;
import lt.viko.ais.service.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TeacherView {

    @FXML private Label welcomeLabel;
    @FXML private ComboBox<Subject> subjectCombo;
    @FXML private ComboBox<Student> studentCombo;
    @FXML private TextField gradeField;
    @FXML private TextArea commentField;
    @FXML private Label errorLabel;
    @FXML private TableView<GradeDisplay> gradesTable;
    @FXML private TableColumn<GradeDisplay, String> studentColumn;
    @FXML private TableColumn<GradeDisplay, String> subjectColumn;
    @FXML private TableColumn<GradeDisplay, Integer> gradeColumn;
    @FXML private TableColumn<GradeDisplay, String> dateColumn;
    @FXML private TableColumn<GradeDisplay, String> commentColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<Subject> filterSubject;
    @FXML private Label totalLabel;

    private Teacher teacher;
    private final ISubjectRepository subjectRepo = new SubjectRepository();
    private final IGradeRepository gradeRepo = new GradeRepository();
    private final IStudentRepository studentRepo = new StudentRepository();
    private final IGroupRepository groupRepo = new GroupRepository();
    private final ObservableList<GradeDisplay> allGrades = FXCollections.observableArrayList();
    private FilteredList<GradeDisplay> filteredGrades;

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
        welcomeLabel.setText("Welcome, " + teacher.getFirstName() + " " + teacher.getLastName());
        loadSubjects();
        loadGrades();
        loadFilterSubjects();
    }

    @FXML
    private void initialize() {
        setupTable();
        setupFilters();
    }

    private void setupTable() {
        studentColumn.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        subjectColumn.setCellValueFactory(new PropertyValueFactory<>("subjectName"));
        gradeColumn.setCellValueFactory(new PropertyValueFactory<>("value"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));

        if (commentColumn != null) {
            commentColumn.setCellValueFactory(new PropertyValueFactory<>("comment"));
        }

        gradesTable.setSortPolicy(tv -> {
            tv.getItems().sort(tv.getComparator());
            return true;
        });
    }

    private void setupFilters() {
        filteredGrades = new FilteredList<>(allGrades, p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateFilters();
        });

        filterSubject.setOnAction(e -> updateFilters());

        SortedList<GradeDisplay> sortedData = new SortedList<>(filteredGrades);
        sortedData.comparatorProperty().bind(gradesTable.comparatorProperty());
        gradesTable.setItems(sortedData);
    }

    private void updateFilters() {
        filteredGrades.setPredicate(grade -> {
            String searchText = searchField.getText();
            boolean matchesSearch = true;

            if (searchText != null && !searchText.trim().isEmpty()) {
                String lowerCaseFilter = searchText.toLowerCase();
                matchesSearch = grade.getStudentName().toLowerCase().contains(lowerCaseFilter)
                        || grade.getSubjectName().toLowerCase().contains(lowerCaseFilter)
                        || String.valueOf(grade.getValue()).contains(lowerCaseFilter);
            }

            Subject selectedSubject = filterSubject.getValue();
            boolean matchesSubject = true;

            if (selectedSubject != null) {
                matchesSubject = grade.getSubjectName().equals(selectedSubject.getName());
            }

            return matchesSearch && matchesSubject;
        });

        updateTotalLabel();
    }

    private void updateTotalLabel() {
        int filtered = filteredGrades.size();
        int total = allGrades.size();
        if (filtered == total) {
            totalLabel.setText(String.format("Total: %d grades", total));
        } else {
            totalLabel.setText(String.format("Showing: %d of %d grades", filtered, total));
        }
    }

    private void loadSubjects() {
        List<Subject> subjects = subjectRepo.getByTeacherId(teacher.getTeacherId());
        subjectCombo.setItems(FXCollections.observableArrayList(subjects));
        if (!subjects.isEmpty()) {
            subjectCombo.getSelectionModel().selectFirst();
            onSubjectChanged();
        }
    }

    private void loadFilterSubjects() {
        List<Subject> subjects = subjectRepo.getByTeacherId(teacher.getTeacherId());
        filterSubject.getItems().clear();
        filterSubject.getItems().add(null);
        filterSubject.getItems().addAll(subjects);
        filterSubject.setPromptText("All subjects");

        filterSubject.setButtonCell(new ListCell<Subject>() {
            @Override
            protected void updateItem(Subject item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("All subjects");
                } else {
                    setText(item.getName());
                }
            }
        });
    }

    private void loadGrades() {
        allGrades.clear();
        List<Grade> grades = gradeRepo.getByTeacherId(teacher.getTeacherId());

        for (Grade g : grades) {
            Student s = studentRepo.getById(g.getStudentId());
            Subject sub = subjectRepo.getById(g.getSubjectId());

            if (s != null && sub != null) {
                allGrades.add(new GradeDisplay(
                        g.getId(),
                        s.getFirstName() + " " + s.getLastName(),
                        sub.getName(),
                        g.getValue(),
                        g.getDate(),
                        g.getComment() != null ? g.getComment() : "—"
                ));
            }
        }

        updateTotalLabel();
    }

    @FXML
    private void onSubjectChanged() {
        Subject selected = subjectCombo.getValue();
        if (selected == null) {
            studentCombo.setItems(FXCollections.observableArrayList());
            return;
        }

        System.out.println("=== Loading students for subject: " + selected.getName() + " (ID: " + selected.getId() + ") ===");

        List<Group> groupsWithSubject = groupRepo.getAll().stream()
                .filter(group -> {
                    List<Subject> groupSubjects = subjectRepo.getByGroupId(group.getId());
                    boolean hasSubject = groupSubjects.stream()
                            .anyMatch(s -> s.getId() == selected.getId());

                    if (hasSubject) {
                        System.out.println("Group " + group.getName() + " (ID: " + group.getId() + ") has this subject");
                    }

                    return hasSubject;
                })
                .collect(Collectors.toList());

        System.out.println("Found " + groupsWithSubject.size() + " groups with this subject");

        List<Student> eligibleStudents = new ArrayList<>();

        for (Group group : groupsWithSubject) {
            List<Student> allStudents = studentRepo.getAll();

            for (Student student : allStudents) {
                if (student.getGroup() != null && student.getGroup().getId() == group.getId()) {
                    eligibleStudents.add(student);
                    System.out.println("Added student: " + student.getFirstName() + " " +
                            student.getLastName() + " from group " + group.getName() +
                            " (student_id: " + student.getStudentId() + ")");
                }
            }
        }

        eligibleStudents.sort((s1, s2) -> {
            int lastNameCompare = s1.getLastName().compareTo(s2.getLastName());
            if (lastNameCompare != 0) return lastNameCompare;
            return s1.getFirstName().compareTo(s2.getFirstName());
        });

        studentCombo.setItems(FXCollections.observableArrayList(eligibleStudents));

        if (eligibleStudents.isEmpty()) {
            errorLabel.setText("No students found for this subject. Please assign students to groups first.");
            errorLabel.setStyle("-fx-text-fill: #f59e0b;");
            System.out.println("WARNING: No students found!");
        } else {
            errorLabel.setText(String.format("%d students available for this subject", eligibleStudents.size()));
            errorLabel.setStyle("-fx-text-fill: #10b981;");
        }

        studentCombo.setCellFactory(lv -> new ListCell<Student>() {
            @Override
            protected void updateItem(Student student, boolean empty) {
                super.updateItem(student, empty);
                if (empty || student == null) {
                    setText(null);
                } else {
                    String groupName = student.getGroup() != null ? student.getGroup().getName() : "No group";
                    setText(String.format("%s %s (%s) [ID:%d]",
                            student.getFirstName(),
                            student.getLastName(),
                            groupName,
                            student.getStudentId()));
                }
            }
        });

        studentCombo.setButtonCell(new ListCell<Student>() {
            @Override
            protected void updateItem(Student student, boolean empty) {
                super.updateItem(student, empty);
                if (empty || student == null) {
                    setText("Select student...");
                } else {
                    setText(String.format("%s %s", student.getFirstName(), student.getLastName()));
                }
            }
        });
    }

    @FXML
    private void onAddGrade() {
        Subject selectedSubject = subjectCombo.getValue();
        Student selectedStudent = studentCombo.getValue();
        String gradeText = gradeField.getText().trim();
        String comment = commentField != null ? commentField.getText().trim() : "";

        if (selectedSubject == null || selectedStudent == null || gradeText.isEmpty()) {
            errorLabel.setText("⚠ Please fill all required fields (Subject, Student, Grade)");
            errorLabel.setStyle("-fx-text-fill: #ef4444;");
            return;
        }

        try {
            int gradeValue = Integer.parseInt(gradeText);
            if (gradeValue < 1 || gradeValue > 10) {
                errorLabel.setText("⚠ Grade must be between 1 and 10");
                errorLabel.setStyle("-fx-text-fill: #ef4444;");
                return;
            }

            Grade grade = new Grade();
            grade.setStudentId(selectedStudent.getStudentId());
            grade.setSubjectId(selectedSubject.getId());
            grade.setTeacherId(teacher.getTeacherId());
            grade.setValue(gradeValue);
            grade.setDate(LocalDate.now().toString());
            grade.setComment(comment.isEmpty() ? null : comment);

            System.out.println("=== Attempting to add grade ===");
            System.out.println("Student: " + selectedStudent.getFirstName() + " " + selectedStudent.getLastName());
            System.out.println("Student ID (getStudentId): " + selectedStudent.getStudentId());
            System.out.println("Subject: " + selectedSubject.getName() + " (ID: " + selectedSubject.getId() + ")");
            System.out.println("Teacher ID: " + teacher.getTeacherId());
            System.out.println("Grade value: " + gradeValue);
            System.out.println("Comment: " + comment);

            gradeRepo.add(grade);
            loadGrades();
            gradeField.clear();
            if (commentField != null) commentField.clear();
            studentCombo.getSelectionModel().clearSelection();
            errorLabel.setText("✓ Grade added successfully!");
            errorLabel.setStyle("-fx-text-fill: #10b981;");
        } catch (NumberFormatException e) {
            errorLabel.setText("⚠ Grade must be a number");
            errorLabel.setStyle("-fx-text-fill: #ef4444;");
        } catch (Exception e) {
            errorLabel.setText("⚠ Error: " + e.getMessage());
            errorLabel.setStyle("-fx-text-fill: #ef4444;");
            e.printStackTrace();
        }
    }

    @FXML
    private void onEdit() {
        GradeDisplay selected = gradesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Please select a grade to edit");
            return;
        }

        Dialog<Grade> dialog = new Dialog<>();
        dialog.setTitle("Edit Grade");
        dialog.setHeaderText("Edit grade for " + selected.getStudentName());

        ButtonType saveButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField valueField = new TextField(String.valueOf(selected.getValue()));
        valueField.setPromptText("Grade (1-10)");

        TextArea commentArea = new TextArea(selected.getComment() != null && !selected.getComment().equals("—") ? selected.getComment() : "");
        commentArea.setPromptText("Optional comment...");
        commentArea.setPrefRowCount(3);

        grid.add(new Label("New Grade:"), 0, 0);
        grid.add(valueField, 1, 0);
        grid.add(new Label("Comment:"), 0, 1);
        grid.add(commentArea, 1, 1);

        dialog.getDialogPane().setContent(grid);
        valueField.requestFocus();

        dialog.setResultConverter(button -> {
            if (button == saveButton) {
                try {
                    int newValue = Integer.parseInt(valueField.getText().trim());
                    if (newValue < 1 || newValue > 10) {
                        showError("Grade must be between 1 and 10");
                        return null;
                    }

                    Grade grade = new Grade();
                    grade.setId(selected.getId());
                    grade.setValue(newValue);
                    grade.setDate(LocalDate.now().toString());

                    String comment = commentArea.getText().trim();
                    grade.setComment(comment.isEmpty() ? null : comment);

                    return grade;
                } catch (NumberFormatException e) {
                    showError("Invalid grade value");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(grade -> {
            gradeRepo.update(grade);
            loadGrades();
            showSuccess("Grade updated successfully!");
        });
    }

    @FXML
    private void onDelete() {
        GradeDisplay selected = gradesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Please select a grade to delete");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete grade?");
        confirm.setContentText(String.format("Delete grade %d for %s in %s?",
                selected.getValue(), selected.getStudentName(), selected.getSubjectName()));

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                gradeRepo.delete(selected.getId());
                loadGrades();
                showSuccess("Grade deleted successfully!");
            }
        });
    }

    @FXML
    private void onClearFilters() {
        searchField.clear();
        filterSubject.setValue(null);
    }

    @FXML
    private void onLogout() {
        ((Stage) welcomeLabel.getScene().getWindow()).close();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class GradeDisplay {
        private int id;
        private String studentName;
        private String subjectName;
        private int value;
        private String date;
        private String comment;

        public GradeDisplay(int id, String studentName, String subjectName, int value, String date, String comment) {
            this.id = id;
            this.studentName = studentName;
            this.subjectName = subjectName;
            this.value = value;
            this.date = date;
            this.comment = comment;
        }

        public int getId() { return id; }
        public String getStudentName() { return studentName; }
        public String getSubjectName() { return subjectName; }
        public int getValue() { return value; }
        public String getDate() { return date; }
        public String getComment() { return comment; }
    }
}