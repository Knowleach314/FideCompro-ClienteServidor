package vista;

import cliente.SistemaFideCompro;
import java.awt.*;
import javax.swing.*;
import modelo.Usuario;

public class FrmMenuPrincipal extends JFrame {
    private JComboBox<String> cmbModulos;

    public FrmMenuPrincipal() {
        setTitle("FideCompro - Menú principal");
        setSize(520, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        Usuario u = SistemaFideCompro.getUsuarioActual();
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JPanel panelSuperior = new JPanel(new GridLayout(2, 1));
        JLabel lblTitulo = new JLabel("FideCompro - Menú principal", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblTitulo.setForeground(new Color(20, 55, 110));

        String infoSesion = (u != null)
                ? "Sesión activa | Usuario: " + u.getNombreUsuario() + " (" + u.getNombreCompleto() + " - " + u.getRol() + ")"
                : "Sesión activa";
        JLabel lblSesion = new JLabel(infoSesion, SwingConstants.CENTER);
        lblSesion.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panelSuperior.add(lblTitulo);
        panelSuperior.add(lblSesion);
        panel.add(panelSuperior, BorderLayout.NORTH);

        JPanel panelCentral = new JPanel(new GridLayout(3, 2, 10, 10));
        panelCentral.setBorder(BorderFactory.createTitledBorder("Acceso directo a módulos"));

        JButton btnClientes = new JButton("Clientes");
        JButton btnProductos = new JButton("Productos / Inventario");
        JButton btnFacturacion = new JButton("Facturación");
        JButton btnConsultar = new JButton("Consultar facturas");

        cmbModulos = new JComboBox<>(new String[]{
            "Clientes", "Productos", "Inventario", "Facturación", "Consultar facturas"
        });
        JButton btnAbrirModulo = new JButton("Abrir módulo");

        panelCentral.add(btnClientes);
        panelCentral.add(btnProductos);
        panelCentral.add(btnFacturacion);
        panelCentral.add(btnConsultar);
        panelCentral.add(cmbModulos);
        panelCentral.add(btnAbrirModulo);
        panel.add(panelCentral, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCerrarSesion = new JButton("Cerrar sesión");
        panelInferior.add(btnCerrarSesion);
        panel.add(panelInferior, BorderLayout.SOUTH);

        add(panel);

        btnClientes.addActionListener(e -> { dispose(); SistemaFideCompro.abrirClientes(); });
        btnProductos.addActionListener(e -> { dispose(); SistemaFideCompro.abrirProductos(); });
        btnFacturacion.addActionListener(e -> { dispose(); SistemaFideCompro.abrirFacturacion(); });
        btnConsultar.addActionListener(e -> { dispose(); SistemaFideCompro.abrirConsultaFacturas(); });

        btnAbrirModulo.addActionListener(e -> {
            String sel = (String) cmbModulos.getSelectedItem();
            dispose();
            switch (sel) {
                case "Clientes": SistemaFideCompro.abrirClientes(); break;
                case "Productos":
                case "Inventario": SistemaFideCompro.abrirProductos(); break;
                case "Facturación": SistemaFideCompro.abrirFacturacion(); break;
                case "Consultar facturas": SistemaFideCompro.abrirConsultaFacturas(); break;
            }
        });

        btnCerrarSesion.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "¿Desea cerrar la sesión actual?",
                    "Confirmar cierre de sesión", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                SistemaFideCompro.abrirLogin();
            }
        });
    }
}
