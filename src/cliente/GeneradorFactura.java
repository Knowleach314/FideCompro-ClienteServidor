package cliente;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import modelo.DetalleFactura;
import modelo.Factura;
import modelo.FideComproException;

public class GeneradorFactura {
    private final String rutaDirectorio;

    public GeneradorFactura() {
        this.rutaDirectorio = "facturas_generadas";
    }

    public String construirDesglose(Factura factura) {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================================\n");
        sb.append("                 CADENA MAYORISTA FIDECOMPRO S.A.                   \n");
        sb.append("               Comprobante Electrónico de Facturación               \n");
        sb.append("====================================================================\n");
        sb.append(String.format("Factura N°   : %06d\n", factura.getNumeroFactura()));
        sb.append("Fecha        : ").append(factura.getFecha()).append("\n");
        sb.append("Estado       : ").append(factura.getEstado()).append("\n");
        sb.append("Atendido por : ").append(factura.getUsuario().getNombreCompleto()).append("\n");
        sb.append("--------------------------------------------------------------------\n");
        sb.append("DATOS DEL CLIENTE\n");
        sb.append("Identificación : ").append(factura.getCliente().getIdentificacion()).append("\n");
        sb.append("Nombre         : ").append(factura.getCliente().getNombre()).append("\n");
        sb.append("Teléfono       : ").append(factura.getCliente().getTelefono()).append("\n");
        sb.append("Dirección      : ").append(factura.getCliente().getDireccion()).append("\n");
        sb.append("--------------------------------------------------------------------\n");
        sb.append(String.format("%-10s %-26s %6s %11s %11s\n", "CÓDIGO", "PRODUCTO", "CANT.", "P. UNIT", "SUBTOTAL"));
        sb.append("--------------------------------------------------------------------\n");

        for (DetalleFactura d : factura.getDetalles()) {
            String nombreCorto = d.getProducto().getNombre();
            if (nombreCorto.length() > 25) {
                nombreCorto = nombreCorto.substring(0, 25);
            }
            sb.append(String.format("%-10s %-26s %6d %11.2f %11.2f\n",
                    d.getProducto().getCodigo(),
                    nombreCorto,
                    d.getCantidad(),
                    d.getPrecioUnitario(),
                    d.getSubtotalLinea()));
        }

        sb.append("====================================================================\n");
        sb.append(String.format("%55s %11.2f\n", "SUBTOTAL : ¢", factura.getSubtotal()));
        sb.append(String.format("%55s %11.2f\n", "IMPUESTO : ¢", factura.getImpuesto()));
        sb.append(String.format("%55s %11.2f\n", "TOTAL    : ¢", factura.getTotal()));
        sb.append("====================================================================\n");
        sb.append("         ¡Gracias por su compra en FideCompro Mayorista!            \n");
        return sb.toString();
    }

    public File crearFacturaFisica(Factura factura) throws FideComproException {
        if (factura == null || factura.getNumeroFactura() <= 0) {
            throw new FideComproException("Debe confirmar la factura antes de generar el archivo físico.");
        }
        File carpeta = new File(rutaDirectorio);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
        String nombreArchivo = String.format("Factura_%06d.txt", factura.getNumeroFactura());
        File archivo = new File(carpeta, nombreArchivo);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo, StandardCharsets.UTF_8))) {
            writer.write(construirDesglose(factura));
        } catch (IOException e) {
            throw new FideComproException("Error al guardar el archivo físico: " + e.getMessage());
        }
        return archivo;
    }
}
