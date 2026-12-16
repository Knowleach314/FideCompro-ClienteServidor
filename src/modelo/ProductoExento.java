package modelo;

public class ProductoExento extends Producto {
    private static final long serialVersionUID = 1L;

    public ProductoExento() {
        super();
    }

    public ProductoExento(String codigo, String nombre, String descripcion, TipoProducto tipo,
                          double precio, int existencia, int stockMinimo, boolean activo) {
        super(codigo, nombre, descripcion, tipo, precio, existencia, stockMinimo, activo);
    }

    @Override
    public double calcularImpuestoUnitario() {
        return 0.0;
    }

    @Override
    public String getCategoriaFiscal() {
        return "EXENTO";
    }
}
