package progra3_jflores.modelos;

public class Cliente {
    private int idCliente;
    private String correo;
    private String nombre;
    private String direccion;
    private String nivelTecnologico;

    public Cliente() {
    }

    public Cliente(String correo, String nombre, String direccion, String nivelTecnologico) {
        this.correo = correo;
        this.nombre = nombre;
        this.direccion = direccion;
        this.nivelTecnologico = nivelTecnologico;
    }

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getNivelTecnologico() { return nivelTecnologico; }
    public void setNivelTecnologico(String nivelTecnologico) { this.nivelTecnologico = nivelTecnologico; }
}