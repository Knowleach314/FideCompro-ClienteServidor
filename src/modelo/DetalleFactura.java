package modelo;

import java.io.Serializable;

public class DetalleFactura implements Serializable {
    private static final long serialVersionUID = 1L;

    private Producto producto;
    private int cantidad;
    private double precioUnitario;
    private double impuestoLinea;
    private double subtotalLinea;

    public DetalleFactura() {}

    public DetalleFactura(Producto producto, int cantidad) throws FideComproException {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = producto.getPrecio();
        validarCantidad();
        calcularSubtotalLinea();
    }

    public void validarCantidad() throws FideComproException {
        if (producto == null) {
            throw new FideComproException("Debe seleccionar un producto válido.");
        }
        if (cantidad <= 0) {
            throw new FideComproException("La cantidad debe ser mayor que cero.");
        }
        if (cantidad > producto.getExistencia()) {
            throw new FideComproException("Stock insuficiente para '" + producto.getNombre()
                    + "'. Existencia actual: " + producto.getExistencia());
        }
    }

    public void calcularSubtotalLinea() {
        this.subtotalLinea = Math.round((this.precioUnitario * this.cantidad) * 100.0) / 100.0;
        this.impuestoLinea = Math.round((this.producto.calcularImpuestoUnitario() * this.cantidad) * 100.0) / 100.0;
    }

    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }
    public double getImpuestoLinea() { return impuestoLinea; }
    public void setImpuestoLinea(double impuestoLinea) { this.impuestoLinea = impuestoLinea; }
    public double getSubtotalLinea() { return subtotalLinea; }
    public void setSubtotalLinea(double subtotalLinea) { this.subtotalLinea = subtotalLinea; }
}
