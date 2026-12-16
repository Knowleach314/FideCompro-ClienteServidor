package vista;

import cliente.ClienteSocket;
import cliente.SistemaFideCompro;
import java.awt.*;
import javax.swing.*;
import modelo.FideComproException;
import modelo.Usuario;
import red.Respuesta;
import red.Solicitud;

public class FrmLogin extends JFrame {
    private JTextField txtUsuario;
    private JPasswordField txtContrasena;
    private JButton btnIngresar;
    private JButton btnSalir;

    public FrmLogin() {
        setTitle("FideCompro - Inicio de sesión");
        setSize(400, 240);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblTitulo = new JLabel("FideCompro - Inicio de sesión", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTitulo.setForeground(new Color(20, 55, 110));
        panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

        JPanel panelCampos = new JPanel(new GridLayout(2, 2, 10, 12));
        panelCampos.add(new JLabel("Usuario:"));
        txtUsuario = new JTextField();
        panelCampos.add(txtUsuario);

        panelCampos.add(new JLabel("Contraseña:"));
        txtContrasena = new JPasswordField();
        panelCampos.add(txtContrasena);
        panelPrincipal.add(panelCampos, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        btnIngresar = new JButton("Ingresar");
        btnSalir = new JButton("Salir");
        panelBotones.add(btnIngresar);
        panelBotones.add(btnSalir);
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

        add(panelPrincipal);

        btnIngresar.addActionListener(e -> iniciarSesion());
        txtContrasena.addActionListener(e -> iniciarSesion());
        btnSalir.addActionListener(e -> System.exit(0));
    }

    private void iniciarSesion() {
        String usuario = txtUsuario.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());

        if (usuario.isEmpty() || contrasena.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe ingresar usuario y contraseña.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Solicitud sol = new Solicitud("LOGIN");
            sol.agregarParametro("usuario", usuario);
            sol.agregarParametro("contrasena", contrasena);

            Respuesta resp = ClienteSocket.enviarSolicitud(sol);
            Usuario u = (Usuario) resp.getDatos();
            SistemaFideCompro.setUsuarioActual(u);
            dispose();
            SistemaFideCompro.abrirMenu();

        } catch (FideComproException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Acceso denegado", JOptionPane.ERROR_MESSAGE);
            txtContrasena.setText("");
        }
    }
}
