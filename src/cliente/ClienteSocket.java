package cliente;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import modelo.FideComproException;
import red.Respuesta;
import red.Solicitud;

public class ClienteSocket {
    private static final String HOST = "127.0.0.1";
    private static final int PUERTO = 5000;

    public static Respuesta enviarSolicitud(Solicitud solicitud) throws FideComproException {
        try (Socket socket = new Socket(HOST, PUERTO);
             ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream())) {

            salida.writeObject(solicitud);
            salida.flush();

            Respuesta respuesta = (Respuesta) entrada.readObject();
            if (!respuesta.isExito()) {
                throw new FideComproException(respuesta.getMensaje());
            }
            return respuesta;

        } catch (FideComproException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new FideComproException("No se pudo conectar con el servidor FideCompro (" + HOST + ":" + PUERTO + "). "
                    + "Verifique que ServidorFideCompro esté ejecutándose.");
        }
    }
}
