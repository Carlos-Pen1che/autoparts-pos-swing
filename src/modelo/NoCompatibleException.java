package modelo;

/** Se lanza cuando una refacción no le queda al vehículo del cliente. */
public class NoCompatibleException extends ReglaNegocioException {

    public NoCompatibleException(String nombreProducto, Vehiculo vehiculo) {
        super(nombreProducto + " no es compatible con " + vehiculo);
    }
}
