package red;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Solicitud implements Serializable {
    private static final long serialVersionUID = 1L;

    private String accion;
    private Object datos;
    private Map<String, Object> parametros;

    public Solicitud(String accion) {
        this.accion = accion;
        this.parametros = new HashMap<>();
    }

    public Solicitud(String accion, Object datos) {
        this.accion = accion;
        this.datos = datos;
        this.parametros = new HashMap<>();
    }

    public void agregarParametro(String clave, Object valor) {
        this.parametros.put(clave, valor);
    }

    public Object obtenerParametro(String clave) {
        return this.parametros.get(clave);
    }

    public String getAccion() { return accion; }
    public Object getDatos() { return datos; }
    public void setDatos(Object datos) { this.datos = datos; }
}
