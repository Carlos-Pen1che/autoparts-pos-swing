package modelo;

/**
 * Vale de reembolso: se entrega cuando el cliente no deja su pieza usada (casco)
 * y se canjea una sola vez, cuando la devuelve.
 *
 * El folio se genera solo (VR-0001, VR-0002...) con un contador static:
 * es de la clase y no de cada vale, así todos los vales comparten el mismo
 * consecutivo.
 */
public class ValeReembolso {

    // Contador compartido por todos los vales. Es private para que nadie lo cambie desde fuera.
    private static int contador = 0;

    private String folio;
    private double monto;
    private boolean canjeado;

    public ValeReembolso(double monto) {
        if (monto <= 0) {
            throw new DatoInvalidoException("El monto del vale debe ser mayor que cero");
        }
        this.folio = generarFolio();
        this.monto = monto;
        this.canjeado = false;
    }

    /** Saca el siguiente folio: VR-0001, VR-0002... */
    private static String generarFolio() {
        contador++;
        return String.format("VR-%04d", contador);
    }

    public String getFolio() {
        return folio;
    }

    public double getMonto() {
        return monto;
    }

    public boolean isCanjeado() {
        return canjeado;
    }

    /**
     * Marca el vale como canjeado.
     *
     * @return true si se canjeó ahora, false si ya estaba canjeado (no se puede usar dos veces)
     */
    public boolean canjear() {
        if (canjeado) {
            return false;
        }
        canjeado = true;
        return true;
    }

    /** Texto del estado para el comprobante: "pendiente" o "canjeado". */
    public String getEstado() {
        if (canjeado) {
            return "canjeado";
        }
        return "pendiente";
    }

    @Override
    public String toString() {
        return folio + " - $" + monto + " - " + getEstado();
    }
}
