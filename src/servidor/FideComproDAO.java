package servidor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelo.*;

public class FideComproDAO {

    public Usuario autenticarUsuario(String nombreUsuario, String contrasena) throws FideComproException, SQLException {
        String sql = "SELECT id_usuario, nombre_completo, nombre_usuario, contrasena, rol, activo "
                   + "FROM usuarios WHERE nombre_usuario = ? AND contrasena = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            ps.setString(2, contrasena);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new FideComproException("Credenciales inválidas. Verifique sus datos.");
                }
                boolean activo = rs.getBoolean("activo");
                if (!activo) {
                    throw new FideComproException("El usuario se encuentra inactivo. Contacte al administrador.");
                }
                return new Usuario(
                        rs.getInt("id_usuario"),
                        rs.getString("nombre_completo"),
                        rs.getString("nombre_usuario"),
                        "",
                        rs.getString("rol"),
                        true
                );
            }
        }
    }

    public void registrarCliente(Cliente c) throws FideComproException, SQLException {
        if (c.getIdentificacion() == null || c.getIdentificacion().trim().isEmpty()
                || c.getNombre() == null || c.getNombre().trim().isEmpty()) {
            throw new FideComproException("La identificación y el nombre del cliente son obligatorios.");
        }

        String sqlCheck = "SELECT COUNT(*) FROM clientes WHERE identificacion = ?";
        String sqlInsert = "INSERT INTO clientes (identificacion, nombre, telefono, correo, direccion, activo) VALUES (?, ?, ?, ?, ?, TRUE)";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
                psCheck.setString(1, c.getIdentificacion().trim());
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new FideComproException("Ya existe un cliente con la identificación: " + c.getIdentificacion());
                    }
                }
            }

            try (PreparedStatement psIns = conn.prepareStatement(sqlInsert)) {
                psIns.setString(1, c.getIdentificacion().trim());
                psIns.setString(2, c.getNombre().trim());
                psIns.setString(3, c.getTelefono() != null ? c.getTelefono().trim() : "");
                psIns.setString(4, c.getCorreo() != null ? c.getCorreo().trim() : "");
                psIns.setString(5, c.getDireccion() != null ? c.getDireccion().trim() : "");
                psIns.executeUpdate();
            }
        }
    }

    public void actualizarCliente(Cliente c) throws FideComproException, SQLException {
        if (c.getNombre() == null || c.getNombre().trim().isEmpty()) {
            throw new FideComproException("El nombre del cliente no puede estar vacío.");
        }
        String sql = "UPDATE clientes SET nombre = ?, telefono = ?, correo = ?, direccion = ?, activo = ? WHERE identificacion = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNombre().trim());
            ps.setString(2, c.getTelefono().trim());
            ps.setString(3, c.getCorreo().trim());
            ps.setString(4, c.getDireccion().trim());
            ps.setBoolean(5, c.isActivo());
            ps.setString(6, c.getIdentificacion().trim());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new FideComproException("No se encontró el cliente con identificación: " + c.getIdentificacion());
            }
        }
    }

    public void desactivarCliente(String identificacion) throws FideComproException, SQLException {
        String sql = "UPDATE clientes SET activo = FALSE WHERE identificacion = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, identificacion.trim());
            if (ps.executeUpdate() == 0) {
                throw new FideComproException("Cliente no encontrado.");
            }
        }
    }

    public List<Cliente> buscarClientes(String criterio) throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String filtro = "%" + (criterio == null ? "" : criterio.trim()) + "%";
        String sql = "SELECT id_cliente, identificacion, nombre, telefono, correo, direccion, activo "
                   + "FROM clientes WHERE identificacion LIKE ? OR nombre LIKE ? ORDER BY nombre";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Cliente(
                            rs.getInt("id_cliente"),
                            rs.getString("identificacion"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("correo"),
                            rs.getString("direccion"),
                            rs.getBoolean("activo")
                    ));
                }
            }
        }
        return lista;
    }

    public List<TipoProducto> listarTiposProducto() throws SQLException {
        List<TipoProducto> tipos = new ArrayList<>();
        String sql = "SELECT id_tipo, nombre, descripcion FROM tipos_producto ORDER BY nombre";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tipos.add(new TipoProducto(
                        rs.getInt("id_tipo"),
                        rs.getString("nombre"),
                        rs.getString("descripcion")
                ));
            }
        }
        return tipos;
    }

    public void registrarProducto(Producto p) throws FideComproException, SQLException {
        if (p.getCodigo() == null || p.getCodigo().trim().isEmpty()
                || p.getNombre() == null || p.getNombre().trim().isEmpty()) {
            throw new FideComproException("El código y nombre del producto son obligatorios.");
        }
        if (p.getTipo() == null) {
            throw new FideComproException("Debe seleccionar un tipo de producto.");
        }
        if (p.getPrecio() < 0 || p.getExistencia() < 0 || p.getStockMinimo() < 0) {
            throw new FideComproException("El precio, la existencia y el stock mínimo no pueden ser negativos.");
        }

        String sqlCheck = "SELECT COUNT(*) FROM productos WHERE codigo = ?";
        String sqlInsert = "INSERT INTO productos (codigo, nombre, descripcion, id_tipo, categoria_fiscal, precio, existencia, stock_minimo, activo) "
                         + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, TRUE)";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
                psCheck.setString(1, p.getCodigo().trim().toUpperCase());
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new FideComproException("El código de producto ya existe: " + p.getCodigo());
                    }
                }
            }

            try (PreparedStatement psIns = conn.prepareStatement(sqlInsert)) {
                psIns.setString(1, p.getCodigo().trim().toUpperCase());
                psIns.setString(2, p.getNombre().trim());
                psIns.setString(3, p.getDescripcion() != null ? p.getDescripcion().trim() : "");
                psIns.setInt(4, p.getTipo().getIdTipo());
                psIns.setString(5, p.getCategoriaFiscal());
                psIns.setDouble(6, p.getPrecio());
                psIns.setInt(7, p.getExistencia());
                psIns.setInt(8, p.getStockMinimo());
                psIns.executeUpdate();
            }
        }
    }

    public void actualizarProducto(Producto p) throws FideComproException, SQLException {
        if (p.getPrecio() < 0 || p.getStockMinimo() < 0) {
            throw new FideComproException("El precio y el stock mínimo no pueden ser negativos.");
        }
        String sql = "UPDATE productos SET nombre = ?, descripcion = ?, id_tipo = ?, categoria_fiscal = ?, precio = ?, stock_minimo = ? "
                   + "WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre().trim());
            ps.setString(2, p.getDescripcion() != null ? p.getDescripcion().trim() : "");
            ps.setInt(3, p.getTipo().getIdTipo());
            ps.setString(4, p.getCategoriaFiscal());
            ps.setDouble(5, p.getPrecio());
            ps.setInt(6, p.getStockMinimo());
            ps.setString(7, p.getCodigo().trim().toUpperCase());
            if (ps.executeUpdate() == 0) {
                throw new FideComproException("No se encontró el producto con código: " + p.getCodigo());
            }
        }
    }

    public int registrarEntradaInventario(String codigo, int cantidad) throws FideComproException, SQLException {
        if (cantidad <= 0) {
            throw new FideComproException("La cantidad de entrada debe ser mayor que cero.");
        }
        String sqlUpdate = "UPDATE productos SET existencia = existencia + ? WHERE codigo = ?";
        String sqlSelect = "SELECT existencia FROM productos WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion()) {
            try (PreparedStatement psUpd = conn.prepareStatement(sqlUpdate)) {
                psUpd.setInt(1, cantidad);
                psUpd.setString(2, codigo.trim().toUpperCase());
                if (psUpd.executeUpdate() == 0) {
                    throw new FideComproException("Producto no encontrado: " + codigo);
                }
            }
            try (PreparedStatement psSel = conn.prepareStatement(sqlSelect)) {
                psSel.setString(1, codigo.trim().toUpperCase());
                try (ResultSet rs = psSel.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("existencia");
                    }
                }
            }
        }
        return 0;
    }

    public List<Producto> buscarProductos(String criterio) throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String filtro = "%" + (criterio == null ? "" : criterio.trim()) + "%";
        String sql = "SELECT p.codigo, p.nombre, p.descripcion, p.categoria_fiscal, p.precio, p.existencia, p.stock_minimo, p.activo, "
                   + "t.id_tipo, t.nombre AS tipo_nombre, t.descripcion AS tipo_desc "
                   + "FROM productos p INNER JOIN tipos_producto t ON p.id_tipo = t.id_tipo "
                   + "WHERE p.codigo LIKE ? OR p.nombre LIKE ? OR t.nombre LIKE ? ORDER BY p.codigo";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            ps.setString(3, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TipoProducto tipo = new TipoProducto(
                            rs.getInt("id_tipo"),
                            rs.getString("tipo_nombre"),
                            rs.getString("tipo_desc")
                    );
                    String cat = rs.getString("categoria_fiscal");
                    Producto prod;
                    if ("EXENTO".equalsIgnoreCase(cat)) {
                        prod = new ProductoExento(
                                rs.getString("codigo"),
                                rs.getString("nombre"),
                                rs.getString("descripcion"),
                                tipo,
                                rs.getDouble("precio"),
                                rs.getInt("existencia"),
                                rs.getInt("stock_minimo"),
                                rs.getBoolean("activo")
                        );
                    } else {
                        prod = new ProductoGravado(
                                rs.getString("codigo"),
                                rs.getString("nombre"),
                                rs.getString("descripcion"),
                                tipo,
                                rs.getDouble("precio"),
                                rs.getInt("existencia"),
                                rs.getInt("stock_minimo"),
                                rs.getBoolean("activo")
                        );
                    }
                    lista.add(prod);
                }
            }
        }
        return lista;
    }

    public Factura confirmarFactura(Factura factura) throws FideComproException, SQLException {
        if (factura.getCliente() == null) {
            throw new FideComproException("Toda factura debe tener un cliente seleccionado.");
        }
        if (factura.getDetalles() == null || factura.getDetalles().isEmpty()) {
            throw new FideComproException("La factura debe contener al menos un producto.");
        }

        String sqlStock = "SELECT existencia, nombre FROM productos WHERE codigo = ? FOR UPDATE";
        String sqlInsertFact = "INSERT INTO facturas (id_cliente, id_usuario, subtotal, impuesto, total, estado) VALUES (?, ?, ?, ?, ?, 'CONFIRMADA')";
        String sqlInsertDet = "INSERT INTO detalle_factura (numero_factura, codigo_producto, cantidad, precio_unitario, impuesto_linea, subtotal_linea) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlUpdateStock = "UPDATE productos SET existencia = existencia - ? WHERE codigo = ?";
        String sqlFecha = "SELECT DATE_FORMAT(fecha, '%Y-%m-%d %H:%i:%s') AS fecha_fmt FROM facturas WHERE numero_factura = ?";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            for (DetalleFactura d : factura.getDetalles()) {
                try (PreparedStatement psStock = conn.prepareStatement(sqlStock)) {
                    psStock.setString(1, d.getProducto().getCodigo());
                    try (ResultSet rs = psStock.executeQuery()) {
                        if (!rs.next()) {
                            throw new FideComproException("Producto no encontrado: " + d.getProducto().getCodigo());
                        }
                        int stockActual = rs.getInt("existencia");
                        if (d.getCantidad() > stockActual) {
                            throw new FideComproException("Stock insuficiente para '" + rs.getString("nombre")
                                    + "'. Disponible en BD: " + stockActual);
                        }
                    }
                }
            }

            factura.calcularTotales();

            int numeroGenerado;
            try (PreparedStatement psFact = conn.prepareStatement(sqlInsertFact, Statement.RETURN_GENERATED_KEYS)) {
                psFact.setInt(1, factura.getCliente().getIdCliente());
                psFact.setInt(2, factura.getUsuario().getIdUsuario());
                psFact.setDouble(3, factura.getSubtotal());
                psFact.setDouble(4, factura.getImpuesto());
                psFact.setDouble(5, factura.getTotal());
                psFact.executeUpdate();

                try (ResultSet rsKeys = psFact.getGeneratedKeys()) {
                    if (rsKeys.next()) {
                        numeroGenerado = rsKeys.getInt(1);
                    } else {
                        throw new SQLException("No se pudo obtener el número de factura generado.");
                    }
                }
            }

            try (PreparedStatement psDet = conn.prepareStatement(sqlInsertDet);
                 PreparedStatement psUpd = conn.prepareStatement(sqlUpdateStock)) {
                for (DetalleFactura d : factura.getDetalles()) {
                    psDet.setInt(1, numeroGenerado);
                    psDet.setString(2, d.getProducto().getCodigo());
                    psDet.setInt(3, d.getCantidad());
                    psDet.setDouble(4, d.getPrecioUnitario());
                    psDet.setDouble(5, d.getImpuestoLinea());
                    psDet.setDouble(6, d.getSubtotalLinea());
                    psDet.executeUpdate();

                    psUpd.setInt(1, d.getCantidad());
                    psUpd.setString(2, d.getProducto().getCodigo());
                    psUpd.executeUpdate();
                }
            }

            try (PreparedStatement psFecha = conn.prepareStatement(sqlFecha)) {
                psFecha.setInt(1, numeroGenerado);
                try (ResultSet rsF = psFecha.executeQuery()) {
                    if (rsF.next()) {
                        factura.setFecha(rsF.getString("fecha_fmt"));
                    }
                }
            }

            conn.commit();
            factura.setNumeroFactura(numeroGenerado);
            factura.setEstado("CONFIRMADA");
            return factura;

        } catch (Exception ex) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            if (ex instanceof FideComproException) throw (FideComproException) ex;
            if (ex instanceof SQLException) throw (SQLException) ex;
            throw new FideComproException("Error al procesar factura: " + ex.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }

    public List<Factura> buscarFacturas(String criterio) throws SQLException {
        List<Factura> facturas = new ArrayList<>();
        String filtro = "%" + (criterio == null ? "" : criterio.trim()) + "%";
        String sql = "SELECT f.numero_factura, DATE_FORMAT(f.fecha, '%Y-%m-%d %H:%i:%s') AS fecha_fmt, "
                   + "f.subtotal, f.impuesto, f.total, f.estado, "
                   + "c.id_cliente, c.identificacion, c.nombre AS cliente_nombre, c.telefono, c.correo, c.direccion, c.activo AS cliente_activo, "
                   + "u.id_usuario, u.nombre_completo, u.nombre_usuario, u.rol, u.activo AS usuario_activo "
                   + "FROM facturas f "
                   + "INNER JOIN clientes c ON f.id_cliente = c.id_cliente "
                   + "INNER JOIN usuarios u ON f.id_usuario = u.id_usuario "
                   + "WHERE CAST(f.numero_factura AS CHAR) LIKE ? OR c.nombre LIKE ? OR c.identificacion LIKE ? OR DATE_FORMAT(f.fecha, '%Y-%m-%d') LIKE ? "
                   + "ORDER BY f.numero_factura DESC";

        String sqlDetalles = "SELECT d.cantidad, d.precio_unitario, d.impuesto_linea, d.subtotal_linea, "
                           + "p.codigo, p.nombre, p.descripcion, p.categoria_fiscal, p.precio, p.existencia, p.stock_minimo, p.activo, "
                           + "t.id_tipo, t.nombre AS tipo_nombre, t.descripcion AS tipo_desc "
                           + "FROM detalle_factura d "
                           + "INNER JOIN productos p ON d.codigo_producto = p.codigo "
                           + "INNER JOIN tipos_producto t ON p.id_tipo = t.id_tipo "
                           + "WHERE d.numero_factura = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             PreparedStatement psDet = conn.prepareStatement(sqlDetalles)) {

            ps.setString(1, filtro);
            ps.setString(2, filtro);
            ps.setString(3, filtro);
            ps.setString(4, filtro);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Factura f = new Factura();
                    f.setNumeroFactura(rs.getInt("numero_factura"));
                    f.setFecha(rs.getString("fecha_fmt"));
                    f.setSubtotal(rs.getDouble("subtotal"));
                    f.setImpuesto(rs.getDouble("impuesto"));
                    f.setTotal(rs.getDouble("total"));
                    f.setEstado(rs.getString("estado"));

                    Cliente c = new Cliente(
                            rs.getInt("id_cliente"),
                            rs.getString("identificacion"),
                            rs.getString("cliente_nombre"),
                            rs.getString("telefono"),
                            rs.getString("correo"),
                            rs.getString("direccion"),
                            rs.getBoolean("cliente_activo")
                    );
                    Usuario u = new Usuario(
                            rs.getInt("id_usuario"),
                            rs.getString("nombre_completo"),
                            rs.getString("nombre_usuario"),
                            "",
                            rs.getString("rol"),
                            rs.getBoolean("usuario_activo")
                    );
                    f.setCliente(c);
                    f.setUsuario(u);

                    psDet.setInt(1, f.getNumeroFactura());
                    try (ResultSet rsD = psDet.executeQuery()) {
                        List<DetalleFactura> listaDet = new ArrayList<>();
                        while (rsD.next()) {
                            TipoProducto tp = new TipoProducto(
                                    rsD.getInt("id_tipo"),
                                    rsD.getString("tipo_nombre"),
                                    rsD.getString("tipo_desc")
                            );
                            Producto prod = "EXENTO".equalsIgnoreCase(rsD.getString("categoria_fiscal"))
                                    ? new ProductoExento(rsD.getString("codigo"), rsD.getString("nombre"), rsD.getString("descripcion"), tp, rsD.getDouble("precio"), rsD.getInt("existencia"), rsD.getInt("stock_minimo"), rsD.getBoolean("activo"))
                                    : new ProductoGravado(rsD.getString("codigo"), rsD.getString("nombre"), rsD.getString("descripcion"), tp, rsD.getDouble("precio"), rsD.getInt("existencia"), rsD.getInt("stock_minimo"), rsD.getBoolean("activo"));

                            DetalleFactura det = new DetalleFactura();
                            det.setProducto(prod);
                            det.setCantidad(rsD.getInt("cantidad"));
                            det.setPrecioUnitario(rsD.getDouble("precio_unitario"));
                            det.setImpuestoLinea(rsD.getDouble("impuesto_linea"));
                            det.setSubtotalLinea(rsD.getDouble("subtotal_linea"));
                            listaDet.add(det);
                        }
                        f.setDetalles(listaDet);
                    }
                    facturas.add(f);
                }
            }
        }
        return facturas;
    }
}
