package vista;

import java.awt.*;
import java.awt.event.ItemEvent;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Vista del punto de venta (solo interfaz, sin reglas de negocio).
 * Segunda version: barra de vehiculo y pestanas por tipo de producto.
 */
public class VistaPOS extends JFrame implements IVistaVentas {

    private static final long serialVersionUID = 1L;

    private static final Color AZUL_OSCURO = new Color(0x12284A);
    private static final Color AZUL = new Color(0x2F6FB0);
    private static final Color FONDO = new Color(0xF7F9FD);

    private static final DecimalFormat MONEDA =
            new DecimalFormat("$#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));

    private EventosVista eventos;
    private JTextField txtBuscar;
    private JTabbedPane pestanas;
    private final JPanel[] cuadriculas = new JPanel[3];
    private JComboBox<String> cmbMarca;
    private JComboBox<String> cmbModelo;
    private JSpinner spnAnio;
    private JButton btnValidar;
    private boolean cargandoModelos = false;

    public VistaPOS() {
        super("Refaccionaria y Taller Automotriz · Punto de Venta");
        construirInterfaz();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
    }

    @Override
    public void setEventos(EventosVista eventos) {
        this.eventos = eventos;
    }

    @Override
    public void setMarcas(List<String> marcas) {
        cmbMarca.setModel(new DefaultComboBoxModel<String>(marcas.toArray(new String[0])));
    }

    @Override
    public void setModelos(List<String> modelos) {
        cargandoModelos = true;
        cmbModelo.setModel(new DefaultComboBoxModel<String>(modelos.toArray(new String[0])));
        cargandoModelos = false;
    }

    @Override
    public void setVehiculoEditable(boolean editable) {
        cmbMarca.setEnabled(editable);
        cmbModelo.setEnabled(editable);
        spnAnio.setEnabled(editable);
        btnValidar.setEnabled(editable);
    }

    @Override
    public void mostrarProductos(List<ProductoVista> productos) {
        for (JPanel c : cuadriculas) {
            c.removeAll();
        }
        for (ProductoVista p : productos) {
            cuadriculas[p.getTipo().ordinal()].add(crearTarjeta(p));
        }
        for (JPanel c : cuadriculas) {
            c.revalidate();
            c.repaint();
        }
    }

    @Override
    public void mostrarMensaje(String titulo, String mensaje, TipoMensaje tipo) {
        int icono = tipo == TipoMensaje.ERROR ? JOptionPane.ERROR_MESSAGE
                : tipo == TipoMensaje.ADVERTENCIA ? JOptionPane.WARNING_MESSAGE
                : JOptionPane.INFORMATION_MESSAGE;
        JOptionPane.showMessageDialog(this, mensaje, titulo, icono);
    }

    @Override
    public void mostrar() {
        setVisible(true);
    }

    private void construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(FONDO);

        JLabel titulo = new JLabel("Refaccionaria y Taller Automotriz · Punto de Venta");
        titulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);
        JPanel enc = new JPanel(new BorderLayout());
        enc.setBackground(AZUL_OSCURO);
        enc.setBorder(new EmptyBorder(12, 22, 12, 22));
        enc.add(titulo, BorderLayout.WEST);
        raiz.add(enc, BorderLayout.NORTH);

