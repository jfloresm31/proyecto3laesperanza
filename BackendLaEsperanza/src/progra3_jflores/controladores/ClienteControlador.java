package progra3_jflores.controladores;

import progra3_jflores.conexion.ConexionDB;
import progra3_jflores.modelos.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ClienteControlador {
    
    public boolean registrarCliente(Cliente cliente) {
        ConexionDB baseDatos = new ConexionDB();
        String sql = "INSERT INTO cliente (correo, nombre, direccion, nivel_tecnologico) VALUES (?, ?, ?, ?)";
        
        try (Connection con = baseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, cliente.getCorreo());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getDireccion());
            ps.setString(4, cliente.getNivelTecnologico());
            
            ps.executeUpdate();
            System.out.println("✅ Cliente guardado con correo en la base de datos.");
            return true;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al registrar: " + e.getMessage());
            return false;
        }
    }

    public String[] buscarClientePorCorreo(String correoLogin) {
        String[] datosPersonales = new String[3]; 
        ConexionDB baseDatos = new ConexionDB();
        String sql = "SELECT id_cliente, nombre, direccion FROM cliente WHERE correo = ?";
        
        try (Connection con = baseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
             
            ps.setString(1, correoLogin);
            var rs = ps.executeQuery();
            
            if (rs.next()) {
                datosPersonales[0] = String.valueOf(rs.getInt("id_cliente"));
                datosPersonales[1] = rs.getString("nombre");
                datosPersonales[2] = rs.getString("direccion");
                return datosPersonales;
            }
        } catch (Exception e) {
            System.err.println("Error en Login: " + e.getMessage());
        }
        return null; 
    }
}