package modelo;

public class Cliente extends Persona {
    private static final long serialVersionUID = 1L;

    private int idCliente;
    private String identificacion;
    private String telefono;
    private String correo;
    private String direccion;

    public Cliente() {
        super();
    }

    public Cliente(int idCliente, String identificacion, String nombre, String telefono, String correo, String direccion, boolean activo) {
        super(nombre, activo);
        this.idCliente = idCliente;
        this.identificacion = identificacion;
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
    }

    @Override
    public String obtenerRolDescripcion() {
        return "Cliente Mayorista (" + identificacion + ")";
    }

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }
    public String getIdentificacion() { return identificacion; }
    public void setIdentificacion(String identificacion) { this.identificacion = identificacion; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    @Override
    public String toString() {
        return identificacion + " - " + nombre;
    }
}
