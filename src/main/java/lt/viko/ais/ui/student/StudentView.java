package lt.viko.ais.ui.student;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import lt.viko.ais.domain.*;
import lt.viko.ais.service.*;

import java.util.*;
import java.util.stream.Collectors;

public class StudentView {

    @FXML private Label welcomeLabel;
    @FXML private Label groupLabel;
    @FXML private TableView<GradeDisplay> gradesTable;
    @FXML private TableColumn<GradeDisplay, String> subjectColumn;
    @FXML private TableColumn<GradeDisplay, Integer> gradeColumn;
    @FXML private TableColumn<GradeDisplay, String> dateColumn;
    @FXML private TableColumn<GradeDisplay, String> teacherColumn;
    @FXML private TableColumn<GradeDisplay, String> commentColumn;

    @FXML private VBox statisticsBox;
    @FXML private Label gpaLabel;
    @FXML private Label totalGradesLabel;
    @FXML private Label bestGradeLabel;
    @FXML private Label worstGradeLabel;
    @FXML private ComboBox<String> subjectFilter;

    private User user;
    private Student student;
    private final IStudentRepository studentRepo = new StudentRepository();
    private final IGradeRepository gradeRepo = new GradeRepository();
    private final ISubjectRepository subjectRepo = new SubjectRepository();
    private final ITeacherRepository teacherRepo = new TeacherRepository();
    private final ObservableList<GradeDisplay> allGrades = FXCollections.observableArrayList();
    private final ObservableList<GradeDisplay> filteredGrades = FXCollections.observableArrayList();

    public void setStudent(Student student) {
        this.student = student;

        System.out.println("=== StudentView.setStudent ===");
        System.out.println("Student ID: " + student.getStudentId());
        System.out.println("Name: " + student.getFirstName() + " " + student.getLastName());

        welcomeLabel.setText("Welcome, " + student.getFirstName() + " " + student.getLastName());

        if (student.getGroup() != null) {
            groupLabel.setText("Group: " + student.getGroup().getName());
        } else {
            groupLabel.setText("No group assigned");
        }

        loadGrades();
        updateStatistics();
        loadSubjectFilter();
    }

    public void setUser(User user) {
        this.user = user;

        System.out.println("=== StudentView.setUser ===");
        System.out.println("User ID: " + user.getId());
        System.out.println("Username: " + user.getUsername());

        this.student = studentRepo.getByUserId(user.getId());

        if (student != null) {
            System.out.println("✓ Student found:");
            System.out.println("  Student ID: " + student.getStudentId());
            System.out.println("  Name: " + student.getFirstName() + " " + student.getLastName());

            welcomeLabel.setText("Welcome, " + student.getFirstName() + " " + student.getLastName());
            if (student.getGroup() != null) {
                groupLabel.setText("Group: " + student.getGroup().getName());
            } else {
                groupLabel.setText("No group assigned");
            }
            loadGrades();
            updateStatistics();
            loadSubjectFilter();
        } else {
            System.out.println("❌ Student NOT found for user_id: " + user.getId());
            welcomeLabel.setText("Welcome, " + user.getFirstName());
            groupLabel.setText("No student profile found");
        }
    }

    @FXML
    private void initialize() {
        setupTable();
        setupFilters();
    }

