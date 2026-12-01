package vista;

import java.util.List;

/**
 * Contrato entre la vista y el controlador (segunda version: se agrega el vehiculo).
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

    interface EventosVista {
        void onMarcaSeleccionada(String marca);
        void onValidarVehiculo(String marca, String modelo, int anio);
        void onBuscar(String texto);
        void onAgregarProducto(String codigo);
    }

    void setEventos(EventosVista eventos);

    void setMarcas(List<String> marcas);
    void setModelos(List<String> modelos);
    /** false mientras la nota tenga productos: no se debe cambiar el vehiculo. */
    void setVehiculoEditable(boolean editable);

    void mostrarProductos(List<ProductoVista> productos);
    void mostrarMensaje(String titulo, String mensaje, TipoMensaje tipo);
    void mostrar();
}