        txtBuscar = new JTextField();
        txtBuscar.setPreferredSize(new Dimension(100, 38));
        txtBuscar.setToolTipText("Buscar producto por código o nombre");
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { avisarBusqueda(); }
            @Override public void removeUpdate(DocumentEvent e) { avisarBusqueda(); }
            @Override public void changedUpdate(DocumentEvent e) { avisarBusqueda(); }
        });

        JPanel superior = new JPanel(new BorderLayout(0, 10));
        superior.setOpaque(false);
        superior.add(crearBarraVehiculo(), BorderLayout.NORTH);
        superior.add(txtBuscar, BorderLayout.CENTER);

        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setBackground(FONDO);
        centro.setBorder(new EmptyBorder(16, 22, 16, 22));
        centro.add(superior, BorderLayout.NORTH);
        centro.add(crearPestanas(), BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);

        setContentPane(raiz);
    }

    /** Captura del vehiculo: marca, modelo y anio. */
    private JPanel crearBarraVehiculo() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 8));
        barra.setBackground(new Color(0xEAF1FB));

        cmbMarca = new JComboBox<String>();
        cmbModelo = new JComboBox<String>();
        spnAnio = new JSpinner(new SpinnerNumberModel(2018, 1980, 2026, 1));
        spnAnio.setEditor(new JSpinner.NumberEditor(spnAnio, "0"));
        cmbMarca.setPreferredSize(new Dimension(125, 32));
        cmbModelo.setPreferredSize(new Dimension(110, 32));
        spnAnio.setPreferredSize(new Dimension(80, 32));

        cmbMarca.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED && eventos != null) {
                eventos.onMarcaSeleccionada((String) cmbMarca.getSelectedItem());
            }
        });

        btnValidar = new JButton("Validar compatibilidad");
        btnValidar.setBackground(AZUL);
        btnValidar.setForeground(Color.WHITE);
        btnValidar.addActionListener(e -> {
            if (eventos != null && !cargandoModelos) {
                eventos.onValidarVehiculo((String) cmbMarca.getSelectedItem(),
                        (String) cmbModelo.getSelectedItem(),
                        ((Number) spnAnio.getValue()).intValue());
            }
        });

        barra.add(new JLabel("Vehículo:"));
        barra.add(new JLabel("Marca"));
        barra.add(cmbMarca);
        barra.add(new JLabel("Modelo"));
        barra.add(cmbModelo);
        barra.add(new JLabel("Año"));
        barra.add(spnAnio);
        barra.add(btnValidar);
        return barra;
    }

    /** Una pestana por tipo de producto, cada una con su cuadricula. */
    private JTabbedPane crearPestanas() {
        pestanas = new JTabbedPane();
        String[] titulos = {"Refacciones nuevas", "Piezas reconstruidas", "Fluidos y lubricantes"};
        for (int i = 0; i < titulos.length; i++) {
            cuadriculas[i] = new JPanel(new GridLayout(0, 4, 14, 14));
            cuadriculas[i].setBackground(FONDO);
            JPanel envoltura = new JPanel(new BorderLayout());
            envoltura.setBackground(FONDO);
            envoltura.setBorder(new EmptyBorder(14, 0, 4, 6));
            envoltura.add(cuadriculas[i], BorderLayout.NORTH);
            JScrollPane scroll = new JScrollPane(envoltura);
            scroll.setBorder(null);
            pestanas.addTab(titulos[i], scroll);
        }
        return pestanas;
    }

    private void avisarBusqueda() {
        if (eventos != null) {
            eventos.onBuscar(txtBuscar.getText().trim());
        }
    }

    private JPanel crearTarjeta(ProductoVista p) {
        boolean habilitado = p.getEstado() == EstadoProducto.COMPATIBLE
                || p.getEstado() == EstadoProducto.UNIVERSAL;

        JPanel t = new JPanel();
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.setBackground(habilitado ? Color.WHITE : new Color(0xF3F4F6));
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD5DDEC)), new EmptyBorder(10, 8, 12, 8)));
        t.setPreferredSize(new Dimension(200, 150));

        JLabel nombre = new JLabel("<html><div style='text-align:center;width:140px'>"
                + p.getNombre() + "</div></html>", SwingConstants.CENTER);
        nombre.setForeground(AZUL_OSCURO);
        JLabel precio = new JLabel(MONEDA.format(p.getPrecio()));
        precio.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        JLabel stock = new JLabel("Stock: " + p.getExistencia());

        JButton agregar = new JButton("Agregar");
        agregar.setBackground(AZUL);
        agregar.setForeground(Color.WHITE);
        agregar.setEnabled(habilitado);
        final String codigo = p.getCodigo();
        agregar.addActionListener(e -> {
            if (eventos != null) {
                eventos.onAgregarProducto(codigo);
            }
        });

        for (JComponent c : new JComponent[]{nombre, precio, stock, agregar}) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        t.add(nombre);
        t.add(Box.createVerticalStrut(6));
        t.add(precio);
        t.add(Box.createVerticalStrut(4));
        t.add(stock);
        t.add(Box.createVerticalGlue());
        t.add(agregar);
        return t;
    }

    public static void aplicarEstilo() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ex) {
            // se usa el estilo por defecto
        }
    }
}
