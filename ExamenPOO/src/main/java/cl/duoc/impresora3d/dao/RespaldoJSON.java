package cl.duoc.impresora3d.dao;

import cl.duoc.impresora3d.conexion.ConexionBD;
import com.google.gson.*;
import java.io.*;
import java.nio.file.Files;
import java.sql.*;
import java.util.*;

public class RespaldoJSON {
    private static final Gson GSON = new GsonBuilder().serializeNulls().setPrettyPrinting().create();
    private static final String[] IMPRESORA = {"id_impresora", "tipo", "nombre", "costo_inicial", "vida_util", "consumo_electrico", "velocidad_maxima", "temperatura_maxima", "camara_cerrada", "longitud_onda", "para_resina_dental"};
    private static final String[] INSUMO = {"id_insumo", "tipo", "nombre", "cantidad", "precio", "rango_bajo_temperatura", "rango_alto_temperatura", "uso_filamento", "longitud_onda", "uso_dental"};
    private static final String[] COTIZACION = {"id_cotizacion", "id_impresora", "id_insumo", "nombre_impresora", "nombre_insumo", "horas_impresion", "cantidad_material", "costo_material", "costo_maquina", "total"};

    private RespaldoJSON() { }

    public static void exportarDatos(File archivo) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConnection()) {
            cn.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            cn.setAutoCommit(false);
            JsonObject respaldo = new JsonObject();
            respaldo.add("impresoras", obtenerTabla(cn, "impresora", IMPRESORA));
            respaldo.add("insumos", obtenerTabla(cn, "insumo", INSUMO));
            respaldo.add("cotizaciones", obtenerTabla(cn, "cotizacion", COTIZACION));
            cn.commit();
            try (Writer writer = Files.newBufferedWriter(archivo.toPath())) {
                GSON.toJson(respaldo, writer);
            }
        } catch (SQLException | IOException | RuntimeException e) {
            throw new PersistenciaException("No fue posible exportar: " + e.getMessage(), e);
        }
    }

    private static JsonArray obtenerTabla(Connection cn, String tabla, String[] columnas) throws SQLException {
        JsonArray registros = new JsonArray();
        String sql = "SELECT " + String.join(", ", columnas) + " FROM " + tabla + " ORDER BY " + columnas[0];
        try (PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                JsonObject registro = new JsonObject();
                for (String columna : columnas) {
                    registro.add(columna, GSON.toJsonTree(rs.getObject(columna)));
                }
                registros.add(registro);
            }
        }
        return registros;
    }

    public static void importarDatos(File archivo) throws PersistenciaException {
        try (Reader reader = Files.newBufferedReader(archivo.toPath())) {
            JsonObject respaldo = JsonParser.parseReader(reader).getAsJsonObject();
            JsonArray impresoras = validarTabla(respaldo, "impresoras", IMPRESORA);
            JsonArray insumos = validarTabla(respaldo, "insumos", INSUMO);
            JsonArray cotizaciones = validarTabla(respaldo, "cotizaciones", COTIZACION);
            try (Connection cn = ConexionBD.getConnection()) {
                cn.setAutoCommit(false);
                try {
                    Map<Integer, Integer> idsImpresoras = insertarTabla(cn, "impresora", IMPRESORA, impresoras);
                    Map<Integer, Integer> idsInsumos = insertarTabla(cn, "insumo", INSUMO, insumos);
                    for (JsonElement elemento : cotizaciones) {
                        JsonObject cotizacion = elemento.getAsJsonObject();
                        // El ID cero identifica una referencia histórica que ya no existe.
                        cotizacion.addProperty("id_impresora", idsImpresoras.getOrDefault(cotizacion.get("id_impresora").getAsInt(), 0));
                        cotizacion.addProperty("id_insumo", idsInsumos.getOrDefault(cotizacion.get("id_insumo").getAsInt(), 0));
                    }
                    insertarTabla(cn, "cotizacion", COTIZACION, cotizaciones);
                    cn.commit();
                } catch (SQLException | RuntimeException e) {
                    cn.rollback();
                    throw e;
                }
            }
        } catch (SQLException | IOException | RuntimeException e) {
            throw new PersistenciaException("No fue posible importar: " + e.getMessage(), e);
        }
    }

    private static JsonArray validarTabla(JsonObject respaldo, String nombre, String[] columnas) {
        JsonArray registros = respaldo.getAsJsonArray(nombre);
        if (registros == null) throw new IllegalArgumentException("Falta la tabla " + nombre);
        Set<Integer> ids = new HashSet<>();
        for (JsonElement elemento : registros) {
            JsonObject registro = elemento.getAsJsonObject();
            for (String columna : columnas) {
                if (!registro.has(columna) || !(registro.get(columna).isJsonNull() || registro.get(columna).isJsonPrimitive()))
                    throw new IllegalArgumentException("Columna inválida: " + nombre + "." + columna);
            }
            int id = registro.get(columnas[0]).getAsBigDecimal().intValueExact();
            if (id <= 0 || !ids.add(id)) throw new IllegalArgumentException("ID inválido o duplicado en " + nombre);
            if (registro.has("tipo")) {
                String tipo = registro.get("tipo").getAsString();
                if (!tipo.equals("Filamento") && !tipo.equals("Resina")) throw new IllegalArgumentException("Tipo inválido: " + tipo);
            }
        }
        return registros;
    }

    private static Map<Integer, Integer> insertarTabla(Connection cn, String tabla, String[] columnas, JsonArray registros) throws SQLException {
        // Se omite la clave primaria para que MySQL genere un nuevo ID.
        String[] campos = Arrays.copyOfRange(columnas, 1, columnas.length);
        String sql = "INSERT INTO " + tabla + " (" + String.join(", ", campos) + ") VALUES (" + String.join(", ", Collections.nCopies(campos.length, "?")) + ")";
        Map<Integer, Integer> ids = new HashMap<>();
        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (JsonElement elemento : registros) {
                JsonObject registro = elemento.getAsJsonObject();
                for (int i = 0; i < campos.length; i++) {
                    JsonElement valor = registro.get(campos[i]);
                    if (valor.isJsonNull()) ps.setNull(i + 1, Types.NULL);
                    else if (valor.getAsJsonPrimitive().isBoolean()) ps.setBoolean(i + 1, valor.getAsBoolean());
                    else if (valor.getAsJsonPrimitive().isNumber()) ps.setBigDecimal(i + 1, valor.getAsBigDecimal());
                    else ps.setString(i + 1, valor.getAsString());
                }
                ps.executeUpdate();
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (!claves.next()) throw new SQLException("No se obtuvo el ID de " + tabla);
                    ids.put(registro.get(columnas[0]).getAsInt(), claves.getInt(1));
                }
            }
        }
        return ids;
    }
}
