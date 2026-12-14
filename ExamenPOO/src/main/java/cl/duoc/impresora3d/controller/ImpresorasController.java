package cl.duoc.impresora3d.controller;

import cl.duoc.impresora3d.App;
import cl.duoc.impresora3d.dao.ImpresoraDAO;
import cl.duoc.impresora3d.dao.ImpresoraDAOMySQL;
import cl.duoc.impresora3d.dao.PersistenciaException;
import cl.duoc.impresora3d.model.ImpFilamento;
import cl.duoc.impresora3d.model.ImpResina;
import cl.duoc.impresora3d.model.Impresora;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;

public class ImpresorasController {

    private final ImpresoraDAO dao = new ImpresoraDAOMySQL();

    @FXML private Button btnVolver;
    @FXML private Button btnRegistrar;
    @FXML private Button btnEliminar;
    @FXML private Button btnCancelar;
    @FXML private Button btnEditar;
    @FXML private ComboBox<String> cbTipoImpresora;
    @FXML private TextField txtNombreImpresora;
    @FXML private TextField txtCostoInicial;
    @FXML private TextField txtVidaUtil;
    @FXML private TextField txtConsumoElectrico;
    @FXML private TextField txtVelocidadImpresora;
    @FXML private TextField txtTemperaturaImpresora;
    @FXML private CheckBox chkCamaraCerrada;
    @FXML private TextField txtLongOndaImpresora;
    @FXML private CheckBox chkUsoDental;

    @FXML private Label lblMensajeImpresoras;

    @FXML TableView<Impresora> tblImpresoras;
    @FXML TableColumn<Impresora, Integer> colIdImpresoras;
    @FXML TableColumn<Impresora, String> colTipoImpresoras;
    @FXML TableColumn<Impresora, String> colNombreImpresoras;
    @FXML TableColumn<Impresora, Integer> colCostoImpresoras;
    @FXML TableColumn<Impresora, Integer> colVidaUtilImpresoras;
    @FXML TableColumn<Impresora, Integer> colConsumoImpresoras;

    private Impresora enEdicion;

    @FXML
    private void initialize() {
        cbTipoImpresora.setItems(FXCollections.observableArrayList(ImpResina.TIPO, ImpFilamento.TIPO));
        cbTipoImpresora.valueProperty().addListener(( obs, anterior, actual ) -> actualizarCamposPorTipo());

        colIdImpresoras.setCellValueFactory(c ->
                new SimpleObjectProperty<>(c.getValue().getId()));
        colTipoImpresoras.setCellValueFactory(c ->
                new SimpleObjectProperty<>(c.getValue().getTipo()));
        colNombreImpresoras.setCellValueFactory(c ->
                new SimpleObjectProperty<>(c.getValue().getNombre()));
        colCostoImpresoras.setCellValueFactory(c ->
                new SimpleObjectProperty<>(c.getValue().getCostoInicial()));
        colVidaUtilImpresoras.setCellValueFactory(c ->
                new SimpleObjectProperty<>(c.getValue().getVidaUtil()));
        colConsumoImpresoras.setCellValueFactory(c ->
                new SimpleObjectProperty<>(c.getValue().getConsumoElectrico()));
        tblImpresoras.setPlaceholder(new Label("No hay impresoras para mostrar"));

        limpiarFormularioImpresoras();
        cargarTabla();
    }



    @FXML
    private void onVolver() throws IOException {
        App.cambiarVista("/cl/duoc/impresora3d/view/main-view.fxml");
    }

