package servidor;

import java.net.ServerSocket;
import java.net.Socket;

public class ServidorFideCompro {
    public static final int PUERTO = 5000;

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("  SERVIDOR CONCURRENTE FIDECOMPRO INICIADO");
        System.out.println("  Escuchando conexiones TCP en puerto: " + PUERTO);
        System.out.println("=================================================");

        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
            while (true) {
                Socket clienteSocket = serverSocket.accept();
                Thread hiloCliente = new Thread(new ManejadorCliente(clienteSocket));
                hiloCliente.start();
            }
        } catch (Exception e) {
            System.err.println("Error fatal en el servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
