package modelo;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Nota de venta: folio, fecha, vehículo del cliente, renglones y vales.
 *
 * Una nota es para un solo vehículo. Aquí NO se descuenta la existencia:
 * eso se hace hasta confirmar la venta, así cancelar una nota no toca el almacén.
 *
 * También arma el texto del comprobante y el del recuadro de avisos, para que
 * la vista solo tenga que mostrarlos.
 */
public class NotaVenta {

    // Contador compartido por todas las notas (static = es de la clase, no de cada nota)
    private static int contador = 0;

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DecimalFormat MONEDA =
            new DecimalFormat("$#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));

    private String folio;
    private LocalDate fecha;
    private Vehiculo vehiculo;
    private List<LineaVenta> lineas;
    private List<ValeReembolso> vales;

    public NotaVenta(Vehiculo vehiculo) {
        this.folio = generarFolio();
        this.fecha = LocalDate.now();
        this.vehiculo = vehiculo;
        this.lineas = new ArrayList<LineaVenta>();
        this.vales = new ArrayList<ValeReembolso>();
    }

    /** Saca el siguiente folio: V-0001, V-0002... */
    private static String generarFolio() {
        contador++;
        return String.format("V-%04d", contador);
    }

    /** Redondea a 2 decimales para que los totales no salgan con 0.30000000004. */
    static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    /* ---------- Renglones y vales ---------- */

    /**
     * Agrega un renglón a la nota. Antes revisa que el producto le quede al
     * vehículo y que alcance la existencia, tomando en cuenta lo que ya está
     * en la nota (por ejemplo, si ya se agregaron 3 balatas y quedan 4).
     * Si algo falla se lanza la excepción y el renglón no se agrega.
     */
    public void agregarLinea(LineaVenta linea) {
        if (linea == null) {
            throw new DatoInvalidoException("La línea no puede ser nula");
        }
        Producto producto = linea.getProducto();
        double yaAgregado = cantidadEnNota(producto);
        producto.verificarVenta(vehiculo, yaAgregado + linea.getCantidad());
        lineas.add(linea);
    }

    /** Cuánto de este producto ya hay en la nota. */
    private double cantidadEnNota(Producto producto) {
        double total = 0;
        for (LineaVenta l : lineas) {
            if (l.getProducto().getCodigo().equals(producto.getCodigo())) {
                total = total + l.getCantidad();
            }
        }
        return total;
    }

    public void agregarVale(ValeReembolso vale) {
        if (vale != null) {
            vales.add(vale);
        }
    }

    /* ---------- Totales ---------- */

    public double getSubtotal() {
        double total = 0;
        for (LineaVenta l : lineas) {
            total = total + l.getSubtotal();
        }
        return redondear(total);
    }

    public double getCargoCasco() {
        double total = 0;
        for (LineaVenta l : lineas) {
            total = total + l.getCargoCasco();
        }
        return redondear(total);
    }

    public double getTotal() {
        return redondear(getSubtotal() + getCargoCasco());
    }

    public boolean estaVacia() {
        return lineas.isEmpty();
    }

    /* ---------- Textos para la vista ---------- */

    /** Texto del recuadro amarillo: garantías, casco y vales de esta nota. */
    public String generarAviso() {
        if (lineas.isEmpty()) {
            return "";
        }
        StringBuilder aviso = new StringBuilder();

        int piezasConGarantia = 0;
        boolean hayCascoAnulado = false;
        for (LineaVenta l : lineas) {
            if (l.getProducto().getMesesGarantia() > 0) {
                piezasConGarantia++;
            }
            if (l.esPiezaReconstruida() && !l.cobraCasco()) {
                hayCascoAnulado = true;
            }
        }

        if (piezasConGarantia > 0) {
            // Los meses salen de las constantes de cada clase, así si cambian aquí se actualiza solo
            aviso.append("Garantía: ").append(RefaccionNueva.MESES_GARANTIA)
                    .append(" meses en refacciones nuevas y ").append(PiezaReconstruida.MESES_GARANTIA)
                    .append(" meses en piezas reconstruidas. ");
        }
        if (getCargoCasco() > 0) {
            aviso.append("Cargo por casco de ").append(MONEDA.format(getCargoCasco()))
                    .append(", se reembolsa con el vale al devolver la pieza usada. ");
        }
        if (hayCascoAnulado) {
            aviso.append("Casco anulado: el cliente entregó su pieza usada. ");
        }
        return aviso.toString().trim();
    }

    /** Ticket completo de la venta, con precios, garantías, casco y vales. */
    public String generarComprobante() {
        String linea = "------------------------------------------------\n";
        StringBuilder sb = new StringBuilder();

        sb.append("================================================\n");
        sb.append("      REFACCIONARIA Y TALLER AUTOMOTRIZ\n");
        sb.append("           Punto de venta - Comprobante\n");
        sb.append("================================================\n");
        sb.append(String.format("Folio: %-12s Fecha: %s%n", folio, getFechaFormateada()));
        sb.append("Vehículo: ").append(vehiculo == null ? "sin capturar" : vehiculo.toString()).append("\n");
        sb.append(linea);
        sb.append(String.format("%-7s %-25s %10s%n", "CANT.", "DESCRIPCIÓN", "IMPORTE"));
        sb.append(linea);

        int valeActual = 0; // los vales se emitieron en el mismo orden que los renglones con casco cobrado
        for (LineaVenta l : lineas) {
            Producto p = l.getProducto();
            sb.append(String.format("%-7s %-25s %10s%n", l.getCantidadTexto(),
                    recortar(p.getNombre(), 25), MONEDA.format(l.getSubtotal())));
            sb.append("        ").append(MONEDA.format(l.getPrecioUnitario())).append(" c/u\n");

            if (p.getMesesGarantia() > 0) {
                sb.append("        Garantía: ").append(p.getMesesGarantia()).append(" meses\n");
            }
            if (l.esPiezaReconstruida()) {
                if (l.cobraCasco()) {
                    sb.append("        Cargo por casco: ").append(MONEDA.format(l.getCargoCasco())).append("\n");
                    if (valeActual < vales.size()) {
                        sb.append("        Vale de reembolso: ").append(vales.get(valeActual).getFolio()).append("\n");
                        valeActual++;
                    }
                } else {
                    sb.append("        Casco anulado (el cliente entregó su pieza)\n");
                }
            }
        }

        sb.append(linea);
        sb.append(String.format("%-32s %14s%n", "Subtotal productos", MONEDA.format(getSubtotal())));
        sb.append(String.format("%-32s %14s%n", "Cargo por casco", MONEDA.format(getCargoCasco())));
        sb.append(String.format("%-32s %14s%n", "TOTAL A PAGAR", MONEDA.format(getTotal())));
        sb.append(linea);

        if (!vales.isEmpty()) {
            sb.append("Vales de reembolso emitidos (se usan una sola vez):\n");
            for (ValeReembolso v : vales) {
                sb.append(String.format("  %-8s %10s  %s%n", v.getFolio(), MONEDA.format(v.getMonto()), v.getEstado()));
            }
            sb.append(linea);
        }

        sb.append("Conserve este comprobante para cualquier aclaración.\n");
        sb.append("================================================\n");
        sb.append("              ¡Gracias por su compra!\n");
        return sb.toString();
    }

    /** Corta un texto largo para que no se desacomode el ticket. */
    private String recortar(String texto, int maximo) {
        if (texto.length() <= maximo) {
            return texto;
        }
        return texto.substring(0, maximo - 3) + "...";
    }

    /* ---------- Getters y setters ---------- */

    public String getFolio() {
        return folio;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getFechaFormateada() {
        return fecha.format(FORMATO_FECHA);
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public void setVehiculo(Vehiculo vehiculo) {
        this.vehiculo = vehiculo;
    }

    public List<LineaVenta> getLineas() {
        return lineas;
    }

    public List<ValeReembolso> getVales() {
        return vales;
    }
}
