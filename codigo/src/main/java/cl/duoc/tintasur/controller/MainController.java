package cl.duoc.tintasur.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MainController {

    @FXML
    private Label lblMensaje;

    @FXML
    private void initialize() {
        lblMensaje.setText("Aplicación iniciada correctamente.");
    }
}
