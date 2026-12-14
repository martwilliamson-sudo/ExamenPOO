package cl.duoc.impresora3d.dao;

import cl.duoc.impresora3d.conexion.ConexionBD;
import cl.duoc.impresora3d.model.ImpFilamento;
import cl.duoc.impresora3d.model.ImpResina;
import cl.duoc.impresora3d.model.Impresora;
import cl.duoc.impresora3d.model.Insumo;
import cl.duoc.impresora3d.model.Filamento;
import cl.duoc.impresora3d.model.Resina;

import cl.duoc.impresora3d.model.Cotizacion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ImpresoraDAOMySQL implements ImpresoraDAO {


    @Override
    public List<Impresora> obtenerTodosImpresoras() throws PersistenciaException {
        String sql = "SELECT imp.id_impresora, imp.tipo, imp.nombre, " +
                "imp.costo_inicial, imp.vida_util, imp.consumo_electrico, " +
                "imp.velocidad_maxima, imp.temperatura_maxima, imp.camara_cerrada, " +
                "imp.longitud_onda, imp.para_resina_dental FROM impresora imp ORDER BY imp.id_impresora";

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
        return consultarInsumos(null);
    }

    @Override
    public List<Insumo> obtenerInsumosPorTipo(String tipo) throws PersistenciaException {
        return consultarInsumos(tipo);
    }

    private List<Insumo> consultarInsumos(String filtro) throws PersistenciaException {
        String sql = "SELECT id_insumo, tipo, nombre, cantidad, precio, rango_bajo_temperatura, rango_alto_temperatura, uso_filamento, longitud_onda, uso_dental FROM insumo" + (filtro == null ? "" : " WHERE tipo = ?") + " ORDER BY id_insumo";
        List<Insumo> insumos = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            if (filtro != null) ps.setString(1, filtro);
            try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id_insumo");
                String nombre = rs.getString("nombre");
                int cantidad = rs.getInt("cantidad"), precio = rs.getInt("precio");
                String tipo = rs.getString("tipo");
                if (Filamento.TIPOINSUMO.equals(tipo)) {
                    insumos.add(new Filamento(id, nombre, cantidad, precio, rs.getInt("rango_bajo_temperatura"), rs.getInt("rango_alto_temperatura"), rs.getString("uso_filamento")));
                } else if (Resina.TIPOINSUMO.equals(tipo)) {
                    insumos.add(new Resina(id, nombre, cantidad, precio, rs.getInt("longitud_onda"), rs.getBoolean("uso_dental")));
                } else {
                    throw new PersistenciaException("Tipo de insumo desconocido: " + tipo);
                }
            }
            }
            return insumos;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible consultar los insumos: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertarImpresora(Impresora impresora) throws PersistenciaException {
        String sql = "INSERT INTO impresora " +
                "(tipo, nombre, costo_inicial, vida_util, consumo_electrico, " +
                "velocidad_maxima, temperatura_maxima, camara_cerrada, " +
                "longitud_onda, para_resina_dental) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getConnection();
            PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            cargarParametrosImpresoras(ps, impresora);
            ps.executeUpdate();

            try  (ResultSet claves = ps.getGeneratedKeys()){
                if (claves.next()){
                    impresora.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar impresora: " + e.getMessage());
        }
    }

    @Override
    public void insertarInsumo(Insumo insumo) throws PersistenciaException {
        String sql = "INSERT INTO insumo (tipo, nombre, cantidad, precio, rango_bajo_temperatura, rango_alto_temperatura, uso_filamento, longitud_onda, uso_dental) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getConnection(); PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            cargarParametrosInsumos(ps, insumo);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) insumo.setIdInsumo(claves.getInt(1));
            }
        } catch (SQLException e) { throw new PersistenciaException("Error al insertar insumo: " + e.getMessage(), e); }
    }

    @Override
    public void actualizarImpresora(Impresora impresora) throws PersistenciaException {
        if(impresora.getId() <= 0){
            throw new PersistenciaException("Identificador inválido para actualizar ");
        }

        String sql = "UPDATE impresora SET " +
                "tipo=?, nombre=?, costo_inicial=?, " +
                "vida_util=?, consumo_electrico=?, velocidad_maxima=?, " +
                "temperatura_maxima=?, camara_cerrada=?, longitud_onda=?, para_resina_dental=?" +
                " WHERE id_impresora=?";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)){
            cargarParametrosImpresoras(ps, impresora);
            ps.setInt(11, impresora.getId());
            ps.executeUpdate();
        }catch (SQLException e){
            throw new PersistenciaException("No fue posible actualizar la impresora: "
                    + e.getMessage(), e);
        }
    }

    @Override
    public void actualizarInsumo(Insumo insumo) throws PersistenciaException {
        if (insumo.getIdInsumo() <= 0) throw new PersistenciaException("Identificador inválido para actualizar");
        String sql = "UPDATE insumo SET tipo=?, nombre=?, cantidad=?, precio=?, rango_bajo_temperatura=?, rango_alto_temperatura=?, uso_filamento=?, longitud_onda=?, uso_dental=? WHERE id_insumo=?";
        try (Connection cn = ConexionBD.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            cargarParametrosInsumos(ps, insumo);
            ps.setInt(10, insumo.getIdInsumo());
            ps.executeUpdate();
        } catch (SQLException e) { throw new PersistenciaException("Error al actualizar insumo: " + e.getMessage(), e); }
    }

    @Override
    public void eliminarImpresora(int id) throws PersistenciaException {
        if(id <= 0){
            throw new PersistenciaException("Identificador inválido para eliminar.");
        }
        String sql = "DELETE FROM impresora  WHERE id_impresora=?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)){
            ps.setInt(1, id);
            ps.executeUpdate();
        }catch (SQLException e){
            throw new PersistenciaException("No fue posible eliminar la impresora; "
                    + e.getMessage(), e);
        }
    }

    @Override
    public void eliminarInsumo(int id) throws PersistenciaException {
        if (id <= 0) throw new PersistenciaException("Identificador inválido para eliminar");
        String sql = "DELETE FROM insumo WHERE id_insumo=?";
        try (Connection cn = ConexionBD.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new PersistenciaException("Error al eliminar insumo: " + e.getMessage(), e); }
    }

    private void cargarParametrosImpresoras(PreparedStatement ps, Impresora imp) throws SQLException {
        if(imp instanceof ImpFilamento impFilamento){
            ps.setString(1, imp.getTipo());
            ps.setInt(6, impFilamento.getVelocidadMaxima());
            ps.setInt(7, impFilamento.getTemperaturaMaxima());
            ps.setBoolean(8, impFilamento.isCamaraCerrada());
            ps.setNull(9, Types.INTEGER);
            ps.setNull(10, Types.BOOLEAN);
        }else if (imp instanceof ImpResina impResina){
            ps.setString(1, imp.getTipo());
            ps.setNull(6, Types.INTEGER);
            ps.setNull(7, Types.INTEGER);
            ps.setNull(8, Types.BOOLEAN);
            ps.setInt(9 , impResina.getLongitudOndaImpresora());
            ps.setBoolean(10 , impResina.isParaResinaDental());
        }else{
            throw new SQLException("Tipo de impresora no soportado");
        }
        ps.setString(2, imp.getNombre());
        ps.setInt(3,imp.getCostoInicial());
        ps.setInt(4, imp.getVidaUtil());
        ps.setInt(5, imp.getConsumoElectrico());
    }
    private void cargarParametrosInsumos(PreparedStatement ps, Insumo insumo) throws SQLException {
        ps.setString(1, insumo.getTipo());
        ps.setString(2, insumo.getNombreInsumo());
        ps.setInt(3, insumo.getCantidadInsumo());
        ps.setInt(4, insumo.getPrecioInsumo());
        if (insumo instanceof Filamento f) {
            ps.setInt(5, f.getRangoBajoTemperatura());
            ps.setInt(6, f.getRangoAltoTemperatura());
            ps.setString(7, f.getUsoFilamento());
            ps.setNull(8, Types.INTEGER);
            ps.setNull(9, Types.BOOLEAN);
        } else if (insumo instanceof Resina resina) {
            ps.setNull(5, Types.INTEGER);
            ps.setNull(6, Types.INTEGER);
            ps.setNull(7, Types.VARCHAR);
            ps.setInt(8, resina.getLongitudOndaResina());
            ps.setBoolean(9, resina.isResinaDental());
        } else { throw new SQLException("Tipo de insumo no soportado"); }
    }
    @Override
    public List<Cotizacion> obtenerTodosCotizaciones() throws PersistenciaException {
        String sql = "SELECT id_cotizacion, id_impresora, id_insumo, nombre_impresora, nombre_insumo, horas_impresion, cantidad_material, costo_material, costo_maquina FROM cotizacion ORDER BY id_cotizacion";
        List<Cotizacion> cotizaciones = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cotizaciones.add(new Cotizacion(rs.getInt("id_cotizacion"), rs.getInt("id_impresora"), rs.getInt("id_insumo"),
                        rs.getString("nombre_impresora"), rs.getString("nombre_insumo"), rs.getDouble("horas_impresion"),
                        rs.getDouble("cantidad_material"), rs.getDouble("costo_material"), rs.getDouble("costo_maquina")));
            }
            return cotizaciones;
        } catch (SQLException e) { throw new PersistenciaException("Error al consultar cotizaciones: " + e.getMessage(), e); }
    }
    @Override
    public void insertarCotizacion(Cotizacion c) throws PersistenciaException {
        String sql = "INSERT INTO cotizacion (id_impresora, id_insumo, nombre_impresora, nombre_insumo, horas_impresion, cantidad_material, costo_material, costo_maquina, total) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getConnection(); PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, c.getIdImpresora()); ps.setInt(2, c.getIdInsumo());
            ps.setString(3, c.getNombreImpresora()); ps.setString(4, c.getNombreInsumo());
            ps.setDouble(5, c.getHorasImpresion()); ps.setDouble(6, c.getCantidadMaterial());
            ps.setDouble(7, c.getCostoMaterial()); ps.setDouble(8, c.getCostoMaquina()); ps.setDouble(9, c.getTotal());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) { if (claves.next()) c.setIdCotizacion(claves.getInt(1)); }
        } catch (SQLException e) { throw new PersistenciaException("Error al insertar cotizacion: " + e.getMessage(), e); }
    }

    @Override
    public void actualizarCotizacion(Cotizacion c) throws PersistenciaException {
        if (c.getIdCotizacion() <= 0) throw new PersistenciaException("Identificador inválido para actualizar");
        String sql = "UPDATE cotizacion SET id_impresora=?, id_insumo=?, nombre_impresora=?, nombre_insumo=?, horas_impresion=?, cantidad_material=?, costo_material=?, costo_maquina=?, total=? WHERE id_cotizacion=?";
        try (Connection cn = ConexionBD.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, c.getIdImpresora()); ps.setInt(2, c.getIdInsumo());
            ps.setString(3, c.getNombreImpresora()); ps.setString(4, c.getNombreInsumo());
            ps.setDouble(5, c.getHorasImpresion()); ps.setDouble(6, c.getCantidadMaterial());
            ps.setDouble(7, c.getCostoMaterial()); ps.setDouble(8, c.getCostoMaquina()); ps.setDouble(9, c.getTotal());
            ps.setInt(10, c.getIdCotizacion());
            ps.executeUpdate();
        } catch (SQLException e) { throw new PersistenciaException("Error al actualizar cotizacion: " + e.getMessage(), e); }
    }

    @Override
    public void eliminarCotizacion(int id) throws PersistenciaException {
        if (id <= 0) throw new PersistenciaException("Identificador inválido para eliminar");
        String sql = "DELETE FROM cotizacion WHERE id_cotizacion=?";
        try (Connection cn = ConexionBD.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new PersistenciaException("Error al eliminar cotizacion: " + e.getMessage(), e); }
    }

    @Override
    public void exportarDatos(java.io.File archivo) throws PersistenciaException {
        RespaldoJSON.exportarDatos(archivo);
    }

    @Override
    public void importarDatos(java.io.File archivo) throws PersistenciaException {
        RespaldoJSON.importarDatos(archivo);
    }

}
