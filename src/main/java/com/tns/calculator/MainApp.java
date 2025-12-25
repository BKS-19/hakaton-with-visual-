package com.tns.calculator;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        try {
            // Загружаем FXML файл
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tns/calculator/views/main-view.fxml"));
            Parent root = loader.load();

            // Настраиваем сцену
            Scene scene = new Scene(root, 900, 700);

            // Настраиваем окно
            primaryStage.setTitle("ТНС - Расчет базовых станций (JDK 21)");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);
            primaryStage.show();

        } catch (Exception e) {
            System.err.println("Ошибка при запуске приложения:");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}