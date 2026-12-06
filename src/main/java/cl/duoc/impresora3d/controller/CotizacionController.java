package cl.duoc.impresora3d.controller;

import cl.duoc.impresora3d.App;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

public class CotizacionController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private Button btnVolver;




    @FXML
    private void onVolver() throws IOException {

        App.cambiarVista("/cl/duoc/impresora3d/view/main-view.fxml");

    }





}
