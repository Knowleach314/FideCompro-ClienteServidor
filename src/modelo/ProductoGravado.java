package modelo;

public class ProductoGravado extends Producto {
    private static final long serialVersionUID = 1L;
    public static final double TASA_IVA = 0.13;

    public ProductoGravado() {
        super();
    }

    public ProductoGravado(String codigo, String nombre, String descripcion, TipoProducto tipo,
                           double precio, int existencia, int stockMinimo, boolean activo) {
        super(codigo, nombre, descripcion, tipo, precio, existencia, stockMinimo, activo);
    }

    @Override
    public double calcularImpuestoUnitario() {
        return Math.round((precio * TASA_IVA) * 100.0) / 100.0;
    }

    @Override
    public String getCategoriaFiscal() {
        return "GRAVADO";
    }
}
