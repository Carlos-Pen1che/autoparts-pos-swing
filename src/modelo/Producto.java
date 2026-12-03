package modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase padre de todos los productos de la refaccionaria.
 *
 * Es abstracta porque no existe un "producto" así nada más: siempre es una
 * refacción nueva, una pieza reconstruida o un fluido. Aquí van los datos que
 * tienen todos, y cada clase hija completa lo que le falta.
 *
 * Implementa Serializable para poder guardarse en un archivo (persistencia).
 */
public abstract class Producto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String codigo;
    private String nombre;
    private double precio;
    private double stock;
    private double stockMinimo;
    private String icono;
    private List<Vehiculo> compatibles;

    public Producto(String codigo, String nombre, double precio, double stock, double stockMinimo, String icono) {
        this.codigo = codigo;
        setNombre(nombre);
        setPrecio(precio);
        setStock(stock);
        setStockMinimo(stockMinimo);
        this.icono = icono;
        this.compatibles = new ArrayList<Vehiculo>();
    }

    /* ---------- Métodos abstractos: cada hija los hace a su manera ---------- */

    /** Devuelve el tipo de producto, por ejemplo "Refacción nueva". */
    public abstract String getTipo();

    /** Devuelve la unidad en que se vende: "pza", "L" o "galones". */
    public abstract String getUnidad();

    /* ---------- Métodos que las hijas pueden cambiar (sobrescribir) ---------- */

    /** Cargo por casco de una pieza. Normalmente es 0; solo las reconstruidas cobran. */
    public double getCargoCasco() {
        return 0;
    }

    /** Meses de garantía. Normalmente 0; las refacciones nuevas y reconstruidas sí tienen. */
    public int getMesesGarantia() {
        return 0;
    }

    /** Revisa si el producto le queda al vehículo, buscándolo en su lista de compatibles. */
    public boolean esCompatible(Vehiculo vehiculo) {
        for (Vehiculo v : compatibles) {
            if (v.esIgualA(vehiculo)) {
                return true;
            }
        }
        return false;
    }

    /* ---------- Compatibilidad ---------- */

    /** Agrega un rango de años compatibles, por ejemplo Nissan Versa del 2015 al 2020. */
    public void agregarCompatible(String marca, String modelo, int anioInicio, int anioFin) {
        for (int anio = anioInicio; anio <= anioFin; anio++) {
            compatibles.add(new Vehiculo(marca, modelo, anio));
        }
    }

    public List<Vehiculo> getCompatibles() {
        return compatibles;
    }

    /* ---------- Existencias ---------- */

    /** Dice si hay suficiente existencia para vender esa cantidad. */
    public boolean hayStock(double cantidad) {
        return cantidad <= stock;
    }

    /** Resta la cantidad vendida. Si no alcanza, no deja vender. */
    public void descontarStock(double cantidad) {
        if (cantidad <= 0) {
            throw new DatoInvalidoException("La cantidad debe ser mayor que cero");
        }
        if (!hayStock(cantidad)) {
            throw new SinExistenciaException(nombre, stock);
        }
        stock = stock - cantidad;
    }

    /** Sube la existencia cuando llega mercancía. */
    public void agregarStock(double cantidad) {
        if (cantidad <= 0) {
            throw new DatoInvalidoException("La cantidad debe ser mayor que cero");
        }
        stock = stock + cantidad;
    }

    /**
     * Revisa si se puede vender esta cantidad a este vehículo.
     * Si no le queda al carro lanza NoCompatibleException,
     * y si no alcanza la existencia lanza SinExistenciaException.
     */
    public void verificarVenta(Vehiculo vehiculo, double cantidad) {
        if (!esCompatible(vehiculo)) {
            throw new NoCompatibleException(nombre, vehiculo);
        }
        if (!hayStock(cantidad)) {
            throw new SinExistenciaException(nombre, stock);
        }
    }

    /** Dice si quedan pocas piezas (menos que el stock mínimo). */
    public boolean tieneStockBajo() {
        return stock > 0 && stock < stockMinimo;
    }

    /** Existencia ya escrita bonita para la tarjeta, por ejemplo "14" o "120 L". */
    public String getExistenciaTexto() {
        String numero;
        if (stock == (int) stock) {
            numero = String.valueOf((int) stock);
        } else {
            numero = String.valueOf(stock);
        }
        if (getUnidad().equals("pza")) {
            return numero;
        }
        return numero + " " + getUnidad();
    }

    /* ---------- Getters y setters ---------- */

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre no puede estar vacío");
        }
        this.nombre = nombre.trim();
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        if (precio <= 0) {
            throw new DatoInvalidoException("El precio debe ser mayor que cero");
        }
        this.precio = precio;
    }

    public double getStock() {
        return stock;
    }

    public void setStock(double stock) {
        if (stock < 0) {
            throw new DatoInvalidoException("El stock no puede ser negativo");
        }
        this.stock = stock;
    }

    public double getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(double stockMinimo) {
        if (stockMinimo < 0) {
            throw new DatoInvalidoException("El stock mínimo no puede ser negativo");
        }
        this.stockMinimo = stockMinimo;
    }

    public String getIcono() {
        return icono;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
