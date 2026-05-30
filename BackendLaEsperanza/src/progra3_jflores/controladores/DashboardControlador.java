package progra3_jflores.controladores;

import progra3_jflores.conexion.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DashboardControlador {

    // 1. Cuenta cuántos clientes existen en total en XAMPP
    public int getTotalAgricultores() {
        int total = 0;
        ConexionDB baseDatos = new ConexionDB();
        try (Connection con = baseDatos.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) AS total FROM cliente");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                total = rs.getInt("total");
            }
        } catch (Exception e) {
            System.err.println("Error contando clientes: " + e.getMessage());
        }
        return total;
    }

    // 2. Cuenta cuántos pedidos se han hecho en total
    public int getTotalPedidos() {
        int total = 0;
        ConexionDB baseDatos = new ConexionDB();
        try (Connection con = baseDatos.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) AS total FROM pedido");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                total = rs.getInt("total");
            }
        } catch (Exception e) {
            System.err.println("Error contando pedidos: " + e.getMessage());
        }
        return total;
    }

    // 3. Calcula qué porcentaje de los usuarios tienen Smartphone
    public int getPorcentajeInternet() {
        int totalClientes = getTotalAgricultores();
        if (totalClientes == 0) return 0; // Evita error matemático de división por cero

        int conInternet = 0;
        ConexionDB baseDatos = new ConexionDB();
        try (Connection con = baseDatos.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) AS total FROM cliente WHERE nivel_tecnologico = 'Smartphone'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                conInternet = rs.getInt("total");
            }
        } catch (Exception e) {
            System.err.println("Error calculando conectividad: " + e.getMessage());
        }
        
        // Regla de tres simple para sacar el porcentaje
        return (conInternet * 100) / totalClientes;
    }
}