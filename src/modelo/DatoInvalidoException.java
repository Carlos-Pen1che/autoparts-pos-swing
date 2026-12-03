package modelo;

/** Se lanza cuando un dato no es válido: precio en cero, nombre vacío, año imposible... */
public class DatoInvalidoException extends ReglaNegocioException {

    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
