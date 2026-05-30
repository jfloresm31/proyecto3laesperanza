package progra3_jflores.controladores;

import progra3_jflores.conexion.ConexionDB;
import progra3_jflores.modelos.Pedido;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Random;

public class PedidoControlador {

    // Método 1: Crear el pedido y enviar token por internet
    public boolean procesarCheckout(Pedido pedido) {
        ConexionDB baseDatos = new ConexionDB();
        Connection con = baseDatos.conectar();
        
        // Generamos un token digital de 4 dígitos
        Random random = new Random();
        String tokenGenerado = String.format("%04d", random.nextInt(10000));
        pedido.setCodigoDigitalEntrega(tokenGenerado);

        // SQL actualizado con la nueva columna
        String sql = "INSERT INTO pedido (id_cliente, tipo_entrega, metodo_pago, total_pagar, estado_pedido, codigo_digital_entrega) VALUES (?, ?, ?, ?, ?, ?)";
        
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, pedido.getIdCliente());
            ps.setString(2, pedido.getTipoEntrega());
            ps.setString(3, pedido.getMetodoPago());
            ps.setDouble(4, pedido.getTotalPagar());
            ps.setString(5, pedido.getEstadoPedido());
            ps.setString(6, pedido.getCodigoDigitalEntrega());
            
            ps.executeUpdate();
            
            System.out.println("✅ Pedido procesado con éxito en el servidor.");
            System.out.println("🌐 [NOTIFICACIÓN HTTP / WHATSAPP] -> Enviando al smartphone del cliente...");
            System.out.println("💬 '¡Hola! Tu pedido en La Esperanza está confirmado. Tu Token Digital de entrega es: " + tokenGenerado + "'");
            return true;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al procesar el pedido: " + e.getMessage());
            return false;
        } finally {
            baseDatos.desconectar();
        }
    }

    // Método 2: Buscar el pedido por el Token Digital
    public String buscarPedidoPorCodigo(String codigoDigital) {
        ConexionDB baseDatos = new ConexionDB();
        Connection con = baseDatos.conectar();
        String mensajeResultado = "❌ Token digital no encontrado o expirado.";
        
        // SQL actualizado con la nueva columna
        String sql = "SELECT p.id_pedido, p.total_pagar, p.estado_pedido, c.nombre " +
                     "FROM pedido p INNER JOIN cliente c ON p.id_cliente = c.id_cliente " +
                     "WHERE p.codigo_digital_entrega = ?";
        
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, codigoDigital);
            var rs = ps.executeQuery(); 
            
            if (rs.next()) {
                String nombre = rs.getString("nombre");
                double total = rs.getDouble("total_pagar");
                String estado = rs.getString("estado_pedido");
                
                mensajeResultado = "✅ ¡TOKEN VÁLIDO ENCONTRADO!\n" +
                                   "Cliente: " + nombre + "\n" +
                                   "Total a Cobrar: Q." + total + "\n" +
                                   "Estado del Pedido: " + estado;
            }
        } catch (SQLException e) {
            System.err.println("Error en la búsqueda: " + e.getMessage());
        } finally {
            baseDatos.desconectar();
        }
        return mensajeResultado;
    }
}