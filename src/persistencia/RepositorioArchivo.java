package persistencia;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;

import modelo.Producto;

/**
 * Guarda los datos en archivos dentro de la carpeta "datos":
 *   - datos/catalogo.dat   -> los productos (serializados)
 *   - datos/comprobantes/   -> un .txt por cada venta
 *
 * Usa el patrón Decorator de java.io: cada flujo "envuelve" al anterior y le
 * agrega algo. Por ejemplo:
 *   FileOutputStream  (escribe bytes en el archivo)
 *   -> BufferedOutputStream (agrega un búfer para que sea más rápido)
 *   -> ObjectOutputStream   (agrega la capacidad de escribir objetos completos)
 */
public class RepositorioArchivo implements Repositorio {

    private static final String CARPETA = "datos";
    private static final String ARCHIVO_CATALOGO = CARPETA + File.separator + "catalogo.dat";
    private static final String CARPETA_COMPROBANTES = CARPETA + File.separator + "comprobantes";

    @Override
    public void guardarCatalogo(List<Producto> productos) throws PersistenciaException {
        new File(CARPETA).mkdirs();
        ObjectOutputStream salida = null;
        try {
            salida = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(ARCHIVO_CATALOGO)));
            salida.writeObject(productos);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar el catálogo", e);
        } finally {
            // finally se ejecuta siempre: aquí cerramos el archivo pase lo que pase
            cerrar(salida);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Producto> cargarCatalogo() throws PersistenciaException {
        File archivo = new File(ARCHIVO_CATALOGO);
        if (!archivo.exists()) {
            return null; // primera vez: todavía no hay nada guardado
        }
        ObjectInputStream entrada = null;
        try {
            entrada = new ObjectInputStream(new BufferedInputStream(new FileInputStream(archivo)));
            return (List<Producto>) entrada.readObject();
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer el catálogo", e);
        } catch (ClassNotFoundException e) {
            throw new PersistenciaException("El archivo del catálogo está dañado", e);
        } finally {
            cerrar(entrada);
        }
    }

    @Override
    public void guardarComprobante(String folio, String texto) throws PersistenciaException {
        new File(CARPETA_COMPROBANTES).mkdirs();
        String nombreArchivo = CARPETA_COMPROBANTES + File.separator + folio + ".txt";
        BufferedWriter escritor = null;
        try {
            escritor = new BufferedWriter(new FileWriter(nombreArchivo));
            escritor.write(texto);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar el comprobante " + folio, e);
        } finally {
            cerrar(escritor);
        }
    }

    /** Cierra un archivo sin que truene el programa si falla al cerrar. */
    private void cerrar(java.io.Closeable archivo) {
        if (archivo != null) {
            try {
                archivo.close();
            } catch (IOException e) {
                System.out.println("Aviso: no se pudo cerrar un archivo");
            }
        }
    }
}
