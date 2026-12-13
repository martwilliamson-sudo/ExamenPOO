package cl.duoc.impresora3d.controller;

import cl.duoc.impresora3d.App;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;

import java.io.IOException;
import java.util.Locale;
import java.util.Objects;

public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private Button btnImpresoras;
    @FXML private Button btnCotizacion;
    @FXML private Button btnInventario;


    @FXML
    private void onImpresoras() throws IOException{
        App.cambiarVista("/cl/duoc/impresora3d/view/impresoras-view.fxml");
    }

    @FXML
    private void onCotizacion() throws IOException {
        App.cambiarVista("/cl/duoc/impresora3d/view/cotizacion-view.fxml");
    }

    @FXML
    private void onInventario() throws IOException {
        App.cambiarVista("/cl/duoc/impresora3d/view/inventario-view.fxml");
    }



}