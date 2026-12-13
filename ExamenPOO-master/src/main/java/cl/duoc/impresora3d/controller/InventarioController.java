package cl.duoc.impresora3d.controller;

import cl.duoc.impresora3d.App;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

import java.io.IOException;

public class InventarioController {

    @FXML private Button btnVolver;

    @FXML
    private void onVolver() throws IOException {

        App.cambiarVista("/cl/duoc/impresora3d/view/main-view.fxml");

    }


}
