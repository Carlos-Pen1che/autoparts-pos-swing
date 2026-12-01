package vista;

import java.awt.*;
import java.awt.event.ItemEvent;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;

/**
 * Vista del punto de venta (solo interfaz, sin reglas de negocio).
 * Tercera version: se agrega el panel "Resumen de la venta".
 */
public class VistaPOS extends JFrame implements IVistaVentas {

    private static final long serialVersionUID = 1L;

    private static final Color AZUL_OSCURO = new Color(0x12284A);
    private static final Color AZUL = new Color(0x2F6FB0);
    private static final Color AZUL_CLARO = new Color(0xEAF1FB);
    private static final Color BORDE = new Color(0xC9D3E6);
    private static final Color FONDO = new Color(0xF7F9FD);
    private static final Color VERDE = new Color(0x2E7D32);
    private static final Color ROJO = new Color(0xB71C1C);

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
    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private JLabel lblMeta;
    private JLabel lblSubtotal;
    private JLabel lblCasco;
    private JLabel lblTotal;
    private JLabel lblAviso;
    private JPanel panelAviso;

    public VistaPOS() {
        super("Refaccionaria y Taller Automotriz · Punto de Venta");
        construirInterfaz();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 820);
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
    public void mostrarResumen(DatosResumen d) {
        lblMeta.setText("<html><b>Nota:</b> " + d.getFolio() + " &nbsp;·&nbsp; <b>Fecha:</b> "
                + d.getFecha() + "<br><b>Vehículo:</b> " + d.getVehiculo() + "</html>");
        modeloTabla.setRowCount(0);
        for (FilaResumen f : d.getFilas()) {
            modeloTabla.addRow(new Object[]{f.getProducto(), MONEDA.format(f.getPrecio()),
                    f.getCantidad(), MONEDA.format(f.getSubtotal())});
        }
        lblSubtotal.setText(MONEDA.format(d.getSubtotal()));
        lblCasco.setText(MONEDA.format(d.getCargoCasco()));
        lblTotal.setText(MONEDA.format(d.getTotal()));
        boolean hayAviso = d.getAviso() != null && !d.getAviso().trim().isEmpty();
        panelAviso.setVisible(hayAviso);
        lblAviso.setText(hayAviso
                ? "<html><div style='width:340px'>" + escapar(d.getAviso()) + "</div></html>" : "");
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
        JPanel contenido = new JPanel(new BorderLayout(22, 0));
        contenido.setBackground(FONDO);
        contenido.add(centro, BorderLayout.CENTER);
        JPanel derecho = crearPanelDerecho();
        derecho.setBorder(new EmptyBorder(16, 0, 16, 22));
        contenido.add(derecho, BorderLayout.EAST);
        raiz.add(contenido, BorderLayout.CENTER);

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

    /** Panel "Resumen de la venta": JTable dentro de JScrollPane, totales y botones. */
    private JPanel crearPanelDerecho() {
        JPanel der = new JPanel(new BorderLayout(0, 10));
        der.setOpaque(false);
        der.setPreferredSize(new Dimension(420, 100));
        JPanel norte = new JPanel(new BorderLayout());
        norte.setOpaque(false);
        JPanel sur = new JPanel();
        sur.setOpaque(false);
        sur.setLayout(new BoxLayout(sur, BoxLayout.Y_AXIS));

        // Título
        JLabel titulo = etiqueta("Resumen de la venta", 19, true, Color.WHITE);
        titulo.setOpaque(true);
        titulo.setBackground(AZUL_OSCURO);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        titulo.setPreferredSize(new Dimension(100, 46));
        norte.add(titulo, BorderLayout.NORTH);

        // Datos de la nota
        lblMeta = etiqueta("", 14, false, AZUL_OSCURO);
        JPanel meta = new JPanel(new BorderLayout());
        meta.setBackground(AZUL_CLARO);
        meta.setBorder(new CompoundBorder(new LineBorder(BORDE), new EmptyBorder(8, 14, 8, 14)));
        meta.add(lblMeta, BorderLayout.CENTER);
        norte.add(meta, BorderLayout.CENTER);
        der.add(norte, BorderLayout.NORTH);

        // Tabla
        modeloTabla = new DefaultTableModel(new Object[]{"Producto", "Precio", "Cant.", "Subtotal"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(34);
        tabla.setFont(fuente(false, 14));
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionBackground(new Color(0xCFE0F5));
        tabla.setSelectionForeground(Color.BLACK);
        tabla.getTableHeader().setReorderingAllowed(false);
        int[] anchos = {190, 80, 55, 85};
        for (int i = 0; i < anchos.length; i++) {
            TableColumn col = tabla.getColumnModel().getColumn(i);
            col.setPreferredWidth(anchos[i]);
            col.setHeaderRenderer(new EncabezadoRenderer());
            col.setCellRenderer(new CeldaRenderer());
        }
        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(new LineBorder(BORDE));
        scrollTabla.getViewport().setBackground(Color.WHITE);
        der.add(scrollTabla, BorderLayout.CENTER);

        // Totales
        lblSubtotal = etiqueta(MONEDA.format(0), 15, false, AZUL_OSCURO);
        lblCasco = etiqueta(MONEDA.format(0), 15, false, AZUL_OSCURO);
        lblTotal = etiqueta(MONEDA.format(0), 22, true, AZUL_OSCURO);
        JPanel totales = new JPanel(new GridLayout(0, 1, 0, 4));
        totales.setBackground(Color.WHITE);
        totales.setBorder(new CompoundBorder(new LineBorder(BORDE, 1, true), new EmptyBorder(10, 14, 10, 14)));
        totales.add(filaTotal("Subtotal productos", lblSubtotal, 15, false));
        totales.add(filaTotal("Cargo por casco", lblCasco, 15, false));
        totales.add(filaTotal("Total", lblTotal, 22, true));
        sur.add(totales);

        // Aviso de casco y garantía
        lblAviso = etiqueta("", 12, false, new Color(0x8A4B00));
        panelAviso = new JPanel(new BorderLayout());
        panelAviso.setBackground(new Color(0xFFF4DC));
        panelAviso.setBorder(new CompoundBorder(new LineBorder(new Color(0xF1D28B), 1, true),
                new EmptyBorder(7, 10, 7, 10)));
        panelAviso.add(lblAviso, BorderLayout.CENTER);
        panelAviso.setVisible(false);
        sur.add(Box.createVerticalStrut(8));
        sur.add(panelAviso);

        // Botones
        JButton btnConfirmar = boton("Confirmar venta", VERDE, Color.WHITE);
        JButton btnCancelar = boton("Cancelar nota", Color.WHITE, ROJO);
        btnCancelar.setBorderPainted(true);
        btnCancelar.setBorder(new LineBorder(ROJO, 2, true));
        for (JButton b : new JButton[]{btnConfirmar, btnCancelar}) {
            b.setFont(fuente(true, 13));
            b.setMargin(new Insets(2, 2, 2, 2));
        }
        btnConfirmar.addActionListener(e -> { if (eventos != null) eventos.onConfirmarVenta(); });
        btnCancelar.addActionListener(e -> { if (eventos != null) eventos.onCancelarNota(); });
        JPanel botones = new JPanel(new GridLayout(1, 2, 10, 0));
        botones.setOpaque(false);
        botones.setPreferredSize(new Dimension(100, 46));
        botones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        botones.add(btnConfirmar);
        botones.add(btnCancelar);
        sur.add(Box.createVerticalStrut(12));
        sur.add(botones);
        der.add(sur, BorderLayout.SOUTH);
        return der;
    }

    private JPanel filaTotal(String texto, JLabel valor, int tam, boolean negrita) {
        JPanel f = new JPanel(new BorderLayout());
        f.setOpaque(false);
        f.add(etiqueta(texto, tam, negrita, AZUL_OSCURO), BorderLayout.WEST);
        valor.setHorizontalAlignment(SwingConstants.RIGHT);
        f.add(valor, BorderLayout.EAST);
        if (negrita) {
            f.setBorder(new MatteBorder(2, 0, 0, 0, AZUL_OSCURO));
        }
        return f;
    }

    /* ---------------- utilidades ---------------- */

    private static String escapar(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }

    private static Font fuente(boolean negrita, int tam) {
        return new Font(Font.SANS_SERIF, negrita ? Font.BOLD : Font.PLAIN, tam);
    }

    private static JLabel etiqueta(String texto, int tam, boolean negrita, Color color) {
        JLabel l = new JLabel(texto);
        l.setFont(fuente(negrita, tam));
        l.setForeground(color);
        return l;
    }

    private static JButton boton(String texto, Color fondo, Color color) {
        JButton b = new JButton(texto);
        b.setFont(fuente(true, 14));
        b.setBackground(fondo);
        b.setForeground(color);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        return b;
    }

    /** Encabezado azul oscuro de la JTable. */
    private static class EncabezadoRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, false, false, r, c);
            l.setOpaque(true);
            l.setBackground(AZUL_OSCURO);
            l.setForeground(Color.WHITE);
            l.setFont(fuente(true, 13));
            l.setBorder(new EmptyBorder(8, 6, 8, 6));
            l.setHorizontalAlignment(c == 0 ? SwingConstants.LEFT
                    : c == 2 ? SwingConstants.CENTER : SwingConstants.RIGHT);
            return l;
        }
    }

    /** Celdas con filas alternadas y números alineados. */
    private static class CeldaRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, false, r, c);
            if (!sel) {
                l.setBackground(r % 2 == 0 ? Color.WHITE : new Color(0xF4F7FC));
            }
            l.setBorder(new EmptyBorder(0, 6, 0, 6));
            l.setHorizontalAlignment(c == 0 ? SwingConstants.LEFT
                    : c == 2 ? SwingConstants.CENTER : SwingConstants.RIGHT);
            return l;
        }
    }

    public static void aplicarEstilo() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ex) {
            // se usa el estilo por defecto
        }
    }
}