    private void setupTable() {
        subjectColumn.setCellValueFactory(new PropertyValueFactory<>("subjectName"));
        gradeColumn.setCellValueFactory(new PropertyValueFactory<>("value"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        teacherColumn.setCellValueFactory(new PropertyValueFactory<>("teacherName"));

        if (commentColumn != null) {
            commentColumn.setCellValueFactory(new PropertyValueFactory<>("comment"));
        }

        gradeColumn.setCellFactory(column -> new TableCell<GradeDisplay, Integer>() {
            @Override
            protected void updateItem(Integer value, boolean empty) {
                super.updateItem(value, empty);

                if (empty || value == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(value.toString());

                    if (value >= 8) {
                        setStyle("-fx-background-color: #d1fae5; -fx-text-fill: #065f46; -fx-font-weight: bold;");
                    } else if (value >= 6) {
                        setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #92400e;");
                    } else if (value >= 4) {
                        setStyle("-fx-background-color: #fed7aa; -fx-text-fill: #7c2d12;");
                    } else {
                        setStyle("-fx-background-color: #fecaca; -fx-text-fill: #7f1d1d; -fx-font-weight: bold;");
                    }
                }
            }
        });

        gradesTable.setItems(filteredGrades);
    }

    private void setupFilters() {
        if (subjectFilter != null) {
            subjectFilter.setOnAction(e -> filterGrades());
        }
    }

    private void loadSubjectFilter() {
        if (subjectFilter == null) return;

        Set<String> subjects = allGrades.stream()
                .map(GradeDisplay::getSubjectName)
                .collect(Collectors.toSet());

        subjectFilter.getItems().clear();
        subjectFilter.getItems().add("All Subjects");
        subjectFilter.getItems().addAll(subjects.stream().sorted().collect(Collectors.toList()));
        subjectFilter.setValue("All Subjects");
    }

    private void filterGrades() {
        String selected = subjectFilter.getValue();

        filteredGrades.clear();
        if (selected == null || selected.equals("All Subjects")) {
            filteredGrades.addAll(allGrades);
        } else {
            filteredGrades.addAll(
                    allGrades.stream()
                            .filter(g -> g.getSubjectName().equals(selected))
                            .collect(Collectors.toList())
            );
        }

        updateStatistics();
    }

    private void loadGrades() {
        if (student == null) {
            System.out.println("Cannot load grades: student is null");
            return;
        }

        System.out.println("=== Loading grades for student_id: " + student.getStudentId() + " ===");

        allGrades.clear();
        List<Grade> grades = gradeRepo.getByStudentId(student.getStudentId());

        System.out.println("Found " + grades.size() + " grades");

        for (Grade g : grades) {
            Subject sub = subjectRepo.getById(g.getSubjectId());
            Teacher teacher = teacherRepo.getById(g.getTeacherId());

            if (sub != null) {
                String teacherName = teacher != null
                        ? teacher.getFirstName() + " " + teacher.getLastName()
                        : "Unknown";

                String comment = g.getComment() != null && !g.getComment().isEmpty()
                        ? g.getComment()
                        : "—";

                System.out.println("  Grade: " + g.getValue() + " in " + sub.getName() + " by " + teacherName);

                allGrades.add(new GradeDisplay(
                        sub.getName(),
                        g.getValue(),
                        g.getDate(),
                        teacherName,
                        comment
                ));
            }
        }

        filteredGrades.clear();
        filteredGrades.addAll(allGrades);

        System.out.println("Loaded " + allGrades.size() + " grade displays");
    }

    private void updateStatistics() {
        if (filteredGrades.isEmpty()) {
            if (gpaLabel != null) gpaLabel.setText("GPA: —");
            if (totalGradesLabel != null) totalGradesLabel.setText("Total Grades: 0");
            if (bestGradeLabel != null) bestGradeLabel.setText("Best: —");
            if (worstGradeLabel != null) worstGradeLabel.setText("Worst: —");
            return;
        }

        List<Integer> values = filteredGrades.stream()
                .map(GradeDisplay::getValue)
                .collect(Collectors.toList());

        double gpa = values.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);

        int best = Collections.max(values);
        int worst = Collections.min(values);
        int total = values.size();

        Map<String, List<Integer>> gradesBySubject = filteredGrades.stream()
                .collect(Collectors.groupingBy(
                        GradeDisplay::getSubjectName,
                        Collectors.mapping(GradeDisplay::getValue, Collectors.toList())
                ));


        if (gpaLabel != null) {
            gpaLabel.setText(String.format("GPA: %.2f", gpa));


            if (gpa >= 8.0) {
                gpaLabel.setStyle("-fx-text-fill: #065f46; -fx-font-weight: bold;");
            } else if (gpa >= 6.0) {
                gpaLabel.setStyle("-fx-text-fill: #92400e; -fx-font-weight: bold;");
            } else {
                gpaLabel.setStyle("-fx-text-fill: #7f1d1d; -fx-font-weight: bold;");
            }
        }

        if (totalGradesLabel != null) {
            totalGradesLabel.setText("Total Grades: " + total);
        }

        if (bestGradeLabel != null) {
            bestGradeLabel.setText("Best: " + best);
            bestGradeLabel.setStyle("-fx-text-fill: #065f46;");
        }

        if (worstGradeLabel != null) {
            worstGradeLabel.setText("Worst: " + worst);
            worstGradeLabel.setStyle("-fx-text-fill: #7f1d1d;");
        }


        if (statisticsBox != null && subjectFilter != null && subjectFilter.getValue() != null
                && subjectFilter.getValue().equals("All Subjects")) {
            showSubjectStatistics(gradesBySubject);
        }
    }

    private void showSubjectStatistics(Map<String, List<Integer>> gradesBySubject) {
        if (statisticsBox == null) return;


        while (statisticsBox.getChildren().size() > 4) {
            statisticsBox.getChildren().remove(4);
        }

        if (gradesBySubject.isEmpty()) return;

        Label header = new Label("📊 Statistics by Subject:");
        header.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 0 5 0;");
        statisticsBox.getChildren().add(header);

        gradesBySubject.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    String subject = entry.getKey();
                    List<Integer> grades = entry.getValue();

                    double avg = grades.stream()
                            .mapToInt(Integer::intValue)
                            .average()
                            .orElse(0.0);

                    int count = grades.size();

                    HBox row = new HBox(10);
                    row.setAlignment(Pos.CENTER_LEFT);
                    row.setPadding(new Insets(3, 0, 3, 10));

                    Label subjectLabel = new Label(subject + ":");
                    subjectLabel.setStyle("-fx-min-width: 150px;");

                    Label avgLabel = new Label(String.format("Avg: %.2f", avg));
                    avgLabel.setStyle("-fx-font-weight: bold; -fx-min-width: 80px;");

                    if (avg >= 8.0) {
                        avgLabel.setStyle(avgLabel.getStyle() + "-fx-text-fill: #065f46;");
                    } else if (avg >= 6.0) {
                        avgLabel.setStyle(avgLabel.getStyle() + "-fx-text-fill: #92400e;");
                    } else {
                        avgLabel.setStyle(avgLabel.getStyle() + "-fx-text-fill: #7f1d1d;");
                    }

                    Label countLabel = new Label("(" + count + " grade" + (count > 1 ? "s" : "") + ")");
                    countLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 11px;");

                    row.getChildren().addAll(subjectLabel, avgLabel, countLabel);
                    statisticsBox.getChildren().add(row);
                });
    }

    @FXML
    private void onRefresh() {
        loadGrades();
        updateStatistics();
        loadSubjectFilter();
    }

    @FXML
    private void onViewDetails() {
        GradeDisplay selected = gradesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("No Selection");
            alert.setHeaderText(null);
            alert.setContentText("Please select a grade to view details.");
            alert.showAndWait();
            return;
        }

        Alert details = new Alert(Alert.AlertType.INFORMATION);
        details.setTitle("Grade Details");
        details.setHeaderText(selected.getSubjectName() + " - Grade: " + selected.getValue());

        String content = String.format(
                "Subject: %s\n" +
                        "Grade: %d / 10\n" +
                        "Date: %s\n" +
                        "Teacher: %s\n" +
                        "Comment: %s",
                selected.getSubjectName(),
                selected.getValue(),
                selected.getDate(),
                selected.getTeacherName(),
                selected.getComment()
        );

        details.setContentText(content);
        details.showAndWait();
    }

    @FXML
    private void onLogout() {
        ((Stage) welcomeLabel.getScene().getWindow()).close();
    }

    public static class GradeDisplay {
        private String subjectName;
        private int value;
        private String date;
        private String teacherName;
        private String comment;

        public GradeDisplay(String subjectName, int value, String date, String teacherName, String comment) {
            this.subjectName = subjectName;
            this.value = value;
            this.date = date;
            this.teacherName = teacherName;
            this.comment = comment;
        }

        public String getSubjectName() { return subjectName; }
        public int getValue() { return value; }
        public String getDate() { return date; }
        public String getTeacherName() { return teacherName; }
        public String getComment() { return comment; }
    }
}