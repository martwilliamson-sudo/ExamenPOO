package cl.duoc.impresora3d;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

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
        Scene scene = new Scene(loader.load(), 650  ,450);
        escenarioPrincipal.setScene(scene);
        }

}
