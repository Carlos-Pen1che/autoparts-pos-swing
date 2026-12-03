package controlador;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import modelo.Catalogo;
import modelo.Fluido;
import modelo.LineaVenta;
import modelo.NotaVenta;
import modelo.ObservadorCatalogo;
import modelo.PiezaReconstruida;
import modelo.Producto;
import modelo.ReglaNegocioException;
import modelo.SinExistenciaException;
import modelo.ValeReembolso;
import modelo.Vehiculo;
import persistencia.PersistenciaException;
import persistencia.Repositorio;
import vista.IVistaVentas;

/**
 * CONTROLADOR del punto de venta (persona 3 del reparto).
 *
 * Reemplaza a DemoVista: recibe lo que el usuario hace en la ventana, decide qué
 * hacer con el modelo y le manda a la vista el resultado ya listo para mostrarse.
 *
 * No usa Swing: para avisar al usuario siempre llama a los métodos de la vista.
 */
public class ControladorVentas implements IVistaVentas.EventosVista, ObservadorCatalogo {

    private static final DecimalFormat MONEDA =
            new DecimalFormat("$#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));

    private final IVistaVentas vista;
    private final Catalogo catalogo;
    private final Repositorio repositorio;

    /** Vales emitidos en la sesión, para poder canjearlos después (RF-10). */
    private final List<ValeReembolso> valesEmitidos = new ArrayList<ValeReembolso>();

    private Vehiculo vehiculo;
    private NotaVenta nota;
    private String filtro = "";

    public ControladorVentas(IVistaVentas vista, Catalogo catalogo, Repositorio repositorio) {
        if (vista == null || catalogo == null || repositorio == null) {
            throw new IllegalArgumentException("El controlador necesita la vista, el catálogo y el repositorio.");
        }
        this.vista = vista;
        this.catalogo = catalogo;
        this.repositorio = repositorio;
        // Patrón Observer: el catálogo nos avisa cuando cambia una existencia.
        this.catalogo.agregarObservador(this);
    }

    /** Observer: el catálogo cambió (se descontó stock), así que se redibujan las tarjetas. */
    @Override
    public void catalogoActualizado() {
        refrescarProductos();
    }

    /** Llena combos y tarjetas, abre la primera nota y muestra la ventana. */
    public void iniciar() {
        vista.setEventos(this);
        vehiculo = new Vehiculo(catalogo.getMarcas().get(0), catalogo.getModelos(catalogo.getMarcas().get(0)).get(0), 2018);
        vista.setMarcas(catalogo.getMarcas());
        vista.setModelos(catalogo.getModelos(vehiculo.getMarca()));
        abrirNota();
        refrescarTodo();
        vista.mostrar();
    }

    /* ====================================================================== */
    /*  1. El usuario elige una marca                                         */
    /* ====================================================================== */

    @Override
    public void onMarcaSeleccionada(String marca) {
        if (marca == null) {
            return;
        }
        vista.setModelos(catalogo.getModelos(marca));
    }

    /* ====================================================================== */
    /*  2. El usuario valida el vehículo (RF-01 y RF-02)                      */
    /* ====================================================================== */

    @Override
    public void onValidarVehiculo(String marca, String modelo, int anio) {
        if (!nota.estaVacia()) {
            vista.mostrarMensaje("Vehículo", "La nota ya tiene productos.\n"
                    + "Confirma o cancela la nota antes de cambiar el vehículo.",
                    IVistaVentas.TipoMensaje.ADVERTENCIA);
            return;
        }
        if (marca == null || modelo == null || modelo.trim().isEmpty()) {
            vista.mostrarMensaje("Vehículo", "Selecciona la marca y el modelo del vehículo.",
                    IVistaVentas.TipoMensaje.ADVERTENCIA);
            return;
        }

        // Si el vehículo no es válido (marca vacía, año imposible...) el modelo lanza
        // DatoInvalidoException; se muestra el mensaje y se conserva el vehículo anterior.
        try {
            vehiculo = new Vehiculo(marca, modelo, anio);
        } catch (ReglaNegocioException ex) {
            vista.mostrarMensaje("Vehículo", ex.getMessage(), IVistaVentas.TipoMensaje.ERROR);
            return;
        }
        nota.setVehiculo(vehiculo);
        refrescarTodo();

        int compatibles = 0;
        for (Producto p : catalogo.getProductos()) {
            if (p.esCompatible(vehiculo)) {
                compatibles++;
            }
        }
        vista.mostrarMensaje("Vehículo validado",
                "Vehículo de la nota: " + vehiculo.toString()
                        + "\n\nProductos compatibles en el catálogo: " + compatibles
                        + "\nLos demás aparecen como \"No compatible\" y no se pueden agregar.",
                IVistaVentas.TipoMensaje.INFO);
    }

    /* ====================================================================== */
    /*  3. El usuario busca un producto (RF-11)                                */
    /* ====================================================================== */

    @Override
    public void onBuscar(String texto) {
        filtro = texto == null ? "" : texto.trim();
        refrescarProductos();
    }

    /* ====================================================================== */
    /*  4. El usuario agrega un producto (RF-02, 03, 05, 06 y 07)             */
    /* ====================================================================== */

    @Override
    public void onAgregarProducto(String codigo) {
        Producto p = catalogo.buscarPorCodigo(codigo);
        if (p == null) {
            vista.mostrarMensaje("Producto", "No existe un producto con el código " + codigo + ".",
                    IVistaVentas.TipoMensaje.ERROR);
            return;
        }

        // RF-02: compatibilidad antes de pedir cualquier otro dato.
        try {
            p.verificarVenta(vehiculo, 0);
        } catch (ReglaNegocioException ex) {
            vista.mostrarMensaje("Producto incompatible", ex.getMessage(), IVistaVentas.TipoMensaje.ERROR);
            return;
        }

        // RF-07: los fluidos se venden por litro o por galón de 5 L.
        double cantidad = 1;
        if (p instanceof Fluido) {
            Fluido f = (Fluido) p;
            Double pedida = vista.pedirCantidadFluido(p.getNombre(), f.isPorLitro());
            if (pedida == null) {
                return;
            }
            cantidad = pedida;
        }

        // RF-05 / RF-06: si es reconstruida, ¿el cliente entrega su pieza usada?
        Boolean entregaCasco = null;
        if (p instanceof PiezaReconstruida) {
            double cargo = p.getCargoCasco();
            entregaCasco = vista.pedirCascoEntregado(p.getNombre(), MONEDA.format(cargo));
            if (entregaCasco == null) {
                return; // el cajero canceló
            }
        }

        // RF-02 y RF-03: la nota vuelve a verificar compatibilidad y existencia
        // (sumando lo que ya lleva de este producto) y lanza la excepción si falla.
        LineaVenta linea;
        try {
            linea = new LineaVenta(p, cantidad, entregaCasco);
            nota.agregarLinea(linea);
        } catch (ReglaNegocioException ex) {
            String titulo = ex instanceof SinExistenciaException ? "Sin existencia" : "Producto incompatible";
            vista.mostrarMensaje(titulo, ex.getMessage(), IVistaVentas.TipoMensaje.ERROR);
            return;
        }

        // RF-05: si se cobró el casco, se emite el vale de reembolso.
        if (linea.cobraCasco()) {
            ValeReembolso vale = new ValeReembolso(linea.getCargoCasco());
            nota.agregarVale(vale);
            valesEmitidos.add(vale);
        }

        vista.setVehiculoEditable(false);
        refrescarTodo();
    }

    /* ====================================================================== */
    /*  5. El usuario confirma la venta (RF-08, RF-09 y RF-14)                */
    /* ====================================================================== */

    @Override
    public void onConfirmarVenta() {
        if (nota.estaVacia()) {
            vista.mostrarMensaje("Venta", "La nota no tiene productos.\nAgrega al menos uno antes de confirmar.",
                    IVistaVentas.TipoMensaje.ADVERTENCIA);
            return;
        }

        // Se revisa todo antes de descontar, para no dejar el almacén a medias.
        try {
            for (LineaVenta l : nota.getLineas()) {
                l.getProducto().verificarVenta(vehiculo, cantidadEnNota(l.getProducto()));
            }
        } catch (ReglaNegocioException ex) {
            vista.mostrarMensaje("Sin existencia",
                    ex.getMessage() + "\nLa venta no se confirmó.", IVistaVentas.TipoMensaje.ERROR);
            refrescarProductos();
            return;
        }

        // RF-09: se descuenta por el catálogo, que avisa a sus observadores.
        for (LineaVenta l : nota.getLineas()) {
            catalogo.descontarStock(l.getProducto().getCodigo(), l.getCantidad());
        }

        String comprobante = nota.generarComprobante();
        String folioCerrado = nota.getFolio();
        String bajos = textoExistenciasBajas();

        // Persistencia: se guarda el catálogo con las nuevas existencias y el comprobante.
        try {
            repositorio.guardarCatalogo(catalogo.getProductos());
            repositorio.guardarComprobante(folioCerrado, comprobante);
        } catch (PersistenciaException ex) {
            vista.mostrarMensaje("Archivos", "La venta se registró, pero no se pudo guardar en el archivo.\n"
                    + ex.getMessage(), IVistaVentas.TipoMensaje.ADVERTENCIA);
        }

        vista.mostrarComprobante(comprobante);

        // RF-14: aviso de existencias bajas después de descontar.
        if (!bajos.isEmpty()) {
            vista.mostrarMensaje("Existencias bajas",
                    "Después de la venta " + folioCerrado + " estos productos quedaron por debajo de su mínimo:\n\n" + bajos,
                    IVistaVentas.TipoMensaje.ADVERTENCIA);
        }

        abrirNota();
        refrescarTodo();
    }

    /* ====================================================================== */
    /*  6. El usuario cancela la nota (RF-13)                                 */
    /* ====================================================================== */

    @Override
    public void onCancelarNota() {
        if (!nota.estaVacia()) {
            boolean seguro = vista.confirmar("Cancelar nota",
                    "¿Seguro que deseas cancelar la nota " + nota.getFolio() + "?\n"
                            + "Los productos se quitan y las existencias NO cambian (RF-13).");
            if (!seguro) {
                return;
            }
        }
        abrirNota();
        refrescarTodo();
        vista.mostrarMensaje("Nota cancelada", "Se descartó la nota. Las existencias quedaron intactas.",
                IVistaVentas.TipoMensaje.INFO);
    }

    /* ====================================================================== */
    /*  7. El usuario canjea un vale (RF-10)                                  */
    /* ====================================================================== */

    @Override
    public void onCanjearVale() {
        String folio = vista.pedirFolioVale();
        if (folio == null) {
            return;
        }

        ValeReembolso vale = buscarVale(folio);
        if (vale == null) {
            vista.mostrarMensaje("Vale no encontrado",
                    "No existe un vale con el folio " + folio + ".", IVistaVentas.TipoMensaje.ERROR);
            return;
        }
        if (!vale.canjear()) {
            vista.mostrarMensaje("Vale ya canjeado",
                    "El vale " + vale.getFolio() + " ya fue canjeado.\nCada vale se usa una sola vez (RF-10).",
                    IVistaVentas.TipoMensaje.ADVERTENCIA);
            return;
        }

        refrescarResumen();
        vista.mostrarMensaje("Vale canjeado",
                "Se registró el reembolso de " + MONEDA.format(vale.getMonto())
                        + " por el vale " + vale.getFolio() + ".\nEl vale quedó marcado como canjeado.",
                IVistaVentas.TipoMensaje.INFO);
    }

    /* ====================================================================== */
    /*  Refresco de la pantalla                                               */
    /* ====================================================================== */

    private void abrirNota() {
        nota = new NotaVenta(vehiculo);
        vista.setVehiculoEditable(true);
    }

    private void refrescarTodo() {
        refrescarProductos();
        refrescarResumen();
    }

    private void refrescarProductos() {
        List<IVistaVentas.ProductoVista> tarjetas = new ArrayList<IVistaVentas.ProductoVista>();
        for (Producto p : catalogo.buscar(filtro)) {
            tarjetas.add(tarjetaDe(p));
        }
        vista.mostrarProductos(tarjetas);
    }

    private void refrescarResumen() {
        List<IVistaVentas.FilaResumen> filas = new ArrayList<IVistaVentas.FilaResumen>();
        for (LineaVenta l : nota.getLineas()) {
            filas.add(new IVistaVentas.FilaResumen(l.getProducto().getNombre(), l.getPrecioUnitario(),
                    l.getCantidadTexto(), l.getSubtotal()));
        }

        String textoVehiculo = nota.getVehiculo() == null ? "sin capturar" : nota.getVehiculo().toString();

        vista.mostrarResumen(new IVistaVentas.DatosResumen(
                nota.getFolio(), nota.getFechaFormateada(), textoVehiculo, filas,
                nota.getSubtotal(), nota.getCargoCasco(), nota.getTotal(), nota.generarAviso()));
    }

    /* ====================================================================== */
    /*  Modelo -> objetos de la vista                                         */
    /* ====================================================================== */

    private IVistaVentas.ProductoVista tarjetaDe(Producto p) {
        return new IVistaVentas.ProductoVista(
                p.getCodigo(), p.getNombre(), tipoDe(p), p.getPrecio(),
                p.getExistenciaTexto(), p.tieneStockBajo(), estadoDe(p), p.getIcono());
    }

    private static IVistaVentas.TipoProducto tipoDe(Producto p) {
        if (p instanceof Fluido) {
            return IVistaVentas.TipoProducto.FLUIDO;
        }
        if (p instanceof PiezaReconstruida) {
            return IVistaVentas.TipoProducto.RECONSTRUIDA;
        }
        return IVistaVentas.TipoProducto.NUEVA;
    }

    private IVistaVentas.EstadoProducto estadoDe(Producto p) {
        if (p.getStock() <= 0) {
            return IVistaVentas.EstadoProducto.SIN_EXISTENCIA;
        }
        if (p instanceof Fluido) {
            return IVistaVentas.EstadoProducto.UNIVERSAL;
        }
        return p.esCompatible(vehiculo)
                ? IVistaVentas.EstadoProducto.COMPATIBLE
                : IVistaVentas.EstadoProducto.NO_COMPATIBLE;
    }

    private String textoExistenciasBajas() {
        StringBuilder sb = new StringBuilder();
        for (Producto p : catalogo.getProductos()) {
            if (p.tieneStockBajo()) {
                sb.append("· ").append(p.getNombre()).append(": quedan ").append(p.getExistenciaTexto()).append('\n');
            }
        }
        return sb.toString().trim();
    }

    /** Total que lleva la nota de un producto (puede estar en más de un renglón). */
    private double cantidadEnNota(Producto producto) {
        double total = 0;
        for (LineaVenta l : nota.getLineas()) {
            if (l.getProducto().getCodigo().equals(producto.getCodigo())) {
                total += l.getCantidad();
            }
        }
        return total;
    }

    private ValeReembolso buscarVale(String folio) {
        String buscado = folio.trim();
        for (ValeReembolso v : valesEmitidos) {
            if (v.getFolio().equalsIgnoreCase(buscado)) {
                return v;
            }
        }
        return null;
    }
}
