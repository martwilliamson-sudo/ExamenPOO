package cl.duoc.impresora3d;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Screen;
import javafx.geometry.Rectangle2D;

import java.io.IOException;

public class App extends Application {

    private static Stage escenarioPrincipal;

    public void start(Stage stage) throws IOException {
        escenarioPrincipal = stage;
        cambiarVista("/cl/duoc/impresora3d/view/main-view.fxml");
        stage.setTitle("Impresora3d");
        stage.show();
    }

    public static void cambiarVista(String archivoFXML) throws IOException{
        FXMLLoader loader = new FXMLLoader(App.class.getResource(archivoFXML));
        Rectangle2D pantalla = Screen.getPrimary().getVisualBounds();
        double ancho = Math.min(1360, pantalla.getWidth() - 24);
        double alto = Math.min(800, pantalla.getHeight() - 48);
        Scene scene = new Scene(loader.load(), ancho, alto);
        escenarioPrincipal.setScene(scene);
        escenarioPrincipal.setMinWidth(Math.min(1000, ancho));
        escenarioPrincipal.setMinHeight(Math.min(620, alto));
        escenarioPrincipal.centerOnScreen();
        }

}
