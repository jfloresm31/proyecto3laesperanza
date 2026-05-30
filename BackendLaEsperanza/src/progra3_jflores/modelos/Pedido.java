package progra3_jflores.modelos;

public class Pedido {
    private int idPedido;
    private int idCliente;
    private String tipoEntrega;
    private String metodoPago;
    private double totalPagar;
    private String estadoPedido;
    private String codigoDigitalEntrega; // ✨ Modificado: Ahora es un código digital por internet

    public Pedido(int idCliente, String tipoEntrega, String metodoPago, double totalPagar) {
        this.idCliente = idCliente;
        this.tipoEntrega = tipoEntrega;
        this.metodoPago = metodoPago;
        this.totalPagar = totalPagar;
        this.estadoPedido = "Confirmado"; 
    }

    // Getters
    public int getIdCliente() { return idCliente; }
    public String getTipoEntrega() { return tipoEntrega; }
    public String getMetodoPago() { return metodoPago; }
    public double getTotalPagar() { return totalPagar; }
    public String getEstadoPedido() { return estadoPedido; }
    public String getCodigoDigitalEntrega() { return codigoDigitalEntrega; }

    // Setter
    public void setCodigoDigitalEntrega(String codigoDigitalEntrega) { 
        this.codigoDigitalEntrega = codigoDigitalEntrega; 
    }
}