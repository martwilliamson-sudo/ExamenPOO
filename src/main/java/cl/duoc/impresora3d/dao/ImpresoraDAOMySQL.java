package cl.duoc.impresora3d.dao;

import cl.duoc.impresora3d.conexion.ConexionBD;
import cl.duoc.impresora3d.model.ImpFilamento;
import cl.duoc.impresora3d.model.ImpResina;
import cl.duoc.impresora3d.model.Impresora;
import cl.duoc.impresora3d.model.Insumo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ImpresoraDAOMySQL implements ImpresoraDAO {


    @Override
    public List<Impresora> obtenerTodosImpresoras() throws PersistenciaException {
        String sql = "SELECT imp.id_impresora, imp.tipo, imp.nombre, " +
                "imp.costo_inicial, imp.vida_util, imp.consumo_electrico, " +
                "imp.velocidad_maxima, imp.temperatura_maxima, imp.camara_cerrada, " +
                "imp.longitud_onda, imp.para_resina_dental, ORDER BY imp.id_impresora";

        List<Impresora> impresoras = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()){
            while (rs.next()){
                String tipo = rs.getString("tipo");
                Impresora impresora;
                if(tipo.equals("Filamento")){
                    impresora = new ImpFilamento(
                            rs.getString("nombre"),
                            rs.getInt("costo_inicial"),
                            rs.getInt("vida_util"),
                            rs.getInt("consumo_electrico"),
                            rs.getInt("velocidad_maxima"),
                            rs.getInt("temperatura_maxima"),
                            rs.getBoolean("camara_cerrada")
                    );
                }else if (tipo.equals("Resina")){
                    impresora = new ImpResina(
                            rs.getString("nombre"),
                            rs.getInt("costo_inicial"),
                            rs.getInt("vida_util"),
                            rs.getInt("consumo_electrico"),
                            rs.getInt("longitud_onda"),
                            rs.getBoolean("para_resina_dental")
                    );
                }else{
                    throw new PersistenciaException("Tipo de Impresora desconocido: " + tipo);
                }
                impresora.setId(rs.getInt("id_impresora"));
                impresoras.add(impresora);
            }
            return impresoras;
        }catch (SQLException | IllegalArgumentException e){
            throw new PersistenciaException("No fue posible consultar las impresoras: "
                    + e.getMessage());
        }
    }


    @Override
    public List<Insumo> obtenerTodosInsumos() throws PersistenciaException {
        return List.of();
    }

    @Override
    public void insertarImpresora(Impresora impresora) throws PersistenciaException {

    }

    @Override
    public void insertarInsumo(Insumo insumo) throws PersistenciaException {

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
