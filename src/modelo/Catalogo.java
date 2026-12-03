package modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Catálogo de la refaccionaria: guarda todos los productos y permite buscarlos.
 * Al crearse se llena con productos de ejemplo.
 *
 * También es el "sujeto" del patrón Observer: cuando cambia la existencia
 * de un producto, les avisa a sus observadores.
 */
public class Catalogo {

    private List<Producto> productos;
    private List<ObservadorCatalogo> observadores = new ArrayList<ObservadorCatalogo>();

    /** Catálogo nuevo con los productos de ejemplo. */
    public Catalogo() {
        productos = new ArrayList<Producto>();
        cargarProductosDeEjemplo();
    }

    /** Catálogo con productos que ya existían (por ejemplo, los que se cargaron de un archivo). */
    public Catalogo(List<Producto> productosGuardados) {
        productos = productosGuardados;
    }

    /* ---------- Patrón Observer ---------- */

    public void agregarObservador(ObservadorCatalogo observador) {
        observadores.add(observador);
    }

    /** Les avisa a todos los observadores que algo cambió. */
    private void notificarCambio() {
        for (ObservadorCatalogo o : observadores) {
            o.catalogoActualizado();
        }
    }

    /** Descuenta existencia de un producto y avisa a los observadores. */
    public void descontarStock(String codigo, double cantidad) {
        Producto p = buscarPorCodigo(codigo);
        if (p == null) {
            throw new DatoInvalidoException("No existe el producto " + codigo);
        }
        p.descontarStock(cantidad);
        notificarCambio();
    }

    /** Agrega existencia a un producto (llegó mercancía) y avisa a los observadores. */
    public void agregarStock(String codigo, double cantidad) {
        Producto p = buscarPorCodigo(codigo);
        if (p == null) {
            throw new DatoInvalidoException("No existe el producto " + codigo);
        }
        p.agregarStock(cantidad);
        notificarCambio();
    }

    /** Devuelve todos los productos. */
    public List<Producto> getProductos() {
        return productos;
    }

    /** Busca un producto por su código exacto. Si no existe regresa null. */
    public Producto buscarPorCodigo(String codigo) {
        for (Producto p : productos) {
            if (p.getCodigo().equalsIgnoreCase(codigo)) {
                return p;
            }
        }
        return null;
    }

    /** Busca los productos cuyo código o nombre contengan el texto. */
    public List<Producto> buscar(String texto) {
        List<Producto> resultado = new ArrayList<Producto>();
        String buscado = texto.toLowerCase();
        for (Producto p : productos) {
            if (p.getNombre().toLowerCase().contains(buscado)
                    || p.getCodigo().toLowerCase().contains(buscado)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    /** Lista de marcas sin repetir, sacada de los vehículos compatibles. */
    public List<String> getMarcas() {
        List<String> marcas = new ArrayList<String>();
        for (Producto p : productos) {
            for (Vehiculo v : p.getCompatibles()) {
                if (!marcas.contains(v.getMarca())) {
                    marcas.add(v.getMarca());
                }
            }
        }
        return marcas;
    }

    /** Lista de modelos de una marca, sin repetir. */
    public List<String> getModelos(String marca) {
        List<String> modelos = new ArrayList<String>();
        for (Producto p : productos) {
            for (Vehiculo v : p.getCompatibles()) {
                if (v.getMarca().equalsIgnoreCase(marca) && !modelos.contains(v.getModelo())) {
                    modelos.add(v.getModelo());
                }
            }
        }
        return modelos;
    }

    /** Agrega un producto nuevo al catálogo. */
    public void agregarProducto(Producto producto) {
        productos.add(producto);
    }

    /** Productos de ejemplo (los mismos que usa DemoVista). */
    private void cargarProductosDeEjemplo() {
        // ----- Refacciones nuevas -----
        Producto balatas = new RefaccionNueva("N-001", "Balatas delanteras cerámicas", 450, 14, 5, "DISCO_BALATA");
        balatas.agregarCompatible("Nissan", "Versa", 2012, 2022);
        balatas.agregarCompatible("Nissan", "March", 2012, 2020);
        balatas.agregarCompatible("Chevrolet", "Aveo", 2010, 2023);
        agregarProducto(balatas);

        Producto filtro = new RefaccionNueva("N-002", "Filtro de aceite", 120, 32, 10, "FILTRO");
        filtro.agregarCompatible("Nissan", "Versa", 2012, 2023);
        filtro.agregarCompatible("Nissan", "Sentra", 2010, 2023);
        filtro.agregarCompatible("Toyota", "Corolla", 2010, 2022);
        agregarProducto(filtro);

        Producto bujias = new RefaccionNueva("N-003", "Bujías de iridio (juego de 4)", 380, 18, 5, "BUJIA");
        bujias.agregarCompatible("Nissan", "Versa", 2015, 2023);
        bujias.agregarCompatible("Volkswagen", "Jetta", 2011, 2018);
        bujias.agregarCompatible("Volkswagen", "Vento", 2014, 2022);
        agregarProducto(bujias);

        Producto amortiguador = new RefaccionNueva("N-004", "Amortiguador delantero", 890, 6, 8, "AMORTIGUADOR");
        amortiguador.agregarCompatible("Nissan", "Versa", 2012, 2019);
        amortiguador.agregarCompatible("Chevrolet", "Spark", 2016, 2022);
        agregarProducto(amortiguador);

        Producto banda = new RefaccionNueva("N-005", "Banda de distribución", 350, 9, 3, "BANDA");
        banda.agregarCompatible("Volkswagen", "Jetta", 2011, 2018);
        banda.agregarCompatible("Chevrolet", "Aveo", 2010, 2017);
        agregarProducto(banda);

        Producto bomba = new RefaccionNueva("N-006", "Bomba de agua", 620, 4, 5, "ENGRANE");
        bomba.agregarCompatible("Nissan", "Versa", 2012, 2023);
        bomba.agregarCompatible("Nissan", "March", 2012, 2020);
        agregarProducto(bomba);

        Producto disco = new RefaccionNueva("N-007", "Disco de freno ventilado", 540, 0, 2, "DISCO");
        disco.agregarCompatible("Nissan", "Versa", 2012, 2023);
        disco.agregarCompatible("Toyota", "Corolla", 2014, 2022);
        agregarProducto(disco);

        // ----- Piezas reconstruidas -----
        Producto alternador = new PiezaReconstruida("R-001", "Alternador reconstruido", 1800, 5, 6, "ENGRANE", 500);
        alternador.agregarCompatible("Nissan", "Versa", 2012, 2023);
        alternador.agregarCompatible("Toyota", "Corolla", 2009, 2019);
        agregarProducto(alternador);

        Producto bateria = new PiezaReconstruida("R-002", "Batería reconstruida", 1400, 7, 3, "BATERIA", 300);
        bateria.agregarCompatible("Nissan", "Versa", 2012, 2023);
        bateria.agregarCompatible("Nissan", "March", 2012, 2020);
        bateria.agregarCompatible("Chevrolet", "Aveo", 2010, 2023);
        agregarProducto(bateria);

        // ----- Fluidos (le quedan a cualquier carro) -----
        agregarProducto(new Fluido("F-001", "Aceite 5W-30 (por litro)", 60, 120, 20, "BOTE_AMARILLO", true));
        agregarProducto(new Fluido("F-002", "Aceite 5W-30 (galón de 5 L)", 270, 12, 4, "BOTE_AMARILLO", false));
        agregarProducto(new Fluido("F-003", "Anticongelante (galón de 5 L)", 240, 10, 3, "BOTE_VERDE", false));
    }
}
