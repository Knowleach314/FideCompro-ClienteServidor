package modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Inventario implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Producto> productos;

    public Inventario() {
        this.productos = new ArrayList<>();
    }

    public void agregarProducto(Producto p) throws FideComproException {
        for (Producto existente : productos) {
            if (existente.getCodigo().equalsIgnoreCase(p.getCodigo())) {
                throw new FideComproException("El código de producto ya existe: " + p.getCodigo());
            }
        }
        productos.add(p);
    }

    public Producto buscarPorCodigo(String codigo) {
        for (Producto p : productos) {
            if (p.getCodigo().equalsIgnoreCase(codigo)) {
                return p;
            }
        }
        return null;
    }

    public void registrarEntrada(String codigo, int cantidad) throws FideComproException {
        Producto p = buscarPorCodigo(codigo);
        if (p == null) {
            throw new FideComproException("Producto no encontrado: " + codigo);
        }
        p.aumentarExistencia(cantidad);
    }

    public void registrarSalida(String codigo, int cantidad) throws FideComproException {
        Producto p = buscarPorCodigo(codigo);
        if (p == null) {
            throw new FideComproException("Producto no encontrado: " + codigo);
        }
        p.disminuirExistencia(cantidad);
    }

    public boolean verificarStock(String codigo, int cantidadSolicitada) {
        Producto p = buscarPorCodigo(codigo);
        return p != null && cantidadSolicitada > 0 && p.getExistencia() >= cantidadSolicitada;
    }

    public List<Producto> listarBajoMinimo() {
        List<Producto> bajos = new ArrayList<>();
        for (Producto p : productos) {
            if (p.tieneStockBajo()) {
                bajos.add(p);
            }
        }
        return bajos;
    }

    public List<Producto> getProductos() { return productos; }
    public void setProductos(List<Producto> productos) { this.productos = productos; }
}
