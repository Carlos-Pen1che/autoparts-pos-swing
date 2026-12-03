package persistencia;

/**
 * Error al guardar o leer los archivos.
 * Es checked (hereda de Exception), así que quien la use está obligado a atraparla.
 */
public class PersistenciaException extends Exception {

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
