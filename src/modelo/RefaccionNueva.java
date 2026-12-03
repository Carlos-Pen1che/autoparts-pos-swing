package modelo;

/**
 * Refacción nueva de fábrica (balatas, filtros, bujías...).
 * Tiene precio fijo y garantía de 12 meses.
 */
public class RefaccionNueva extends Producto {

    // Todas las refacciones nuevas tienen la misma garantía, por eso es static final
    public static final int MESES_GARANTIA = 12;

    public RefaccionNueva(String codigo, String nombre, double precio, int stock, int stockMinimo, String icono) {
        super(codigo, nombre, precio, stock, stockMinimo, icono);
    }

    @Override
    public String getTipo() {
        return "Refacción nueva";
    }

    @Override
    public String getUnidad() {
        return "pza";
    }

    @Override
    public int getMesesGarantia() {
        return MESES_GARANTIA;
    }
}
