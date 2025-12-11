package lt.viko.ais.ui.admin;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import lt.viko.ais.domain.Group;
import lt.viko.ais.service.GroupRepository;
import lt.viko.ais.service.IGroupRepository;

import java.util.List;

public class GroupPanel {

    @FXML private TableView<Group> table;
    @FXML private TableColumn<Group, Integer> idColumn;
    @FXML private TableColumn<Group, String> nameColumn;

    private final IGroupRepository groupRepo = new GroupRepository();
    private final ObservableList<Group> data = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        table.setItems(data);
        loadGroups();
    }

    private void loadGroups() {
        data.clear();
        List<Group> all = groupRepo.getAll();
        data.addAll(all);
    }

    @FXML
    private void onRefresh() {
        loadGroups();
    }

    @FXML
    private void onAdd() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add Group");
        dialog.setHeaderText("Enter group name");
        dialog.setContentText("Name:");

        dialog.showAndWait().ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                Group group = new Group(0, name.trim());
                groupRepo.add(group);
                loadGroups();
                showInfo("Group added successfully!");
            }
        });
    }

    @FXML
    private void onEdit() {
        Group selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Please select a group to edit.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selected.getName());
        dialog.setTitle("Edit Group");
        dialog.setHeaderText("Edit group name");
        dialog.setContentText("Name:");

        dialog.showAndWait().ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                selected.setName(name.trim());
                groupRepo.update(selected);
                loadGroups();
                showInfo("Group updated successfully!");
            }
        });
    }

    @FXML
    private void onDelete() {
        Group selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Please select a group to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete group " + selected.getName() + "?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                groupRepo.delete(selected.getId());
                loadGroups();
            }
        });
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}