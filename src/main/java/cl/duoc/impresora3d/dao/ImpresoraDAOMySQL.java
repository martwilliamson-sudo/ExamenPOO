package cl.duoc.impresora3d.dao;

import cl.duoc.impresora3d.model.Impresora;
import cl.duoc.impresora3d.model.Insumo;

import java.util.List;

public class ImpresoraDAOMySQL implements ImpresoraDAO {


    @Override
    public List<Impresora> obtenerTodosImpresoras() throws PersistenciaException {
        String sql =
    }

    @Override
    public List<Insumo> obtenerTodosInsumos() throws PersistenciaException {
        return List.of();
    }

    @Override
    public void insertarImpresora(Impresora impresora) throws PersistenciaException {

    }

    @Override
    public void inertarInsumo(Insumo insumo) throws PersistenciaException {

    }

    @Override
    public void actualizarImpresora(Impresora impresora) throws PersistenciaException {

    }

    @Override
    public void actualizarInsumo(Insumo insumo) throws PersistenciaException {

    }

    @Override
    public void eliminarImpresora(int id) throws PersistenciaException {

    }

    @Override
    public void eliminarInsumo(int id) throws PersistenciaException {

    }
}
