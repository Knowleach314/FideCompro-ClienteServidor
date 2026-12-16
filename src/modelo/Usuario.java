package modelo;

public class Usuario extends Persona {
    private static final long serialVersionUID = 1L;

    private int idUsuario;
    private String nombreUsuario;
    private String contrasena;
    private String rol;

    public Usuario() {
        super();
    }

    public Usuario(int idUsuario, String nombreCompleto, String nombreUsuario, String contrasena, String rol, boolean activo) {
        super(nombreCompleto, activo);
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
        this.rol = rol;
    }

    @Override
    public String obtenerRolDescripcion() {
        return "Usuario del sistema - Rol: " + rol;
    }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public String getNombreCompleto() { return nombre; }
    public void setNombreCompleto(String nombreCompleto) { this.nombre = nombreCompleto; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
