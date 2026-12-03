package modelo;

/**
 * Patrón Observer: quien quiera enterarse de que el catálogo cambió
 * (por ejemplo, el controlador para redibujar las tarjetas) implementa esta interfaz.
 *
 * El catálogo NO conoce la ventana: solo sabe que tiene una lista de
 * observadores a los que les avisa.
 */
public interface ObservadorCatalogo {

    void catalogoActualizado();
}
