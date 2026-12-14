package cl.duoc.impresora3d.dao;

import cl.duoc.impresora3d.model.Impresora;
import cl.duoc.impresora3d.model.Insumo;

import java.util.List;
import cl.duoc.impresora3d.model.Cotizacion;

public interface ImpresoraDAO {
    // OBTENER
    List<Impresora> obtenerTodosImpresoras() throws PersistenciaException;

    List<Insumo> obtenerTodosInsumos() throws PersistenciaException;
    //INSERTAR
    void insertarImpresora(Impresora impresora) throws PersistenciaException;

    void insertarInsumo(Insumo insumo) throws PersistenciaException;
    //ACTUALIZAR
    void actualizarImpresora(Impresora impresora) throws PersistenciaException;

    void actualizarInsumo(Insumo insumo) throws PersistenciaException;
    //ELIMINAR

    void eliminarImpresora(int id) throws PersistenciaException;

    void eliminarInsumo(int id) throws PersistenciaException;



    List<Insumo> obtenerInsumosPorTipo(String tipo) throws PersistenciaException;
    List<Cotizacion> obtenerTodosCotizaciones() throws PersistenciaException;
    void insertarCotizacion(Cotizacion cotizacion) throws PersistenciaException;
    void actualizarCotizacion(Cotizacion cotizacion) throws PersistenciaException;
    void eliminarCotizacion(int id) throws PersistenciaException;

    void exportarDatos(java.io.File archivo) throws PersistenciaException;
    void importarDatos(java.io.File archivo) throws PersistenciaException;

}
