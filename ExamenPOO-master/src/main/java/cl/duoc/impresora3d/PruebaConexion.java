package cl.duoc.impresora3d;

import cl.duoc.impresora3d.conexion.ConexionBD;
import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] arg){
        try (Connection conexion = ConexionBD.getConnection()){
            System.out.println("Conexión Exitosa a MySQL");
        }catch (SQLException e){
            System.out.printf("Error de Conexión: " + e.getMessage());
        }
    }
}
