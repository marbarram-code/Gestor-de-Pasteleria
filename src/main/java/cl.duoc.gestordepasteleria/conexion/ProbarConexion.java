package cl.duoc.gestordepasteleria.conexion;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class ProbarConexion {

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("1) Driver MySQL: OK");
        } catch (ClassNotFoundException e) {
            System.out.println("1) Error: falta el driver MySQL en pom.xml.");
            return;
        }

        try (Connection conn = ConexionBD.obtenerConexion();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT 1")) {
            if (rs.next()) {
                System.out.println("2) Conexion y consulta a MySQL: OK");
            }
        } catch (Exception e) {
            System.out.println("2) Error de conexion: " + e.getMessage());
        }
    }
}