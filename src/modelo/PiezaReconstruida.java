package modelo;

/**
 * Pieza reconstruida (alternadores, baterías, marchas).
 * Además del precio se cobra un "cargo por casco": si el cliente entrega
 * su pieza vieja, ese cargo no se cobra.
 */
public class PiezaReconstruida extends Producto {

    public static final int MESES_GARANTIA = 6;

    private double cargoCasco;

    public PiezaReconstruida(String codigo, String nombre, double precio, int stock, int stockMinimo,
            String icono, double cargoCasco) {
        super(codigo, nombre, precio, stock, stockMinimo, icono);
        setCargoCasco(cargoCasco);
    }

    @Override
    public String getTipo() {
        return "Pieza reconstruida";
    }

    @Override
    public String getUnidad() {
        return "pza";
    }

    /** Aquí sí se cobra casco: se cambia el 0 que viene de Producto. */
    @Override
    public double getCargoCasco() {
        return cargoCasco;
    }

    @Override
    public int getMesesGarantia() {
        return MESES_GARANTIA;
    }

    public void setCargoCasco(double cargoCasco) {
        if (cargoCasco < 0) {
            throw new DatoInvalidoException("El cargo por casco no puede ser negativo");
        }
        this.cargoCasco = cargoCasco;
    }
}
