package vista;

import java.util.List;

/**
 * Contrato entre la vista y el controlador (tercera version: se agrega el resumen de la venta).
 * La vista solo avisa lo que hace el usuario, el controlador decide.
 */
public interface IVistaVentas {

    enum TipoProducto { NUEVA, RECONSTRUIDA, FLUIDO }

    enum EstadoProducto { COMPATIBLE, NO_COMPATIBLE, UNIVERSAL, SIN_EXISTENCIA }

    enum TipoMensaje { INFO, ADVERTENCIA, ERROR }

    /** Producto tal como se dibuja en una tarjeta. */
    final class ProductoVista {
        private final String codigo, nombre, existencia;
        private final TipoProducto tipo;
        private final EstadoProducto estado;
        private final double precio;

        public ProductoVista(String codigo, String nombre, TipoProducto tipo, double precio,
                String existencia, EstadoProducto estado) {
            this.codigo = codigo; this.nombre = nombre; this.tipo = tipo; this.precio = precio;
            this.existencia = existencia; this.estado = estado;
        }
        public String getCodigo() { return codigo; }
        public String getNombre() { return nombre; }
        public TipoProducto getTipo() { return tipo; }
        public double getPrecio() { return precio; }
        public String getExistencia() { return existencia; }
        public EstadoProducto getEstado() { return estado; }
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

    interface EventosVista {
        void onMarcaSeleccionada(String marca);
        void onValidarVehiculo(String marca, String modelo, int anio);
        void onBuscar(String texto);
        void onAgregarProducto(String codigo);
        void onConfirmarVenta();
        void onCancelarNota();
    }

    void setEventos(EventosVista eventos);

    void setMarcas(List<String> marcas);
    void setModelos(List<String> modelos);
    /** false mientras la nota tenga productos: no se debe cambiar el vehiculo. */
    void setVehiculoEditable(boolean editable);

    void mostrarProductos(List<ProductoVista> productos);
    void mostrarResumen(DatosResumen datos);
    void mostrarMensaje(String titulo, String mensaje, TipoMensaje tipo);
    void mostrar();
}
