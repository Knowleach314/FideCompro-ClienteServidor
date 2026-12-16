package modelo;

import java.io.Serializable;

public abstract class Persona implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String nombre;
    protected boolean activo;

    public Persona() {
        this.activo = true;
    }

    public Persona(String nombre, boolean activo) {
        this.nombre = nombre;
        this.activo = activo;
    }

    public abstract String obtenerRolDescripcion();

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
