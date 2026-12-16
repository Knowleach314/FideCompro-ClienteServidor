package vista;

import cliente.ClienteSocket;
import cliente.GeneradorFactura;
import cliente.SistemaFideCompro;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.*;
import red.Respuesta;
import red.Solicitud;

public class FrmFacturacion extends JFrame {
    private JLabel lblNumero, lblFecha, lblSubtotal, lblImpuesto, lblTotal;
    private JComboBox<Cliente> cmbClientes;
    private JComboBox<Producto> cmbProductos;
    private JTextField txtCantidad;
    private JTable tblDetalle;
    private DefaultTableModel modeloDetalle;
    private JButton btnAgregar, btnQuitar, btnConfirmar, btnGenerarArchivo, btnCancelar;

    private Factura facturaActual;

    public FrmFacturacion() {
        setTitle("FideCompro - Nueva factura");
        setSize(800, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        facturaActual = new Factura();
        facturaActual.setUsuario(SistemaFideCompro.getUsuarioActual());
        inicializarComponentes();
        cargarCombos();
    }

    private void inicializarComponentes() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JPanel panelSuperior = new JPanel(new GridLayout(4, 3, 8, 8));
        panelSuperior.setBorder(BorderFactory.createTitledBorder("Encabezado de Factura"));

        lblNumero = new JLabel("Automático");
        lblNumero.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblFecha = new JLabel(LocalDate.now().toString());
        cmbClientes = new JComboBox<>();
        JButton btnBuscarCliente = new JButton("Buscar cliente");

        cmbProductos = new JComboBox<>();
        JButton btnBuscarProducto = new JButton("Buscar producto");
        txtCantidad = new JTextField("1");

        panelSuperior.add(new JLabel("Número:"));
        panelSuperior.add(lblNumero);
        panelSuperior.add(new JLabel("Fecha: " + lblFecha.getText()));

        panelSuperior.add(new JLabel("Cliente:"));
        panelSuperior.add(cmbClientes);
        panelSuperior.add(btnBuscarCliente);

        panelSuperior.add(new JLabel("Producto:"));
        panelSuperior.add(cmbProductos);
        panelSuperior.add(btnBuscarProducto);

        panelSuperior.add(new JLabel("Cantidad:"));
        panelSuperior.add(txtCantidad);
        btnAgregar = new JButton("Agregar");
        panelSuperior.add(btnAgregar);

        panel.add(panelSuperior, BorderLayout.NORTH);

        modeloDetalle = new DefaultTableModel(new String[]{"Código", "Producto", "Cantidad", "Precio", "Impuesto", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblDetalle = new JTable(modeloDetalle);
        panel.add(new JScrollPane(tblDetalle), BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new BorderLayout(10, 10));
        JPanel panelTotales = new JPanel(new GridLayout(3, 2, 5, 5));
        panelTotales.setBorder(BorderFactory.createTitledBorder("Totales"));

        lblSubtotal = new JLabel("¢ 0.00");
        lblImpuesto = new JLabel("¢ 0.00");
        lblTotal = new JLabel("¢ 0.00");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));

        panelTotales.add(new JLabel("Subtotal:"));
        panelTotales.add(lblSubtotal);
        panelTotales.add(new JLabel("Impuesto:"));
        panelTotales.add(lblImpuesto);
        panelTotales.add(new JLabel("Total:"));
        panelTotales.add(lblTotal);
        panelInferior.add(panelTotales, BorderLayout.EAST);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));
        btnQuitar = new JButton("Quitar");
        btnConfirmar = new JButton("Confirmar factura");
        btnGenerarArchivo = new JButton("Generar archivo");
        btnGenerarArchivo.setEnabled(false);
        btnCancelar = new JButton("Cancelar");

        panelBotones.add(btnQuitar);
        panelBotones.add(btnConfirmar);
        panelBotones.add(btnGenerarArchivo);
        panelBotones.add(btnCancelar);
        panelInferior.add(panelBotones, BorderLayout.CENTER);

        panel.add(panelInferior, BorderLayout.SOUTH);
        add(panel);

        btnBuscarCliente.addActionListener(e -> {
            String filtro = JOptionPane.showInputDialog(this, "Filtrar clientes por nombre o identificación:");
            if (filtro != null) filtrarClientes(filtro);
        });

        btnBuscarProducto.addActionListener(e -> {
            String filtro = JOptionPane.showInputDialog(this, "Filtrar productos por código o nombre:");
            if (filtro != null) filtrarProductos(filtro);
        });

        btnAgregar.addActionListener(e -> agregarLinea());

        btnQuitar.addActionListener(e -> {
            int fila = tblDetalle.getSelectedRow();
            if (fila >= 0) {
                facturaActual.quitarDetalle(fila);
                refrescarTablaYTotales();
            } else {
                JOptionPane.showMessageDialog(this, "Seleccione una línea del detalle para quitar.");
            }
        });

        btnConfirmar.addActionListener(e -> confirmarFactura());

        btnGenerarArchivo.addActionListener(e -> {
            try {
                GeneradorFactura gen = new GeneradorFactura();
                File archivo = gen.crearFacturaFisica(facturaActual);
                JOptionPane.showMessageDialog(this,
                        "Factura física generada correctamente en:\n" + archivo.getAbsolutePath(),
                        "Archivo generado", JOptionPane.INFORMATION_MESSAGE);
            } catch (FideComproException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancelar.addActionListener(e -> { dispose(); SistemaFideCompro.abrirMenu(); });
    }

    private void agregarLinea() {
        try {
            Producto prod = (Producto) cmbProductos.getSelectedItem();
            int cant = Integer.parseInt(txtCantidad.getText().trim());
            facturaActual.agregarDetalle(prod, cant);
            refrescarTablaYTotales();
            txtCantidad.setText("1");
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Ingrese una cantidad entera válida.", "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (FideComproException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación de stock", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refrescarTablaYTotales() {
        modeloDetalle.setRowCount(0);
        for (DetalleFactura d : facturaActual.getDetalles()) {
            modeloDetalle.addRow(new Object[]{
                d.getProducto().getCodigo(),
                d.getProducto().getNombre(),
                d.getCantidad(),
                String.format("%.2f", d.getPrecioUnitario()),
                String.format("%.2f", d.getImpuestoLinea()),
                String.format("%.2f", d.getSubtotalLinea())
            });
        }
        lblSubtotal.setText(String.format("¢ %.2f", facturaActual.getSubtotal()));
        lblImpuesto.setText(String.format("¢ %.2f", facturaActual.getImpuesto()));
        lblTotal.setText(String.format("¢ %.2f", facturaActual.getTotal()));
    }

    private void confirmarFactura() {
        Cliente clienteSel = (Cliente) cmbClientes.getSelectedItem();
        if (clienteSel == null) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un cliente.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (facturaActual.getDetalles().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe agregar al menos un producto a la factura.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int conf = JOptionPane.showConfirmDialog(this,
                "¿Confirma la emisión de la factura por un total de ¢ " + String.format("%.2f", facturaActual.getTotal()) + "?\n"
                + "Esta acción descontará el inventario automáticamente.",
                "Confirmar venta", JOptionPane.YES_NO_OPTION);

        if (conf != JOptionPane.YES_OPTION) return;

        try {
            facturaActual.setCliente(clienteSel);
            Respuesta r = ClienteSocket.enviarSolicitud(new Solicitud("CONFIRMAR_FACTURA", facturaActual));
            facturaActual = (Factura) r.getDatos();

            lblNumero.setText(String.format("%06d", facturaActual.getNumeroFactura()));
            lblFecha.setText(facturaActual.getFecha());

            btnAgregar.setEnabled(false);
            btnQuitar.setEnabled(false);
            btnConfirmar.setEnabled(false);
            btnGenerarArchivo.setEnabled(true);

            JOptionPane.showMessageDialog(this, r.getMensaje(), "Venta confirmada", JOptionPane.INFORMATION_MESSAGE);
        } catch (FideComproException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al confirmar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarCombos() {
        filtrarClientes("");
        filtrarProductos("");
    }

    @SuppressWarnings("unchecked")
    private void filtrarClientes(String criterio) {
        try {
            Respuesta r = ClienteSocket.enviarSolicitud(new Solicitud("BUSCAR_CLIENTES", criterio));
            List<Cliente> lista = (List<Cliente>) r.getDatos();
            cmbClientes.removeAllItems();
            for (Cliente c : lista) {
                if (c.isActivo()) cmbClientes.addItem(c);
            }
        } catch (FideComproException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    private void filtrarProductos(String criterio) {
        try {
            Respuesta r = ClienteSocket.enviarSolicitud(new Solicitud("BUSCAR_PRODUCTOS", criterio));
            List<Producto> lista = (List<Producto>) r.getDatos();
            cmbProductos.removeAllItems();
            for (Producto p : lista) {
                if (p.isActivo()) cmbProductos.addItem(p);
            }
        } catch (FideComproException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
