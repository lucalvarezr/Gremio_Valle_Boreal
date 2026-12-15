package org.example.GremioValleBoreal;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class GremioApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/GremioValleBoreal/view/main-view.fxml"));

        Scene scene = new Scene(loader.load());
        primaryStage.setTitle("Gremio Valle boreal - Inicio");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

}
