package vista;

import cliente.ClienteSocket;
import cliente.GeneradorFactura;
import cliente.SistemaFideCompro;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Factura;
import modelo.FideComproException;
import red.Respuesta;
import red.Solicitud;

public class FrmConsultaFacturas extends JFrame {
    private JTextField txtCriterio;
    private JTable tblFacturas;
    private DefaultTableModel modeloTabla;
    private JTextArea txtVistaPrevia;
    private List<Factura> facturasCargadas = new ArrayList<>();

    public FrmConsultaFacturas() {
        setTitle("FideCompro - Consultar facturas");
        setSize(820, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        inicializarComponentes();
        buscarFacturas("");
    }

    private void inicializarComponentes() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelBusqueda.add(new JLabel("Criterio (Número / cliente / fecha):"));
        txtCriterio = new JTextField(25);
        JButton btnBuscar = new JButton("Buscar");
        panelBusqueda.add(txtCriterio);
        panelBusqueda.add(btnBuscar);
        panel.add(panelBusqueda, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(new String[]{"Número", "Fecha", "Cliente", "Total", "Estado"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblFacturas = new JTable(modeloTabla);

        txtVistaPrevia = new JTextArea();
        txtVistaPrevia.setEditable(false);
        txtVistaPrevia.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tblFacturas), new JScrollPane(txtVistaPrevia));
        split.setDividerLocation(200);
        panel.add(split, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        JButton btnVerDetalle = new JButton("Ver detalle");
        JButton btnGenerarArchivo = new JButton("Generar archivo");
        JButton btnVolver = new JButton("Volver");

        botones.add(btnVerDetalle);
        botones.add(btnGenerarArchivo);
        botones.add(btnVolver);
        panel.add(botones, BorderLayout.SOUTH);

        add(panel);

        btnBuscar.addActionListener(e -> buscarFacturas(txtCriterio.getText()));

        btnVerDetalle.addActionListener(e -> mostrarDetalleSeleccionado());

        btnGenerarArchivo.addActionListener(e -> {
            int fila = tblFacturas.getSelectedRow();
            if (fila < 0) {
                JOptionPane.showMessageDialog(this, "Seleccione una factura de la lista.");
                return;
            }
            try {
                Factura f = facturasCargadas.get(fila);
                GeneradorFactura gen = new GeneradorFactura();
                File archivo = gen.crearFacturaFisica(f);
                JOptionPane.showMessageDialog(this, "Archivo generado en:\n" + archivo.getAbsolutePath());
            } catch (FideComproException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnVolver.addActionListener(e -> { dispose(); SistemaFideCompro.abrirMenu(); });
    }

    private void mostrarDetalleSeleccionado() {
        int fila = tblFacturas.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una factura para ver su detalle.");
            return;
        }
        Factura f = facturasCargadas.get(fila);
        GeneradorFactura gen = new GeneradorFactura();
        txtVistaPrevia.setText(gen.construirDesglose(f));
        txtVistaPrevia.setCaretPosition(0);
    }

    @SuppressWarnings("unchecked")
    private void buscarFacturas(String criterio) {
        try {
            Respuesta r = ClienteSocket.enviarSolicitud(new Solicitud("BUSCAR_FACTURAS", criterio));
            facturasCargadas = (List<Factura>) r.getDatos();
            modeloTabla.setRowCount(0);
            for (Factura f : facturasCargadas) {
                modeloTabla.addRow(new Object[]{
                    String.format("%06d", f.getNumeroFactura()),
                    f.getFecha(),
                    f.getCliente().getNombre(),
                    String.format("¢ %.2f", f.getTotal()),
                    f.getEstado()
                });
            }
            txtVistaPrevia.setText("");
        } catch (FideComproException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
