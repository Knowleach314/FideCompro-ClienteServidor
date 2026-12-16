package servidor;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;
import modelo.*;
import red.Respuesta;
import red.Solicitud;

public class ManejadorCliente implements Runnable {
    private final Socket socket;
    private final FideComproDAO dao;

    public ManejadorCliente(Socket socket) {
        this.socket = socket;
        this.dao = new FideComproDAO();
    }

    @Override
    public void run() {
        String clienteIp = socket.getInetAddress().getHostAddress();
        try (ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream())) {

            Solicitud solicitud = (Solicitud) entrada.readObject();
            System.out.println("[Servidor] Petición '" + solicitud.getAccion() + "' desde " + clienteIp
                    + " en hilo " + Thread.currentThread().getName());

            Respuesta respuesta = procesarSolicitud(solicitud);
            salida.writeObject(respuesta);
            salida.flush();

        } catch (Exception e) {
            System.err.println("[Servidor] Error atendiendo cliente (" + clienteIp + "): " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (Exception ignored) {}
        }
    }

    private Respuesta procesarSolicitud(Solicitud sol) {
        try {
            switch (sol.getAccion()) {
                case "LOGIN": {
                    String user = (String) sol.obtenerParametro("usuario");
                    String pass = (String) sol.obtenerParametro("contrasena");
                    Usuario u = dao.autenticarUsuario(user, pass);
                    return new Respuesta(true, "Bienvenido, " + u.getNombreCompleto(), u);
                }
                case "REGISTRAR_CLIENTE": {
                    Cliente c = (Cliente) sol.getDatos();
                    dao.registrarCliente(c);
                    return new Respuesta(true, "Cliente registrado exitosamente.", null);
                }
                case "ACTUALIZAR_CLIENTE": {
                    Cliente c = (Cliente) sol.getDatos();
                    dao.actualizarCliente(c);
                    return new Respuesta(true, "Datos del cliente actualizados.", null);
                }
                case "DESACTIVAR_CLIENTE": {
                    String id = (String) sol.getDatos();
                    dao.desactivarCliente(id);
                    return new Respuesta(true, "Cliente desactivado correctamente.", null);
                }
                case "BUSCAR_CLIENTES": {
                    String criterio = (String) sol.getDatos();
                    List<Cliente> clientes = dao.buscarClientes(criterio);
                    return new Respuesta(true, "Consulta completada.", clientes);
                }
                case "LISTAR_TIPOS": {
                    List<TipoProducto> tipos = dao.listarTiposProducto();
                    return new Respuesta(true, "Tipos cargados.", tipos);
                }
                case "REGISTRAR_PRODUCTO": {
                    Producto p = (Producto) sol.getDatos();
                    dao.registrarProducto(p);
                    return new Respuesta(true, "Producto registrado correctamente.", null);
                }
                case "ACTUALIZAR_PRODUCTO": {
                    Producto p = (Producto) sol.getDatos();
                    dao.actualizarProducto(p);
                    return new Respuesta(true, "Producto actualizado correctamente.", null);
                }
                case "ENTRADA_INVENTARIO": {
                    String codigo = (String) sol.obtenerParametro("codigo");
                    int cantidad = (Integer) sol.obtenerParametro("cantidad");
                    int nuevaExistencia = dao.registrarEntradaInventario(codigo, cantidad);
                    return new Respuesta(true, "Entrada registrada. Nueva existencia: " + nuevaExistencia, nuevaExistencia);
                }
                case "BUSCAR_PRODUCTOS": {
                    String criterio = (String) sol.getDatos();
                    List<Producto> productos = dao.buscarProductos(criterio);
                    return new Respuesta(true, "Productos consultados.", productos);
                }
                case "CONFIRMAR_FACTURA": {
                    Factura f = (Factura) sol.getDatos();
                    Factura confirmada = dao.confirmarFactura(f);
                    return new Respuesta(true, "Factura #" + confirmada.getNumeroFactura() + " confirmada con éxito.", confirmada);
                }
                case "BUSCAR_FACTURAS": {
                    String criterio = (String) sol.getDatos();
                    List<Factura> facturas = dao.buscarFacturas(criterio);
                    return new Respuesta(true, "Facturas consultadas.", facturas);
                }
                default:
                    return new Respuesta(false, "Acción no reconocida por el servidor: " + sol.getAccion(), null);
            }
        } catch (FideComproException ex) {
            return new Respuesta(false, ex.getMessage(), null);
        } catch (Exception ex) {
            return new Respuesta(false, "Error interno en el servidor: " + ex.getMessage(), null);
        }
    }
}
