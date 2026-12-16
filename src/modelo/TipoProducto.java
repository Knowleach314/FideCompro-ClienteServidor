package modelo;

import java.io.Serializable;

public class TipoProducto implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idTipo;
    private String nombre;
    private String descripcion;

    public TipoProducto() {}

    public TipoProducto(int idTipo, String nombre, String descripcion) {
        this.idTipo = idTipo;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public int getIdTipo() { return idTipo; }
    public void setIdTipo(int idTipo) { this.idTipo = idTipo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    @Override
    public String toString() {
        return nombre;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof TipoProducto)) return false;
        TipoProducto other = (TipoProducto) obj;
        return this.idTipo == other.idTipo;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idTipo);
    }
}
