package persistencia;

import java.util.List;

import modelo.Producto;

/**
 * Contrato para guardar y cargar los datos del sistema.
 * El resto del programa usa esta interfaz y no le importa si se guarda en
 * un archivo, en una base de datos o en otro lado.
 */
public interface Repositorio {

    /** Guarda todos los productos con su existencia actual. */
    void guardarCatalogo(List<Producto> productos) throws PersistenciaException;

    /** Carga los productos guardados. Regresa null si todavía no hay nada guardado. */
    List<Producto> cargarCatalogo() throws PersistenciaException;

    /** Guarda el texto de un comprobante de venta. */
    void guardarComprobante(String folio, String texto) throws PersistenciaException;
}
