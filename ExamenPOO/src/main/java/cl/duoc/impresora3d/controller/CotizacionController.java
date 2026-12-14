package cl.duoc.impresora3d.controller;

import cl.duoc.impresora3d.App;
import cl.duoc.impresora3d.dao.*;
import cl.duoc.impresora3d.model.*;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import java.io.IOException;
import java.util.Locale;
import java.text.NumberFormat;

public class CotizacionController {
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private Cotizacion enEdicion;
    private final ImpresoraDAO dao = new ImpresoraDAOMySQL();
    @FXML private ComboBox<Impresora> cbxImpresora;
    @FXML private ComboBox<Insumo> cbxMaterial;
    @FXML private TextField txtHorasImpresion, txtCantidadMaterial;
    @FXML private TableView<Cotizacion> tblCotizaciones;
    @FXML private TableColumn<Cotizacion, String> colImpresora, colMaterial, colCostoMaterial, colCostoMaquina, colTotal;
    @FXML private TableColumn<Cotizacion, Double> colHorasImpresion, colCantidadMaterial;
    @FXML private Button btnVolver, btnCalcular, btnCancelar;
    @FXML private Label lblMensaje, lblCostoMaterial, lblCostoMaquina, lblTotal;

    @FXML private void initialize(){
        cbxImpresora.setConverter(new StringConverter<Impresora>() {
            public String toString(Impresora i){ return i == null ? "" : i.getNombre() + " - " + i.getTipo(); }
            public Impresora fromString(String texto){ return null; }
        });
        cbxMaterial.setConverter(new StringConverter<Insumo>() {
            public String toString(Insumo i){ return i == null ? "" : i.getNombreInsumo(); }
            public Insumo fromString(String texto){ return null; }
        });
        cbxImpresora.valueProperty().addListener((obs, anterior, actual) -> cargarMateriales(actual));
        cbxMaterial.valueProperty().addListener((obs, anterior, actual) -> btnCalcular.setDisable(actual == null));
        colImpresora.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getNombreImpresora()));
        colMaterial.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getNombreInsumo()));
        colHorasImpresion.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getHorasImpresion()));
        colCantidadMaterial.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidadMaterial()));
        colCostoMaterial.setCellValueFactory(c -> new SimpleObjectProperty<>(formatear(c.getValue().getCostoMaterial())));
        colCostoMaquina.setCellValueFactory(c -> new SimpleObjectProperty<>(formatear(c.getValue().getCostoMaquina())));
        colTotal.setCellValueFactory(c -> new SimpleObjectProperty<>(formatear(c.getValue().getTotal())));
        tblCotizaciones.setPlaceholder(new Label("No hay cotizaciones para mostrar"));
        limpiarFormulario();
        try { cbxImpresora.setItems(FXCollections.observableArrayList(dao.obtenerTodosImpresoras())); }
        catch (PersistenciaException e){ mostrarError(e.getMessage()); }
        try { cargarTabla(); } catch (PersistenciaException e){ mostrarError(e.getMessage()); }
    }
    private void cargarMateriales(Impresora impresora){
        cbxMaterial.setValue(null);
        cbxMaterial.getItems().clear();
        cbxMaterial.setDisable(true);
        btnCalcular.setDisable(true);
        limpiarCostos();
        if (impresora == null) return;
        try {
            String tipo = impresora instanceof ImpFilamento ? Filamento.TIPOINSUMO : Resina.TIPOINSUMO;
            cbxMaterial.setItems(FXCollections.observableArrayList(dao.obtenerInsumosPorTipo(tipo)));
            cbxMaterial.setDisable(false);
            lblMensaje.setText(cbxMaterial.getItems().isEmpty() ? "No hay materiales compatibles" : "Seleccione un material");
        } catch (PersistenciaException e){ mostrarError(e.getMessage()); }
    }
    @FXML private void onCalcular(){
        try {
            Impresora impresora = cbxImpresora.getValue();
            Insumo insumo = cbxMaterial.getValue();
            if (impresora == null || insumo == null) throw new IllegalArgumentException("Seleccione impresora y material");
            double horas = leerNumero(txtHorasImpresion, "horas de impresion");
            double gramos = leerNumero(txtCantidadMaterial, "cantidad de material");
            Cotizacion cotizacion = new Cotizacion(impresora, insumo, horas, gramos);
            boolean editando = enEdicion != null;
            if (editando) {
                cotizacion.setIdCotizacion(enEdicion.getIdCotizacion());
                dao.actualizarCotizacion(cotizacion);
            } else {
                dao.insertarCotizacion(cotizacion);
            }
            limpiarFormulario();
            cargarTabla();
            lblCostoMaterial.setText(formatear(cotizacion.getCostoMaterial()));
            lblCostoMaquina.setText(formatear(cotizacion.getCostoMaquina()));
            lblTotal.setText(formatear(cotizacion.getTotal()));
            lblMensaje.setText(editando ? "Cotizacion actualizada correctamente" : "Cotizacion guardada correctamente");
        } catch (IllegalArgumentException | PersistenciaException e){ mostrarError(e.getMessage()); }
    }
    @FXML private void onEditar(){
        Cotizacion seleccionada = tblCotizaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una cotizacion para editar");
            return;
        }
        limpiarFormulario();
        enEdicion = seleccionada;
        btnCalcular.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtHorasImpresion.setText(String.valueOf(seleccionada.getHorasImpresion()));
        txtCantidadMaterial.setText(String.valueOf(seleccionada.getCantidadMaterial()));
        for (Impresora impresora : cbxImpresora.getItems()) {
            if (impresora.getId() == seleccionada.getIdImpresora()) {
                cbxImpresora.setValue(impresora);
                break;
            }
        }
        for (Insumo insumo : cbxMaterial.getItems()) {
            if (insumo.getIdInsumo() == seleccionada.getIdInsumo()) {
                cbxMaterial.setValue(insumo);
                break;
            }
        }
        lblMensaje.setText(cbxImpresora.getValue() == null || cbxMaterial.getValue() == null
                ? "Seleccione una impresora y un material disponibles antes de guardar"
                : "Editando cotizacion. Modifique los datos y presione Guardar cambios");
    }
    @FXML private void onEliminar(){
        Cotizacion seleccionada = tblCotizaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una cotizacion para eliminar");
            return;
        }
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea eliminar la cotizacion seleccionada?", ButtonType.OK, ButtonType.CANCEL);
        alerta.setHeaderText("Eliminar cotizacion");
        if (alerta.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        try {
            dao.eliminarCotizacion(seleccionada.getIdCotizacion());
            if (enEdicion != null && enEdicion.getIdCotizacion() == seleccionada.getIdCotizacion()) {
                limpiarFormulario();
            }
            cargarTabla();
            lblMensaje.setText("Cotizacion eliminada correctamente");
        } catch (PersistenciaException e){ mostrarError(e.getMessage()); }
    }
    @FXML private void onCancelar(){
        limpiarFormulario();
        lblMensaje.setText("Edicion cancelada");
    }
    private double leerNumero(TextField campo, String nombre){
        try {
            double valor = Double.parseDouble(campo.getText().trim().replace(',', '.'));
            if (!Double.isFinite(valor) || valor <= 0) throw new NumberFormatException();
            return valor;
        } catch (NumberFormatException e){ throw new IllegalArgumentException("Ingrese un valor positivo para " + nombre); }
    }
    private void cargarTabla() throws PersistenciaException {
        tblCotizaciones.setItems(FXCollections.observableArrayList(dao.obtenerTodosCotizaciones()));
    }
    private String formatear(double valor){
        NumberFormat formato = NumberFormat.getCurrencyInstance(LOCALE_CL);
        formato.setMinimumFractionDigits(2); formato.setMaximumFractionDigits(2);
        return formato.format(valor);
    }
    private void limpiarCostos(){ lblCostoMaterial.setText("—"); lblCostoMaquina.setText("—"); lblTotal.setText("—"); }
    private void limpiarFormulario(){
        enEdicion = null;
        btnCalcular.setText("Calcular y guardar");
        btnCancelar.setDisable(true);
        cbxImpresora.setValue(null); cbxMaterial.setValue(null); cbxMaterial.getItems().clear();
        cbxMaterial.setDisable(true); btnCalcular.setDisable(true);
        txtHorasImpresion.clear(); txtCantidadMaterial.clear(); limpiarCostos(); lblMensaje.setText("");
    }
    @FXML private void onLimpiar(){ limpiarFormulario(); }
    @FXML private void onVolver() throws IOException { App.cambiarVista("/cl/duoc/impresora3d/view/main-view.fxml"); }
    private void mostrarError(String mensaje){ lblMensaje.setText(mensaje); }
}
