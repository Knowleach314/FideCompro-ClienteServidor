package modelo;

import java.io.Serializable;

public abstract class Producto implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String codigo;
    protected String nombre;
    protected String descripcion;
    protected TipoProducto tipo;
    protected double precio;
    protected int existencia;
    protected int stockMinimo;
    protected boolean activo;

    public Producto() {
        this.activo = true;
    }

    public Producto(String codigo, String nombre, String descripcion, TipoProducto tipo,
                    double precio, int existencia, int stockMinimo, boolean activo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.tipo = tipo;
        this.precio = precio;
        this.existencia = existencia;
        this.stockMinimo = stockMinimo;
        this.activo = activo;
    }

    public abstract double calcularImpuestoUnitario();
    public abstract String getCategoriaFiscal();

    public boolean tieneStockBajo() {
        return existencia <= stockMinimo;
    }

    public void aumentarExistencia(int cantidad) throws FideComproException {
        if (cantidad <= 0) {
            throw new FideComproException("La cantidad de entrada debe ser mayor que cero.");
        }
        this.existencia += cantidad;
    }

    public void disminuirExistencia(int cantidad) throws FideComproException {
        if (cantidad <= 0) {
            throw new FideComproException("La cantidad de salida debe ser mayor que cero.");
        }
        if (cantidad > this.existencia) {
            throw new FideComproException("Existencia insuficiente para " + nombre + ". Disponible: " + existencia);
        }
        this.existencia -= cantidad;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public TipoProducto getTipo() { return tipo; }
    public void setTipo(TipoProducto tipo) { this.tipo = tipo; }
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
    public int getExistencia() { return existencia; }
    public void setExistencia(int existencia) { this.existencia = existencia; }
    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (Disp: " + existencia + ")";
    }
}
