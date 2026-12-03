package modelo;

/** Se lanza cuando no hay suficientes piezas o litros para vender. */
public class SinExistenciaException extends ReglaNegocioException {

    public SinExistenciaException(String nombreProducto, double disponible) {
        super("No hay suficiente existencia de " + nombreProducto + ". Disponible: " + disponible);
    }
}
