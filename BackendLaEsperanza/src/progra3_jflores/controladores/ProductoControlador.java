package progra3_jflores.controladores;

import progra3_jflores.conexion.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProductoControlador {

    // 1. Catálogo para CLIENTES (Solo muestra lo que tiene stock > 0)
    public List<String> obtenerCatalogoDinamico() {
        List<String> lista = new ArrayList<>();
        ConexionDB db = new ConexionDB();
        try (Connection con = db.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM producto WHERE stock_disponible > 0");
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                String item = rs.getInt("id_producto") + " - " + 
                              rs.getString("nombre") + " - Q" + 
                              rs.getDouble("precio_unitario") + " (Stock: " + 
                              rs.getInt("stock_disponible") + ")";
                lista.add(item);
            }
        } catch (Exception e) {
            System.err.println("Error al cargar catálogo de compras: " + e.getMessage());
        }
        return lista;
    }

    // 2. NUEVO: Catálogo para AGRICULTORES (Muestra TODOS los productos para poder reabastecerlos)
    public List<String> obtenerCatalogoParaVender() {
        List<String> lista = new ArrayList<>();
        ConexionDB db = new ConexionDB();
        try (Connection con = db.conectar();
             // Quitamos la condición del stock para que aparezcan siempre
             PreparedStatement ps = con.prepareStatement("SELECT * FROM producto");
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                String item = rs.getInt("id_producto") + " - " + rs.getString("nombre");
                lista.add(item);
            }
        } catch (Exception e) {
            System.err.println("Error al cargar catálogo de ventas: " + e.getMessage());
        }
        return lista;
    }

    // 3. Actualiza el stock sumando o restando
    public boolean actualizarStock(int idProducto, int cantidad, boolean esCompra) {
        ConexionDB db = new ConexionDB();
        String sql = esCompra ? 
            "UPDATE producto SET stock_disponible = stock_disponible - ? WHERE id_producto = ? AND stock_disponible >= ?" :
            "UPDATE producto SET stock_disponible = stock_disponible + ? WHERE id_producto = ?";
            
        try (Connection con = db.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
             
            ps.setInt(1, cantidad);
            ps.setInt(2, idProducto);
            if (esCompra) ps.setInt(3, cantidad); 
            
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
            
        } catch (Exception e) {
            System.err.println("Error actualizando stock: " + e.getMessage());
            return false;
        }
    }
}