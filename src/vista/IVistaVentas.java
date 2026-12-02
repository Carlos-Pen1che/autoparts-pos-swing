package vista;

import java.util.List;

/**
 * CONTRATO ENTRE LA VISTA Y EL CONTROLADOR.
 *
 * El equipo de la vista implementa esta interfaz (VistaPOS).
 * El equipo del código (controlador) SOLO conoce esta interfaz, nunca los
 * componentes Swing. Si hay que cambiar algo aquí, avisen a los dos equipos.
 *
 * Todo lo que está dentro (enums, clases de datos y EventosVista) es parte del contrato.
 */
public interface IVistaVentas {

    /* ---------------- Tipos y objetos de datos (solo para mostrar) ---------------- */

    enum TipoProducto { NUEVA, RECONSTRUIDA, FLUIDO }          // define la pestaña

    enum EstadoProducto { COMPATIBLE, NO_COMPATIBLE, UNIVERSAL, SIN_EXISTENCIA }

    enum TipoMensaje { INFO, ADVERTENCIA, ERROR }

    /** Producto tal como se dibuja en una tarjeta. El controlador decide el estado. */
    final class ProductoVista {
        private final String codigo, nombre, existencia, icono;
        private final TipoProducto tipo;
        private final EstadoProducto estado;
        private final double precio;
        private final boolean stockBajo;

        /**
         * @param existencia texto ya formateado: "14", "120 L", "6 galones"
         * @param icono      DISCO, DISCO_BALATA, FILTRO, BUJIA, AMORTIGUADOR, BANDA, ENGRANE,
         *                   BATERIA, BOTE_AMARILLO, BOTE_ROJO o BOTE_VERDE
         */
        public ProductoVista(String codigo, String nombre, TipoProducto tipo, double precio,
                String existencia, boolean stockBajo, EstadoProducto estado, String icono) {
            this.codigo = codigo; this.nombre = nombre; this.tipo = tipo; this.precio = precio;
            this.existencia = existencia; this.stockBajo = stockBajo; this.estado = estado;
            this.icono = icono;
        }
        public String getCodigo() { return codigo; }
        public String getNombre() { return nombre; }
        public TipoProducto getTipo() { return tipo; }
        public double getPrecio() { return precio; }
        public String getExistencia() { return existencia; }
        public boolean isStockBajo() { return stockBajo; }
        public EstadoProducto getEstado() { return estado; }
        public String getIcono() { return icono; }
    }

    /** Una fila de la tabla "Resumen de la venta". */
    final class FilaResumen {
        private final String producto, cantidad;
        private final double precio, subtotal;

        /** @param cantidad texto ya formateado: "1", "2.5 L", "2 gal." */
        public FilaResumen(String producto, double precio, String cantidad, double subtotal) {
            this.producto = producto; this.precio = precio;
            this.cantidad = cantidad; this.subtotal = subtotal;
        }
        public String getProducto() { return producto; }
        public double getPrecio() { return precio; }
        public String getCantidad() { return cantidad; }
        public double getSubtotal() { return subtotal; }
    }

    /** Todo lo que muestra el panel derecho. */
    final class DatosResumen {
        private final String folio, fecha, vehiculo, aviso;
        private final List<FilaResumen> filas;
        private final double subtotal, cargoCasco, total;

        /** @param aviso texto plano para el recuadro amarillo (casco, vale, garantía); null o "" si no hay */
        public DatosResumen(String folio, String fecha, String vehiculo, List<FilaResumen> filas,
                double subtotal, double cargoCasco, double total, String aviso) {
            this.folio = folio; this.fecha = fecha; this.vehiculo = vehiculo; this.filas = filas;
            this.subtotal = subtotal; this.cargoCasco = cargoCasco; this.total = total;
            this.aviso = aviso;
        }
        public String getFolio() { return folio; }
        public String getFecha() { return fecha; }
        public String getVehiculo() { return vehiculo; }
        public List<FilaResumen> getFilas() { return filas; }
        public double getSubtotal() { return subtotal; }
        public double getCargoCasco() { return cargoCasco; }
        public double getTotal() { return total; }
        public String getAviso() { return aviso; }
    }

    /* ---------------- Eventos: la vista avisa, el controlador decide ---------------- */

    interface EventosVista {
        void onMarcaSeleccionada(String marca);                          // llenar modelos de esa marca
        void onValidarVehiculo(String marca, String modelo, int anio);  // RF-01 / RF-02
        void onBuscar(String texto);                                     // RF-11
        void onAgregarProducto(String codigo);
        void onConfirmarVenta();
        void onCancelarNota();
        void onCanjearVale();
    }

    /* ---------------- Lo que el controlador le puede pedir a la vista ---------------- */

    void setEventos(EventosVista eventos);

    void setMarcas(List<String> marcas);
    void setModelos(List<String> modelos);
    /** false mientras la nota tenga productos: no se debe cambiar el vehículo. */
    void setVehiculoEditable(boolean editable);

    void mostrarProductos(List<ProductoVista> productos);
    void mostrarResumen(DatosResumen datos);

    void mostrarMensaje(String titulo, String mensaje, TipoMensaje tipo);
    /** Muestra el comprobante (texto monoespaciado) en una ventana. */
    void mostrarComprobante(String texto);

    /** Pregunta si el cliente entrega el casco. true = sí, false = no, null = canceló. */
    Boolean pedirCascoEntregado(String nombrePieza, String cargoFormateado);
    /** Pide la cantidad de un fluido. null si canceló. */
    Double pedirCantidadFluido(String nombreFluido, boolean porLitro);
    /** Pide el folio del vale a canjear. null si canceló. */
    String pedirFolioVale();
    /** Pregunta Sí/No. */
    boolean confirmar(String titulo, String mensaje);

    void mostrar();
}