    @FXML
    private void onRegistrar() throws IOException {
        if (!hayDao()){
            return;
        }
        Impresora impresora;
        try {
            impresora = crearDesdeFomrulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertarImpresora(impresora);
                cargarTabla();
                limpiarFormularioImpresoras();
                mostrarExito(describir(impresora) + "registrado correctamente");
            } else {
                impresora.setId(enEdicion.getId());
                dao.actualizarImpresora(impresora);
                cargarTabla();
                limpiarFormularioImpresoras();
                mostrarExito(describir(impresora) + "actualizado correctamente");
            }
        } catch (PersistenciaException e){
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() throws IOException {
        if (!hayDao()){
            return;
        }
        Impresora seleccionada = tblImpresoras.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una impresora para eliminar");
            return;
        }
        try {
            dao.eliminarImpresora(seleccionada.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionada.getId()) {
                limpiarFormularioImpresoras();

            }
            cargarTabla();
            mostrarExito(describir(seleccionada) + "eliminado correctamente");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() throws IOException {
        limpiarFormularioImpresoras();
        mostrarInfo("Edicion cancelada");
    }

    @FXML
    private void onEditar() throws IOException {
        Impresora seleccionada = tblImpresoras.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una impresora para editar");
            return;
        }
        enEdicion = seleccionada;
        cbTipoImpresora.setValue(seleccionada.getTipo());
        cbTipoImpresora.setDisable(true);
        txtNombreImpresora.setText(seleccionada.getNombre());
        txtCostoInicial.setText(String.valueOf(seleccionada.getCostoInicial()));
        txtVidaUtil.setText(String.valueOf(seleccionada.getVidaUtil()));
        txtConsumoElectrico.setText(String.valueOf(seleccionada.getConsumoElectrico()));
        if (seleccionada instanceof ImpFilamento impFilamento) {
            txtVelocidadImpresora.setText(String.valueOf(impFilamento.getVelocidadMaxima()));
            txtTemperaturaImpresora.setText(String.valueOf(impFilamento.getTemperaturaMaxima()));
            chkCamaraCerrada.setSelected(impFilamento.isCamaraCerrada());
        } else if (seleccionada instanceof ImpResina impResina) {
            txtLongOndaImpresora.setText(String.valueOf(impResina.getLongitudOndaImpresora()));
            chkUsoDental.setSelected(impResina.isParaResinaDental());
        }
        btnRegistrar.setText("Guardar Cambios");
        btnCancelar.setDisable(false);
        txtNombreImpresora.requestFocus();
        mostrarInfo("Editando " + describir(seleccionada) +
                " Modifica los datos y presiona Guardar Cambios");
    }

    private void actualizarCamposPorTipo() {
        boolean esTipo1 = ImpFilamento.TIPO.equals(cbTipoImpresora.getValue());
        boolean esTipo2 = ImpResina.TIPO.equals(cbTipoImpresora.getValue());
        txtVelocidadImpresora.setDisable(!esTipo1);
        txtTemperaturaImpresora.setDisable(!esTipo1);
        chkCamaraCerrada.setDisable(!esTipo1);
        txtLongOndaImpresora.setDisable(!esTipo2);
        chkUsoDental.setDisable(!esTipo2);
    }

    private void limpiarFormularioImpresoras() {
        enEdicion = null;
        cbTipoImpresora.setDisable(false);
        cbTipoImpresora.setValue(null);
        txtNombreImpresora.clear();
        txtCostoInicial.clear();
        txtVidaUtil.clear();
        txtConsumoElectrico.clear();
        txtVelocidadImpresora.clear();
        txtTemperaturaImpresora.clear();
        chkCamaraCerrada.setSelected(false);
        txtLongOndaImpresora.clear();
        chkUsoDental.setSelected(false);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tblImpresoras.getSelectionModel().clearSelection();
    }

    private void cargarTabla() {
        if (!hayDao()) {
            tblImpresoras.getItems().clear();
            return;
        }
        try {
            tblImpresoras.setItems(FXCollections.observableArrayList(dao.obtenerTodosImpresoras()));
        } catch (PersistenciaException e) {
            tblImpresoras.getItems().clear();
            mostrarError("Error al leer la informacion: " + e.getMessage());
        }
    }

    private boolean hayDao(){
        if (dao == null) {
            mostrarError("Aun no hay una implementacion DAO asignada");
            return false;
        }
        return true;
    }

    private Impresora crearDesdeFomrulario(){
        String tipo = cbTipoImpresora.getValue();
        if (tipo == null){
            throw new IllegalArgumentException("Seleccione el tipo de impresora");
        }
        String nombre = txtNombreImpresora.getText();
        int costoInicial = leerEntero(txtCostoInicial.getText(), "El costo inicial debe ser un numero entero");
        int vidaUtil = leerEntero(txtVidaUtil.getText(), "La vida util debe ser un numero entero");
        int consumoElectrico = leerEntero(txtConsumoElectrico.getText(), "El consumo electrico debe ser un numero entero");

        if (ImpFilamento.TIPO.equals(tipo)){
            int velocidadImpresora = leerEntero(txtVelocidadImpresora.getText(), "La velocidad debe ser un numero entero");
            int temperaturaImpresora = leerEntero(txtTemperaturaImpresora.getText(), "La temperatura debe ser un numero entero");
            return new ImpFilamento(nombre, costoInicial, vidaUtil, consumoElectrico, velocidadImpresora, temperaturaImpresora, chkCamaraCerrada.isSelected() );
        }
        int longOndaImp = leerEntero(txtLongOndaImpresora.getText(), "La longitud de onda debe ser un numero entero");
        return new ImpResina(nombre, costoInicial, vidaUtil, consumoElectrico, longOndaImp, chkUsoDental.isSelected() );
    }

    private String describir(Impresora registro) {
        return registro.getNombre() + " (" + registro.getTipo() + ")";
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensajeImpresoras.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensajeImpresoras.setText(mensaje);
    }


}
