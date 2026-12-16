package vista;

import cliente.ClienteSocket;
import cliente.SistemaFideCompro;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.*;
import red.Respuesta;
import red.Solicitud;

public class FrmProductos extends JFrame {
    private JTextField txtCodigo, txtNombre, txtDescripcion, txtPrecio, txtExistencia, txtStockMinimo;
    private JComboBox<TipoProducto> cmbTipo;
    private JComboBox<String> cmbCategoriaFiscal;
    private JTable tblProductos;
    private DefaultTableModel modeloTabla;

    public FrmProductos() {
        setTitle("FideCompro - Productos e Inventario");
        setSize(840, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        inicializarComponentes();
        cargarTipos();
        cargarProductos("");
    }

    private void inicializarComponentes() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Datos del producto e inventario"));

        txtCodigo = new JTextField();
        txtNombre = new JTextField();
        txtDescripcion = new JTextField();
        cmbTipo = new JComboBox<>();
        cmbCategoriaFiscal = new JComboBox<>(new String[]{"GRAVADO", "EXENTO"});
        txtPrecio = new JTextField();
        txtExistencia = new JTextField();
        txtStockMinimo = new JTextField();

        form.add(new JLabel("Código:"));
        form.add(txtCodigo);
        form.add(new JLabel("Nombre:"));
        form.add(txtNombre);

        form.add(new JLabel("Tipo:"));
        form.add(cmbTipo);
        form.add(new JLabel("Impuesto:"));
        form.add(cmbCategoriaFiscal);

        form.add(new JLabel("Precio (¢):"));
        form.add(txtPrecio);
        form.add(new JLabel("Existencia:"));
        form.add(txtExistencia);

        form.add(new JLabel("Stock mínimo:"));
        form.add(txtStockMinimo);
        form.add(new JLabel("Descripción:"));
        form.add(txtDescripcion);

        panel.add(form, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(
                new String[]{"Código", "Nombre", "Tipo", "Fiscal", "Precio", "Existencia", "Stock Mín.", "Estado Stock"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblProductos = new JTable(modeloTabla);

        tblProductos.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String alerta = table.getValueAt(row, 7).toString();
                if (!isSelected) {
                    if ("STOCK BAJO".equals(alerta)) {
                        c.setBackground(new Color(255, 224, 224));
                        c.setForeground(new Color(160, 0, 0));
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });

        panel.add(new JScrollPane(tblProductos), BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnNuevo = new JButton("Nuevo");
        JButton btnGuardar = new JButton("Guardar");
        JButton btnBuscar = new JButton("Buscar");
        JButton btnModificar = new JButton("Modificar");
        JButton btnEntrada = new JButton("Entrada");
        JButton btnVolver = new JButton("Volver");

        botones.add(btnNuevo);
        botones.add(btnGuardar);
        botones.add(btnBuscar);
        botones.add(btnModificar);
        botones.add(btnEntrada);
        botones.add(btnVolver);
        panel.add(botones, BorderLayout.SOUTH);

        add(panel);

        tblProductos.getSelectionModel().addListSelectionListener(e -> {
            int fila = tblProductos.getSelectedRow();
            if (fila >= 0) {
                txtCodigo.setText(modeloTabla.getValueAt(fila, 0).toString());
                txtCodigo.setEditable(false);
                txtNombre.setText(modeloTabla.getValueAt(fila, 1).toString());
                String tipoNombre = modeloTabla.getValueAt(fila, 2).toString();
                for (int i = 0; i < cmbTipo.getItemCount(); i++) {
                    if (cmbTipo.getItemAt(i).getNombre().equals(tipoNombre)) {
                        cmbTipo.setSelectedIndex(i);
                        break;
                    }
                }
                cmbCategoriaFiscal.setSelectedItem(modeloTabla.getValueAt(fila, 3).toString());
                txtPrecio.setText(modeloTabla.getValueAt(fila, 4).toString());
                txtExistencia.setText(modeloTabla.getValueAt(fila, 5).toString());
                txtExistencia.setEditable(false);
                txtStockMinimo.setText(modeloTabla.getValueAt(fila, 6).toString());
            }
        });

        btnNuevo.addActionListener(e -> limpiarCampos());

        btnGuardar.addActionListener(e -> {
            try {
                Producto p = construirProductoDesdeFormulario();
                Respuesta r = ClienteSocket.enviarSolicitud(new Solicitud("REGISTRAR_PRODUCTO", p));
                JOptionPane.showMessageDialog(this, r.getMensaje());
                limpiarCampos();
                cargarProductos("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnBuscar.addActionListener(e -> {
            String criterio = JOptionPane.showInputDialog(this, "Buscar producto por código, nombre o tipo:");
            if (criterio != null) cargarProductos(criterio);
        });

        btnModificar.addActionListener(e -> {
            try {
                Producto p = construirProductoDesdeFormulario();
                Respuesta r = ClienteSocket.enviarSolicitud(new Solicitud("ACTUALIZAR_PRODUCTO", p));
                JOptionPane.showMessageDialog(this, r.getMensaje());
                cargarProductos("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnEntrada.addActionListener(e -> {
            String codigo = txtCodigo.getText().trim();
            if (codigo.isEmpty()) {
                codigo = JOptionPane.showInputDialog(this, "Ingrese el código del producto:");
            }
            if (codigo == null || codigo.trim().isEmpty()) return;

            String cantStr = JOptionPane.showInputDialog(this, "Cantidad de unidades recibidas para " + codigo + ":");
            if (cantStr == null) return;

            try {
                int cant = Integer.parseInt(cantStr.trim());
                Solicitud sol = new Solicitud("ENTRADA_INVENTARIO");
                sol.agregarParametro("codigo", codigo);
                sol.agregarParametro("cantidad", cant);
                Respuesta r = ClienteSocket.enviarSolicitud(sol);
                JOptionPane.showMessageDialog(this, r.getMensaje());
                cargarProductos("");
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Ingrese un número entero válido.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (FideComproException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnVolver.addActionListener(e -> { dispose(); SistemaFideCompro.abrirMenu(); });
    }

    private Producto construirProductoDesdeFormulario() throws FideComproException {
        try {
            String cod = txtCodigo.getText().trim().toUpperCase();
            String nom = txtNombre.getText().trim();
            String desc = txtDescripcion.getText().trim();
            TipoProducto tipo = (TipoProducto) cmbTipo.getSelectedItem();
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            int exist = txtExistencia.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtExistencia.getText().trim());
            int min = Integer.parseInt(txtStockMinimo.getText().trim());

            if ("EXENTO".equals(cmbCategoriaFiscal.getSelectedItem())) {
                return new ProductoExento(cod, nom, desc, tipo, precio, exist, min, true);
            }
            return new ProductoGravado(cod, nom, desc, tipo, precio, exist, min, true);
        } catch (NumberFormatException e) {
            throw new FideComproException("Verifique que precio, existencia y stock mínimo sean valores numéricos válidos.");
        }
    }

    private void limpiarCampos() {
        txtCodigo.setText("");
        txtCodigo.setEditable(true);
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtPrecio.setText("");
        txtExistencia.setText("");
        txtExistencia.setEditable(true);
        txtStockMinimo.setText("");
        tblProductos.clearSelection();
    }

    @SuppressWarnings("unchecked")
    private void cargarTipos() {
        try {
            Respuesta r = ClienteSocket.enviarSolicitud(new Solicitud("LISTAR_TIPOS"));
            List<TipoProducto> tipos = (List<TipoProducto>) r.getDatos();
            cmbTipo.removeAllItems();
            for (TipoProducto t : tipos) {
                cmbTipo.addItem(t);
            }
        } catch (FideComproException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    private void cargarProductos(String criterio) {
        try {
            Respuesta r = ClienteSocket.enviarSolicitud(new Solicitud("BUSCAR_PRODUCTOS", criterio));
            List<Producto> lista = (List<Producto>) r.getDatos();
            modeloTabla.setRowCount(0);
            for (Producto p : lista) {
                modeloTabla.addRow(new Object[]{
                    p.getCodigo(), p.getNombre(), p.getTipo().getNombre(),
                    p.getCategoriaFiscal(), String.format("%.2f", p.getPrecio()),
                    p.getExistencia(), p.getStockMinimo(),
                    p.tieneStockBajo() ? "STOCK BAJO" : "Normal"
                });
            }
        } catch (FideComproException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
