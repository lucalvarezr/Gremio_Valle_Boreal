package org.example.GremioValleBoreal.Controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.MenuItem;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    @FXML
    private MenuItem itemAdministrarAventureros;

    @FXML
    private MenuItem itemCerrarSesion;

    @FXML
    public void initialize() {
        itemAdministrarAventureros.setOnAction(event -> abrirAventureros());
        itemCerrarSesion.setOnAction(event -> cerrarSesion());
    }

    private void abrirAventureros() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/gremiovalleboreal/view/aventureros-view.fxml")
            );
            Parent root = loader.load();

            Stage ventana = new Stage();
            ventana.setTitle("Gremio Valle Boreal — Aventureros");
            ventana.setScene(new Scene(root));
            ventana.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void cerrarSesion() {
        Platform.exit();
    }
}