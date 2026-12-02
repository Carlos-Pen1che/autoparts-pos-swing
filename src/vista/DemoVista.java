package vista;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.SwingUtilities;
import vista.IVistaVentas.*;

/**
 * DEMO: controlador FALSO para probar la vista sola (datos inventados, sin reglas reales).
 * El equipo de código lo reemplaza por su controlador verdadero y este archivo se puede borrar.
 *
 * Así se conecta una vista con un controlador:
 *     IVistaVentas vista = new VistaPOS();
 *     vista.setEventos(miControlador);   // miControlador implementa EventosVista
 *     vista.mostrar();
 */
public class DemoVista implements EventosVista {

    private final IVistaVentas vista;
    private final List<ProductoVista> catalogo = new ArrayList<ProductoVista>();
    private final List<FilaResumen> filas = new ArrayList<FilaResumen>();
    private double subtotal = 0;

    public DemoVista(IVistaVentas vista) {
        this.vista = vista;
        TipoProducto N = TipoProducto.NUEVA, R = TipoProducto.RECONSTRUIDA, F = TipoProducto.FLUIDO;
        EstadoProducto OK = EstadoProducto.COMPATIBLE, NO = EstadoProducto.NO_COMPATIBLE,
                UNI = EstadoProducto.UNIVERSAL, SIN = EstadoProducto.SIN_EXISTENCIA;
        catalogo.add(new ProductoVista("N-001", "Balatas delanteras cerámicas", N, 450, "14", false, OK, "DISCO_BALATA"));
        catalogo.add(new ProductoVista("N-002", "Filtro de aceite", N, 120, "32", false, OK, "FILTRO"));
        catalogo.add(new ProductoVista("N-003", "Bujías de iridio (juego de 4)", N, 380, "18", false, OK, "BUJIA"));
        catalogo.add(new ProductoVista("N-004", "Amortiguador delantero", N, 890, "6", true, OK, "AMORTIGUADOR"));
        catalogo.add(new ProductoVista("N-005", "Banda de distribución", N, 350, "9", false, NO, "BANDA"));
        catalogo.add(new ProductoVista("N-006", "Bomba de agua", N, 620, "4", true, OK, "ENGRANE"));
        catalogo.add(new ProductoVista("N-007", "Disco de freno ventilado", N, 540, "0", false, SIN, "DISCO"));
        catalogo.add(new ProductoVista("R-001", "Alternador reconstruido", R, 1800, "5", true, OK, "ENGRANE"));
        catalogo.add(new ProductoVista("R-002", "Batería reconstruida", R, 1400, "7", false, OK, "BATERIA"));
        catalogo.add(new ProductoVista("F-001", "Aceite 5W-30 (por litro)", F, 60, "120 L", false, UNI, "BOTE_AMARILLO"));
        catalogo.add(new ProductoVista("F-002", "Aceite 5W-30 (galón de 5 L)", F, 270, "12 galones", false, UNI, "BOTE_AMARILLO"));
        catalogo.add(new ProductoVista("F-003", "Anticongelante (galón de 5 L)", F, 240, "10 galones", false, UNI, "BOTE_VERDE"));
    }

    public void iniciar() {
        vista.setEventos(this);
        vista.setMarcas(Arrays.asList("Nissan", "Chevrolet", "Volkswagen", "Toyota"));
        vista.setModelos(Arrays.asList("Versa", "March"));
        vista.mostrarProductos(catalogo);
        refrescarResumen();
        vista.mostrar();
    }

    private void refrescarResumen() {
        vista.mostrarResumen(new DatosResumen("V-0001", "30/11/2026", "Nissan Versa 2018",
                filas, subtotal, 0, subtotal, filas.isEmpty() ? "" : "Demo: aquí va el aviso de casco y garantía."));
    }

    @Override public void onMarcaSeleccionada(String marca) {
        vista.setModelos("Nissan".equals(marca) ? Arrays.asList("Versa", "March") : Arrays.asList("Modelo A", "Modelo B"));
    }

    @Override public void onValidarVehiculo(String marca, String modelo, int anio) {
        vista.mostrarMensaje("Vehículo", "Demo: validar " + marca + " " + modelo + " " + anio, TipoMensaje.INFO);
    }

    @Override public void onBuscar(String texto) {
        List<ProductoVista> res = new ArrayList<ProductoVista>();
        for (ProductoVista p : catalogo) {
            if (p.getNombre().toLowerCase().contains(texto.toLowerCase())
                    || p.getCodigo().toLowerCase().contains(texto.toLowerCase())) {
                res.add(p);
            }
        }
        vista.mostrarProductos(res);
    }

    @Override public void onAgregarProducto(String codigo) {
        for (ProductoVista p : catalogo) {
            if (p.getCodigo().equals(codigo)) {
                if (p.getTipo() == TipoProducto.RECONSTRUIDA && vista.pedirCascoEntregado(p.getNombre(), "$500.00") == null) {
                    return;
                }
                filas.add(new FilaResumen(p.getNombre(), p.getPrecio(), "1", p.getPrecio()));
                subtotal += p.getPrecio();
                vista.setVehiculoEditable(false);
                refrescarResumen();
            }
        }
    }

    @Override public void onConfirmarVenta() {
        vista.mostrarComprobante("DEMO\nAquí el controlador real arma el comprobante.");
        onCancelarNota();
    }

    @Override public void onCancelarNota() {
        filas.clear();
        subtotal = 0;
        vista.setVehiculoEditable(true);
        refrescarResumen();
    }

    @Override public void onCanjearVale() {
        String folio = vista.pedirFolioVale();
        if (folio != null) {
            vista.mostrarMensaje("Vale", "Demo: se canjearía el vale " + folio, TipoMensaje.INFO);
        }
    }

    public static void main(String[] args) {
        VistaPOS.aplicarEstilo();
        SwingUtilities.invokeLater(() -> new DemoVista(new VistaPOS()).iniciar());
    }
}
