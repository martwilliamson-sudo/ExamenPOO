package cl.duoc.impresora3d.controller;

import cl.duoc.impresora3d.App;
import javafx.fxml.FXML;
import javafx.stage.FileChooser;
import javafx.scene.control.Alert;
import java.io.File;
import cl.duoc.impresora3d.dao.*;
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



    private final ImpresoraDAO dao = new ImpresoraDAOMySQL();

    @FXML
    private void onExportar() {
        FileChooser selector = crearSelector("Exportar respaldo");
        selector.setInitialFileName("respaldo.json");
        File archivo = selector.showSaveDialog(btnImpresoras.getScene().getWindow());
        if (archivo == null) return;
        try {
            dao.exportarDatos(archivo);
            mostrarMensaje(Alert.AlertType.INFORMATION, "Datos exportados correctamente.");
        } catch (PersistenciaException e) {
            mostrarMensaje(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    @FXML
    private void onImportar() {
        FileChooser selector = crearSelector("Importar respaldo");
        File archivo = selector.showOpenDialog(btnImpresoras.getScene().getWindow());
        if (archivo == null) return;
        try {
            dao.importarDatos(archivo);
            mostrarMensaje(Alert.AlertType.INFORMATION, "Datos agregados correctamente.");
        } catch (PersistenciaException e) {
            mostrarMensaje(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    private FileChooser crearSelector(String titulo) {
        FileChooser selector = new FileChooser();
        selector.setTitle(titulo);
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos JSON", "*.json"));
        return selector;
    }

    private void mostrarMensaje(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

}