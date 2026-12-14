package cl.duoc.impresora3d.controller;

import cl.duoc.impresora3d.App;
import cl.duoc.impresora3d.dao.*;
import cl.duoc.impresora3d.model.*;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.io.IOException;

public class InventarioController {
    private final ImpresoraDAO dao = new ImpresoraDAOMySQL();
    @FXML private Button btnVolver, btnRegistrar, btnEditar, btnEliminar, btnCancelar;
    @FXML private ComboBox<String> cbTipoMaterial;
    @FXML private TextField txtNombreMaterial, txtCantidadMaterial, txtPrecioMaterial, txtRangoBajo, txtRangoAlto, txtUsoFilamento, txtLongOnda;
    @FXML private CheckBox chkUsoDental;
    @FXML private Label lblMensajeInventario;
    @FXML private TableView<Insumo> tblInventario;
    @FXML private TableColumn<Insumo, Integer> colIdInventario, colCantidadInventario, colPrecioInventario;
    @FXML private TableColumn<Insumo, String> colTipoInventario, colNombreInventario;
    private Insumo enEdicion;

    @FXML private void initialize() {
        cbTipoMaterial.setItems(FXCollections.observableArrayList(Filamento.TIPOINSUMO, Resina.TIPOINSUMO));
        cbTipoMaterial.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        colIdInventario.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getIdInsumo()));
        colTipoInventario.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getTipo()));
        colNombreInventario.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getNombreInsumo()));
        colCantidadInventario.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidadInsumo()));
        colPrecioInventario.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPrecioInsumo()));
        tblInventario.setPlaceholder(new Label("No hay insumos para mostrar"));
        limpiarFormularioInventario();
        try { cargarTabla(); } catch (PersistenciaException e) { mostrarError(e.getMessage()); }
    }
    @FXML private void onVolver() throws IOException { App.cambiarVista("/cl/duoc/impresora3d/view/main-view.fxml"); }
    @FXML private void onRegistrar() {
        try {
            Insumo insumo = crearDesdeFormulario();
            boolean editando = enEdicion != null;
            if (editando) dao.actualizarInsumo(insumo); else dao.insertarInsumo(insumo);
            limpiarFormularioInventario();
            cargarTabla();
            mostrarExito(insumo.getNombreInsumo() + (editando ? " actualizado correctamente" : " registrado correctamente"));
        } catch (IllegalArgumentException | PersistenciaException e) { mostrarError(e.getMessage()); }
    }
    @FXML private void onEliminar() {
        Insumo seleccionado = tblInventario.getSelectionModel().getSelectedItem();
        if (seleccionado == null) { mostrarError("Seleccione un insumo para eliminar"); return; }
        try {
            dao.eliminarInsumo(seleccionado.getIdInsumo());
            if (enEdicion != null && enEdicion.getIdInsumo() == seleccionado.getIdInsumo()) limpiarFormularioInventario();
            cargarTabla();
            mostrarExito(seleccionado.getNombreInsumo() + " eliminado correctamente");
        } catch (PersistenciaException e) { mostrarError(e.getMessage()); }
    }
    @FXML private void onEditar() {
        Insumo seleccionado = tblInventario.getSelectionModel().getSelectedItem();
        if (seleccionado == null) { mostrarError("Seleccione un insumo para editar"); return; }
        limpiarFormularioInventario();
        enEdicion = seleccionado;
        cbTipoMaterial.setValue(seleccionado.getTipo());
        cbTipoMaterial.setDisable(true);
        txtNombreMaterial.setText(seleccionado.getNombreInsumo());
        txtCantidadMaterial.setText(String.valueOf(seleccionado.getCantidadInsumo()));
        txtPrecioMaterial.setText(String.valueOf(seleccionado.getPrecioInsumo()));
        if (seleccionado instanceof Filamento f) {
            txtRangoBajo.setText(String.valueOf(f.getRangoBajoTemperatura()));
            txtRangoAlto.setText(String.valueOf(f.getRangoAltoTemperatura()));
            txtUsoFilamento.setText(f.getUsoFilamento());
        } else if (seleccionado instanceof Resina resina) {
            txtLongOnda.setText(String.valueOf(resina.getLongitudOndaResina()));
            chkUsoDental.setSelected(resina.isResinaDental());
        }
        tblInventario.getSelectionModel().select(seleccionado);
        btnRegistrar.setText("Guardar Cambios");
        btnCancelar.setDisable(false);
        txtNombreMaterial.requestFocus();
        mostrarInfo("Editando " + seleccionado.getNombreInsumo());
    }
    @FXML private void onCancelar() { limpiarFormularioInventario(); mostrarInfo("Edicion cancelada"); }
    private void actualizarCamposPorTipo() {
        boolean filamento = Filamento.TIPOINSUMO.equals(cbTipoMaterial.getValue());
        boolean resina = Resina.TIPOINSUMO.equals(cbTipoMaterial.getValue());
        txtRangoBajo.setDisable(!filamento); txtRangoAlto.setDisable(!filamento); txtUsoFilamento.setDisable(!filamento);
        txtLongOnda.setDisable(!resina); chkUsoDental.setDisable(!resina);
    }
    private void limpiarFormularioInventario() {
        enEdicion = null; cbTipoMaterial.setDisable(false); cbTipoMaterial.setValue(null);
        txtNombreMaterial.clear(); txtCantidadMaterial.clear(); txtPrecioMaterial.clear();
        txtRangoBajo.clear(); txtRangoAlto.clear(); txtUsoFilamento.clear(); txtLongOnda.clear(); chkUsoDental.setSelected(false);
        btnRegistrar.setText("Registrar"); btnCancelar.setDisable(true);
        actualizarCamposPorTipo(); tblInventario.getSelectionModel().clearSelection();
    }
    private void cargarTabla() throws PersistenciaException { tblInventario.setItems(FXCollections.observableArrayList(dao.obtenerTodosInsumos())); }
    private Insumo crearDesdeFormulario() {
        String tipo = cbTipoMaterial.getValue();
        if (tipo == null) throw new IllegalArgumentException("Seleccione el tipo de insumo");
        int id = enEdicion == null ? 0 : enEdicion.getIdInsumo();
        String nombre = txtNombreMaterial.getText();
        int cantidad = leerEntero(txtCantidadMaterial.getText(), "La cantidad debe ser un numero entero");
        int precio = leerEntero(txtPrecioMaterial.getText(), "El precio debe ser un numero entero");
        if (Filamento.TIPOINSUMO.equals(tipo)) return new Filamento(id, nombre, cantidad, precio, leerEntero(txtRangoBajo.getText(), "La temperatura minima debe ser un numero entero"), leerEntero(txtRangoAlto.getText(), "La temperatura maxima debe ser un numero entero"), txtUsoFilamento.getText());
        return new Resina(id, nombre, cantidad, precio, leerEntero(txtLongOnda.getText(), "La longitud de onda debe ser un numero entero"), chkUsoDental.isSelected());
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
        lblMensajeInventario.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensajeInventario.setText(mensaje);
    }


}
