package controlador;

import javax.swing.SwingUtilities;

import java.util.List;

import modelo.Catalogo;
import modelo.Producto;
import persistencia.PersistenciaException;
import persistencia.Repositorio;
import persistencia.RepositorioArchivo;
import vista.IVistaVentas;
import vista.VistaPOS;

/**
 * Punto de entrada del sistema completo.
 *
 * Arma las capas —vista (VistaPOS), modelo (Catalogo), persistencia (RepositorioArchivo)
 * y controlador (ControladorVentas)— y abre la ventana.
 *
 * En NetBeans: clic derecho en este archivo > Run File.
 * Desde consola:  java controlador.Main
 */
public class Main {

    public static void main(String[] args) {
        VistaPOS.aplicarEstilo();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                IVistaVentas vista = new VistaPOS();
                Repositorio repositorio = new RepositorioArchivo();

                // Al iniciar se carga el catálogo guardado; si no hay (o falla), se usa el de ejemplo.
                Catalogo catalogo;
                try {
                    List<Producto> guardados = repositorio.cargarCatalogo();
                    catalogo = guardados == null ? new Catalogo() : new Catalogo(guardados);
                } catch (PersistenciaException e) {
                    System.out.println("No se pudo leer el catálogo guardado: " + e.getMessage());
                    catalogo = new Catalogo();
                }

                ControladorVentas controlador = new ControladorVentas(vista, catalogo, repositorio);
                controlador.iniciar();
            }
        });
    }
}
