package com.tabip.valuationtool;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ValuationApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(ValuationApp.class.getResource("main-view.fxml"));
        Scene scene = new Scene(loader.load(), 820, 900);
        stage.setTitle("Valuation Tool - DCF Calculator");
        stage.setMinWidth(720);
        stage.setMinHeight(750);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
