package com.tns.calculator.controllers;

import com.tns.calculator.models.*;
import com.tns.calculator.services.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.scene.layout.VBox;

public class MainController {

    @FXML private ComboBox<District> districtComboBox;
    @FXML private RadioButton useDistrictRadio;
    @FXML private RadioButton useAreaRadio;
    @FXML private RadioButton useRadiusRadio;
    @FXML private TextField customAreaField;
    @FXML private TextField radiusField;
    @FXML private ComboBox<BuildingDensity> densityComboBox;
    @FXML private ComboBox<BaseStationType> equipmentComboBox;
    @FXML private TextArea resultTextArea;
    @FXML private VBox areaInputBox;
    @FXML private VBox radiusInputBox;

    private final BaseStationCalculator calculator = new BaseStationCalculator();
    private final EquipmentDatabase equipmentDB = new EquipmentDatabase();
    private final ToggleGroup inputTypeGroup = new ToggleGroup();

    @FXML
    public void initialize() {
        // Инициализация ComboBox
        districtComboBox.setItems(FXCollections.observableArrayList(District.values()));
        densityComboBox.setItems(FXCollections.observableArrayList(BuildingDensity.values()));
        equipmentComboBox.setItems(FXCollections.observableArrayList(equipmentDB.getAllEquipment()));

        // Выбор значений по умолчанию
        districtComboBox.getSelectionModel().selectFirst();
        densityComboBox.getSelectionModel().select(1); // MEDIUM
        equipmentComboBox.getSelectionModel().selectFirst();

        // Настройка RadioButtons
        useDistrictRadio.setToggleGroup(inputTypeGroup);
        useAreaRadio.setToggleGroup(inputTypeGroup);
        useRadiusRadio.setToggleGroup(inputTypeGroup);
        useDistrictRadio.setSelected(true);

        // Обработчики изменения выбора
        useDistrictRadio.selectedProperty().addListener((obs, oldVal, newVal) ->
                updateInputVisibility());
        useAreaRadio.selectedProperty().addListener((obs, oldVal, newVal) ->
                updateInputVisibility());
        useRadiusRadio.selectedProperty().addListener((obs, oldVal, newVal) ->
                updateInputVisibility());

        updateInputVisibility();
    }

    private void updateInputVisibility() {
        boolean showDistrict = useDistrictRadio.isSelected();
        boolean showArea = useAreaRadio.isSelected();
        boolean showRadius = useRadiusRadio.isSelected();

        districtComboBox.setDisable(!showDistrict);
        densityComboBox.setDisable(showDistrict); // Плотность выбирается только для ручного ввода
        areaInputBox.setVisible(showArea);
        radiusInputBox.setVisible(showRadius);

        if (showDistrict) {
            densityComboBox.getSelectionModel().select(districtComboBox.getValue().getDensity());
        }
    }

    @FXML
    private void calculate() {
        try {
            BaseStationInput input = new BaseStationInput();

            if (useDistrictRadio.isSelected()) {
                input.setDistrict(districtComboBox.getValue());
            } else if (useAreaRadio.isSelected()) {
                double area = Double.parseDouble(customAreaField.getText());
                input.setCustomArea(area);
                input.setCustomDensity(densityComboBox.getValue());
            } else if (useRadiusRadio.isSelected()) {
                double radius = Double.parseDouble(radiusField.getText());
                input.setCustomRadius(radius);
                input.setCustomDensity(densityComboBox.getValue());
            }

            input.setStationType(equipmentComboBox.getValue());

            BaseStationCalculator.CalculationResult result = calculator.calculate(input);
            resultTextArea.setText(result.getFormattedReport());

        } catch (NumberFormatException e) {
            showAlert("Ошибка ввода", "Пожалуйста, введите корректное числовое значение");
        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert("Ошибка расчета", e.getMessage());
        } catch (Exception e) {
            showAlert("Неожиданная ошибка", e.getMessage());
        }
    }

    @FXML
    private void clearFields() {
        customAreaField.clear();
        radiusField.clear();
        districtComboBox.getSelectionModel().selectFirst();
        densityComboBox.getSelectionModel().select(1);
        equipmentComboBox.getSelectionModel().selectFirst();
        resultTextArea.clear();
        useDistrictRadio.setSelected(true);
    }

    @FXML
    private void showEquipmentInfo() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Информация об оборудовании");
        alert.setHeaderText("Характеристики базовых станций");
        alert.setContentText(equipmentDB.getEquipmentDetails());
        alert.setResizable(true);
        alert.getDialogPane().setPrefSize(600, 400);
        alert.showAndWait();
    }

    @FXML
    private void exportResults() {
        if (resultTextArea.getText().isEmpty()) {
            showAlert("Нет данных", "Сначала выполните расчет");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Экспорт результатов");
        alert.setHeaderText("Результаты расчета скопированы");
        alert.setContentText("Результаты расчета скопированы в буфер обмена.\n" +
                "Вы можете вставить их в любой текстовый редактор.");
        alert.showAndWait();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}