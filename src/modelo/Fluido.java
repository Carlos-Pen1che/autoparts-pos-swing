package modelo;

/**
 * Fluidos y lubricantes (aceite, anticongelante...).
 * Se venden por litro o por galón de 5 litros, y le sirven a cualquier carro.
 */
public class Fluido extends Producto {

    public static final double LITROS_POR_GALON = 5.0;

    // true = se vende por litro, false = se vende por galón
    private boolean porLitro;

    public Fluido(String codigo, String nombre, double precio, double stock, double stockMinimo,
            String icono, boolean porLitro) {
        super(codigo, nombre, precio, stock, stockMinimo, icono);
        this.porLitro = porLitro;
    }

    @Override
    public String getTipo() {
        return "Fluido";
    }

    @Override
    public String getUnidad() {
        if (porLitro) {
            return "L";
        }
        return "galones";
    }

    /** Los fluidos son de uso universal: le quedan a cualquier vehículo. */
    @Override
    public boolean esCompatible(Vehiculo vehiculo) {
        return true;
    }

    public boolean isPorLitro() {
        return porLitro;
    }
}
