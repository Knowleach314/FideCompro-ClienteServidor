package cliente;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import modelo.Usuario;
import vista.*;

public class SistemaFideCompro {
    private static Usuario usuarioActual;

    public static Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public static void setUsuarioActual(Usuario usuario) {
        usuarioActual = usuario;
    }

    public static void abrirLogin() {
        usuarioActual = null;
        new FrmLogin().setVisible(true);
    }

    public static void abrirMenu() {
        new FrmMenuPrincipal().setVisible(true);
    }

    public static void abrirClientes() {
        new FrmClientes().setVisible(true);
    }

    public static void abrirProductos() {
        new FrmProductos().setVisible(true);
    }

    public static void abrirFacturacion() {
        new FrmFacturacion().setVisible(true);
    }

    public static void abrirConsultaFacturas() {
        new FrmConsultaFacturas().setVisible(true);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> abrirLogin());
    }
}
