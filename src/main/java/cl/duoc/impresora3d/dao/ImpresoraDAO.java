package cl.duoc.impresora3d.dao;

import cl.duoc.impresora3d.model.Impresora;
import cl.duoc.impresora3d.model.Insumo;

import java.util.List;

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



}
