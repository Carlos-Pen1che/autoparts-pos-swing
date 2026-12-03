package modelo;

/**
 * Excepción base para todos los errores de las reglas del negocio
 * (pieza que no le queda al carro, sin existencia, datos inválidos...).
 *
 * Todas las excepciones del proyecto heredan de esta, así el controlador
 * puede atraparlas todas juntas con un solo catch (ReglaNegocioException e).
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
