package modelo;

/**
 * Un renglón de la nota de venta: qué producto, cuántas piezas (o litros) y,
 * si es pieza reconstruida, si el cliente entregó su casco.
 *
 * La línea guarda el cargo por casco que se le aplicó, para que el
 * comprobante pueda desglosarlo.
 */
public class LineaVenta {

    // Cantidad mínima que se puede vender (medio litro de fluido; las piezas se venden de 1 en 1)
    public static final double CANTIDAD_MINIMA = 0.5;

    private Producto producto;
    private double cantidad;
    private Boolean entregaCasco; // true = lo entregó, false = no, null = el producto no maneja casco
    private double cargoCasco;

    /**
     * Crea el renglón y calcula el cargo por casco.
     *
     * @param entregaCasco true si el cliente entregó su pieza usada, false si no,
     *                     y null cuando el producto no maneja casco
     */
    public LineaVenta(Producto producto, double cantidad, Boolean entregaCasco) {
        if (producto == null) {
            throw new DatoInvalidoException("La línea necesita un producto");
        }
        // Lo mínimo que se vende es medio litro. Se escribe con "!(... >= ...)" para que
        // también se rechace un número inválido (NaN), que no es mayor ni menor que nada.
        if (!(cantidad >= CANTIDAD_MINIMA)) {
            throw new DatoInvalidoException("La cantidad mínima de venta es " + CANTIDAD_MINIMA);
        }
        this.producto = producto;
        this.cantidad = cantidad;
        this.entregaCasco = entregaCasco;
        calcularCargoCasco();
    }

    /**
     * Si el producto cobra casco (solo las reconstruidas) y el cliente no
     * entregó su pieza usada, se cobra el cargo. Si la entrega, el cargo se anula.
     * Aquí se usa el polimorfismo: getCargoCasco() vale 0 en los demás productos.
     */
    private void calcularCargoCasco() {
        if (producto.getCargoCasco() > 0 && !Boolean.TRUE.equals(entregaCasco)) {
            cargoCasco = producto.getCargoCasco();
        } else {
            cargoCasco = 0;
        }
    }

    public Producto getProducto() {
        return producto;
    }

    public double getCantidad() {
        return cantidad;
    }

    public Boolean getEntregaCasco() {
        return entregaCasco;
    }

    /** Precio de una unidad de venta (pieza, litro o galón). */
    public double getPrecioUnitario() {
        return producto.getPrecio();
    }

    public double getSubtotal() {
        return NotaVenta.redondear(producto.getPrecio() * cantidad);
    }

    public double getCargoCasco() {
        return cargoCasco;
    }

    /** Dice si en este renglón sí se cobró el casco. */
    public boolean cobraCasco() {
        return cargoCasco > 0;
    }

    public boolean esPiezaReconstruida() {
        return producto instanceof PiezaReconstruida;
    }

    /** Cantidad lista para mostrarse: "2", "2.5 L" o "2 gal.". */
    public String getCantidadTexto() {
        String numero;
        if (cantidad == (int) cantidad) {
            numero = String.valueOf((int) cantidad);
        } else {
            numero = String.valueOf(cantidad);
        }
        if (producto instanceof Fluido) {
            Fluido fluido = (Fluido) producto;
            if (fluido.isPorLitro()) {
                return numero + " L";
            }
            return numero + " gal.";
        }
        return numero;
    }
}
