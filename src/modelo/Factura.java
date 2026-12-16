package modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Factura implements Serializable {
    private static final long serialVersionUID = 1L;

    private int numeroFactura;
    private String fecha;
    private Cliente cliente;
    private Usuario usuario;
    private List<DetalleFactura> detalles;
    private double subtotal;
    private double impuesto;
    private double total;
    private String estado;

    public Factura() {
        this.detalles = new ArrayList<>();
        this.estado = "EN_PROCESO";
    }

    public void agregarDetalle(Producto producto, int cantidad) throws FideComproException {
        if (producto == null) {
            throw new FideComproException("Seleccione un producto.");
        }
        for (DetalleFactura d : detalles) {
            if (d.getProducto().getCodigo().equalsIgnoreCase(producto.getCodigo())) {
                int nuevaCantidad = d.getCantidad() + cantidad;
                if (nuevaCantidad > producto.getExistencia()) {
                    throw new FideComproException("La suma de unidades (" + nuevaCantidad
                            + ") supera la existencia disponible (" + producto.getExistencia() + ").");
                }
                d.setCantidad(nuevaCantidad);
                d.calcularSubtotalLinea();
                calcularTotales();
                return;
            }
        }
        DetalleFactura nuevo = new DetalleFactura(producto, cantidad);
        detalles.add(nuevo);
        calcularTotales();
    }

    public void quitarDetalle(int indice) {
        if (indice >= 0 && indice < detalles.size()) {
            detalles.remove(indice);
            calcularTotales();
        }
    }

    public void calcularTotales() {
        double sub = 0.0;
        double imp = 0.0;
        for (DetalleFactura d : detalles) {
            sub += d.getSubtotalLinea();
            imp += d.getImpuestoLinea();
        }
        this.subtotal = Math.round(sub * 100.0) / 100.0;
        this.impuesto = Math.round(imp * 100.0) / 100.0;
        this.total = Math.round((this.subtotal + this.impuesto) * 100.0) / 100.0;
    }

    public int getNumeroFactura() { return numeroFactura; }
    public void setNumeroFactura(int numeroFactura) { this.numeroFactura = numeroFactura; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public List<DetalleFactura> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleFactura> detalles) { this.detalles = detalles; }
    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    public double getImpuesto() { return impuesto; }
    public void setImpuesto(double impuesto) { this.impuesto = impuesto; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
