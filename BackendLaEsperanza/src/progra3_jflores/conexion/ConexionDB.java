package progra3_jflores.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    
    // Credenciales de tu servidor local (Ajusta si tu MySQL tiene contraseña)
    private static final String URL = "jdbc:mysql://localhost:3306/db_la_esperanza";
    private static final String USUARIO = "root";
    private static final String PASSWORD = ""; 
    
    private Connection conexion = null;

    // Método para establecer la conexión
    public Connection conectar() {
        try {
            // Cargar el driver de MySQL (Asegúrate de tener el conector .jar en tus librerías)
            Class.forName("com.mysql.cj.jdbc.Driver");
            conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            System.out.println("¡Conexión exitosa a db_la_esperanza!");
        } catch (ClassNotFoundException e) {
            System.err.println("Error: No se encontró el driver de MySQL.");
        } catch (SQLException e) {
            System.err.println("Error de conexión: " + e.getMessage());
        }
        return conexion;
    }

    // Método para cerrar la conexión y liberar recursos
    public void desconectar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                System.out.println("Conexión cerrada.");
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar conexión: " + e.getMessage());
        }
    }
}