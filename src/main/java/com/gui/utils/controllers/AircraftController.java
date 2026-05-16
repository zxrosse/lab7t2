package com.gui.utils.controllers;

import com.common.network.Response;
import com.common.utils.JsonUtil;
import com.google.gson.reflect.TypeToken;
import com.gui.utils.enums.StagePath;
import com.gui.utils.services.AircraftGuiService;
import com.gui.utils.enums.AlertUtil;
import com.gui.utils.enums.Loader;
import com.server.dto.AircraftDTO;
import com.server.dto.AircraftType;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.lang.reflect.Type;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class AircraftController implements Initializable {

    @FXML private TableView<AircraftDTO> aircraftTable;
    @FXML private TableColumn<AircraftDTO, String> modelColumn;
    @FXML private TableColumn<AircraftDTO, AircraftType> typeColumn;
    @FXML private TableColumn<AircraftDTO, Double> rangeColumn;
    @FXML private TableColumn<AircraftDTO, Double> capacityColumn;

    @FXML private TextField modelField;
    @FXML private ComboBox<AircraftType> typeComboBox;
    @FXML private TextField rangeField;
    @FXML private TextField capacityField;
    @FXML private TextField yearField;
    @FXML private TextField priceField;
    @FXML private TextField customerField;

    @FXML private Button backButton;

    private AircraftGuiService service;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        service = new AircraftGuiService();
        typeComboBox.setItems(FXCollections.observableArrayList(AircraftType.values()));

        modelColumn.setCellValueFactory(new PropertyValueFactory<>("model"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        rangeColumn.setCellValueFactory(new PropertyValueFactory<>("range"));
        capacityColumn.setCellValueFactory(new PropertyValueFactory<>("capacity"));

        loadTableData();

        aircraftTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                modelField.setText(newValue.getModel());
                typeComboBox.setValue(newValue.getType());
                rangeField.setText(String.valueOf(newValue.getRange()));
                capacityField.setText(String.valueOf(newValue.getCapacity()));
                yearField.setText(String.valueOf(newValue.getYear()));
                priceField.setText(String.valueOf(newValue.getPrice()));
            }
        });
    }

    private void loadTableData() {
        aircraftTable.getItems().clear();
        Response response = service.getAll();
        if (response.isSuccess() && response.getData() != null) {
            Type listType = new TypeToken<List<AircraftDTO>>() {}.getType();
            List<AircraftDTO> list = JsonUtil.GSON.fromJson(response.getData(), listType);
            aircraftTable.setItems(FXCollections.observableArrayList(list));
        } else {
            AlertUtil.error("Ошибка данных", response.getMessage());
        }
    }

    @FXML
    void onCreateAircraft(ActionEvent event) {
        try {
            AircraftDTO dto = new AircraftDTO(
                    typeComboBox.getValue(),
                    modelField.getText().trim(),
                    Double.parseDouble(rangeField.getText()),
                    Double.parseDouble(capacityField.getText()),
                    Integer.parseInt(yearField.getText()),
                    Double.parseDouble(priceField.getText())
            );
            Response r = service.create(dto);
            if (r.isSuccess()) {
                loadTableData();
                clearFields();
            } else {
                AlertUtil.error("Ошибка добавления", r.getMessage());
            }
        } catch (Exception e) {
            AlertUtil.warning("Ошибка валидации", "Пожалуйста, корректно заполните числовые поля!");
        }
    }

    @FXML
    void onDeleteAircraft(ActionEvent event) {
        AircraftDTO selected = aircraftTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (AlertUtil.confirmation("Удаление", "Удалить аппарат " + selected.getModel() + "?") == ButtonType.OK) {
            Response r = service.delete(selected.getModel());
            if (r.isSuccess()) loadTableData();
        }
    }

    @FXML
    void onRentAircraft(ActionEvent event) {
        AircraftDTO selected = aircraftTable.getSelectionModel().getSelectedItem();
        String customer = customerField.getText().trim();
        if (selected == null || customer.isEmpty()) {
            AlertUtil.warning("Аренда", "Выберите модель в таблице и введите имя клиента!");
            return;
        }
        Response r = service.rent(selected.getModel(), customer);
        AlertUtil.info("Аренда", r.getMessage());
    }

    @FXML
    void onMaintenanceAircraft(ActionEvent event) {
        AircraftDTO selected = aircraftTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        Response r = service.maintenance(selected.getModel());
        AlertUtil.info("Технический осмотр", r.getMessage());
    }

    @FXML
    void onBackButton(ActionEvent event) {
        Loader.loadScene((Stage) backButton.getScene().getWindow(), StagePath.MENU);
    }

    private void clearFields() {
        modelField.clear(); rangeField.clear(); capacityField.clear(); yearField.clear(); priceField.clear(); customerField.clear();
    }
}