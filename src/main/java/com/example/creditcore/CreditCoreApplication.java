package com.example.creditcore;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;

public class CreditCoreApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        Font.loadFont(getClass().getResourceAsStream("font/JetBrainsMono-Regular.ttf"), 12);
        Font.loadFont(getClass().getResourceAsStream("font/JetBrainsMono-Bold.ttf"), 12);


        FXMLLoader fxmlLoader = new FXMLLoader(CreditCoreApplication.class.getResource("login-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 340, 420);
        stage.setTitle("Кредитная организация");
        stage.setScene(scene);
        stage.show();
    }
}