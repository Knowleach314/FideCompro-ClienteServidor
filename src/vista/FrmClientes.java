package vista;

import cliente.ClienteSocket;
import cliente.SistemaFideCompro;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Cliente;
import modelo.FideComproException;
import red.Respuesta;
import red.Solicitud;

public class FrmClientes extends JFrame {
    private JTextField txtIdentificacion, txtNombre, txtTelefono, txtCorreo, txtDireccion;
    private JTable tblClientes;
    private DefaultTableModel modeloTabla;

    public FrmClientes() {
        setTitle("FideCompro - Clientes");
        setSize(760, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        inicializarComponentes();
        cargarClientes("");
    }

    private void inicializarComponentes() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Datos del cliente"));

        txtIdentificacion = new JTextField();
        txtNombre = new JTextField();
        txtTelefono = new JTextField();
        txtCorreo = new JTextField();
        txtDireccion = new JTextField();

        form.add(new JLabel("Identificación:"));
        form.add(txtIdentificacion);
        form.add(new JLabel("Nombre:"));
        form.add(txtNombre);

        form.add(new JLabel("Teléfono:"));
        form.add(txtTelefono);
        form.add(new JLabel("Correo:"));
        form.add(txtCorreo);

        form.add(new JLabel("Dirección:"));
        form.add(txtDireccion);
        form.add(new JLabel(""));
        form.add(new JLabel(""));

        panel.add(form, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(new String[]{"Identificación", "Nombre", "Teléfono", "Correo", "Dirección", "Estado"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblClientes = new JTable(modeloTabla);
        panel.add(new JScrollPane(tblClientes), BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnNuevo = new JButton("Nuevo");
        JButton btnGuardar = new JButton("Guardar");
        JButton btnBuscar = new JButton("Buscar");
        JButton btnModificar = new JButton("Modificar");
        JButton btnDesactivar = new JButton("Desactivar");
        JButton btnVolver = new JButton("Volver");

        botones.add(btnNuevo);
        botones.add(btnGuardar);
        botones.add(btnBuscar);
        botones.add(btnModificar);
        botones.add(btnDesactivar);
        botones.add(btnVolver);
        panel.add(botones, BorderLayout.SOUTH);

        add(panel);

        tblClientes.getSelectionModel().addListSelectionListener(e -> {
            int fila = tblClientes.getSelectedRow();
            if (fila >= 0) {
                txtIdentificacion.setText(modeloTabla.getValueAt(fila, 0).toString());
                txtIdentificacion.setEditable(false);
                txtNombre.setText(modeloTabla.getValueAt(fila, 1).toString());
                txtTelefono.setText(modeloTabla.getValueAt(fila, 2).toString());
                txtCorreo.setText(modeloTabla.getValueAt(fila, 3).toString());
                txtDireccion.setText(modeloTabla.getValueAt(fila, 4).toString());
            }
        });

        btnNuevo.addActionListener(e -> limpiarCampos());

        btnGuardar.addActionListener(e -> {
            try {
                Cliente c = construirClienteDesdeFormulario();
                Respuesta r = ClienteSocket.enviarSolicitud(new Solicitud("REGISTRAR_CLIENTE", c));
                JOptionPane.showMessageDialog(this, r.getMensaje());
                limpiarCampos();
                cargarClientes("");
            } catch (FideComproException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnBuscar.addActionListener(e -> {
            String criterio = JOptionPane.showInputDialog(this, "Ingrese identificación o nombre a buscar (vacío para todos):");
            if (criterio != null) {
                cargarClientes(criterio);
            }
        });

        btnModificar.addActionListener(e -> {
            try {
                Cliente c = construirClienteDesdeFormulario();
                Respuesta r = ClienteSocket.enviarSolicitud(new Solicitud("ACTUALIZAR_CLIENTE", c));
                JOptionPane.showMessageDialog(this, r.getMensaje());
                cargarClientes("");
            } catch (FideComproException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDesactivar.addActionListener(e -> {
            String id = txtIdentificacion.getText().trim();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Seleccione un cliente primero.");
                return;
            }
            try {
                Respuesta r = ClienteSocket.enviarSolicitud(new Solicitud("DESACTIVAR_CLIENTE", id));
                JOptionPane.showMessageDialog(this, r.getMensaje());
                limpiarCampos();
                cargarClientes("");
            } catch (FideComproException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnVolver.addActionListener(e -> { dispose(); SistemaFideCompro.abrirMenu(); });
    }

    private Cliente construirClienteDesdeFormulario() {
        return new Cliente(0,
                txtIdentificacion.getText().trim(),
                txtNombre.getText().trim(),
                txtTelefono.getText().trim(),
                txtCorreo.getText().trim(),
                txtDireccion.getText().trim(),
                true);
    }

    private void limpiarCampos() {
        txtIdentificacion.setText("");
        txtIdentificacion.setEditable(true);
        txtNombre.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtDireccion.setText("");
        tblClientes.clearSelection();
    }

    @SuppressWarnings("unchecked")
    private void cargarClientes(String criterio) {
        try {
            Respuesta r = ClienteSocket.enviarSolicitud(new Solicitud("BUSCAR_CLIENTES", criterio));
            List<Cliente> lista = (List<Cliente>) r.getDatos();
            modeloTabla.setRowCount(0);
            for (Cliente c : lista) {
                modeloTabla.addRow(new Object[]{
                    c.getIdentificacion(), c.getNombre(), c.getTelefono(),
                    c.getCorreo(), c.getDireccion(), c.isActivo() ? "Activo" : "Inactivo"
                });
            }
        } catch (FideComproException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
