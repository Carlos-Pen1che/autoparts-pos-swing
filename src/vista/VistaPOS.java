package vista;

import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.ParseException;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;

/**
 * VISTA del punto de venta (solo interfaz gráfica, sin reglas de negocio).
 *
 * Componentes Swing: JFrame, JPanel, JComboBox, JSpinner, JTextField, JTabbedPane,
 * JButton, JLabel (con Icon), JTable + JScrollPane y JOptionPane.
 *
 * No decide nada: cuando el usuario hace algo avisa al controlador mediante
 * IVistaVentas.EventosVista, y se dibuja con lo que el controlador le manda.
 */
public class VistaPOS extends JFrame implements IVistaVentas {

    private static final long serialVersionUID = 1L;

    // Colores
    private static final Color AZUL_OSCURO = new Color(0x12284A);
    private static final Color AZUL = new Color(0x2F6FB0);
    private static final Color AZUL_CLARO = new Color(0xEAF1FB);
    private static final Color BORDE = new Color(0xC9D3E6);
    private static final Color BORDE_CAMPO = new Color(0x9FB0CF);
    private static final Color FONDO = new Color(0xF7F9FD);
    private static final Color VERDE = new Color(0x2E7D32);
    private static final Color VERDE_PRECIO = new Color(0x1B5E20);
    private static final Color ROJO = new Color(0xB71C1C);
    private static final Color GRIS_DESHAB = new Color(0xB8C0CC);

    private static final DecimalFormat MONEDA =
            new DecimalFormat("$#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));

    private EventosVista eventos;

    // Componentes
    private JComboBox<String> cmbMarca;
    private JComboBox<String> cmbModelo;
    private JSpinner spnAnio;
    private JButton btnValidar;
    private JTextField txtBuscar;
    private JTabbedPane pestanas;
    private final JPanel[] cuadriculas = new JPanel[3];
    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private JLabel lblMeta;
    private JLabel lblSubtotal;
    private JLabel lblCasco;
    private JLabel lblTotal;
    private JLabel lblAviso;
    private JPanel panelAviso;
    private boolean cargandoModelos = false;

    public VistaPOS() {
        super("Refaccionaria y Taller Automotriz · Punto de Venta");
        construirInterfaz();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 820);
        setMinimumSize(new Dimension(1200, 700));
        setLocationRelativeTo(null);
    }

    /* ================================================================== */
    /*  Implementación de IVistaVentas (lo que el controlador puede pedir) */
    /* ================================================================== */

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
    public void mostrarComprobante(String texto) {
        JTextArea area = new JTextArea(texto);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(450, 380));
        JOptionPane.showMessageDialog(this, sp, "Comprobante de venta", JOptionPane.PLAIN_MESSAGE);
    }

    @Override
    public Boolean pedirCascoEntregado(String nombrePieza, String cargoFormateado) {
        int r = JOptionPane.showConfirmDialog(this,
                nombrePieza + "\n\n¿El cliente entrega ahora su pieza usada averiada (casco)?\n\n"
                        + "Sí: se anula el cargo por casco (" + cargoFormateado + ").\n"
                        + "No: se cobra el cargo y se emite un vale de reembolso.",
                "Cargo por casco", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r == JOptionPane.CLOSED_OPTION) {
            return null;
        }
        return r == JOptionPane.YES_OPTION;
    }

    @Override
    public Double pedirCantidadFluido(String nombreFluido, boolean porLitro) {
        JSpinner sp = new JSpinner(porLitro
                ? new SpinnerNumberModel(1.0, 0.5, 200.0, 0.5)
                : new SpinnerNumberModel(1.0, 1.0, 50.0, 1.0));
        sp.setEditor(new JSpinner.NumberEditor(sp, porLitro ? "0.0" : "0"));
        int r = JOptionPane.showConfirmDialog(this,
                new Object[]{nombreFluido + "\nCantidad (" + (porLitro ? "litros" : "galones de 5 L") + "):", sp},
                "Cantidad", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r != JOptionPane.OK_OPTION) {
            return null;
        }
        try {
            sp.commitEdit();
        } catch (ParseException ex) {
            // se conserva el último valor válido
        }
        return ((Number) sp.getValue()).doubleValue();
    }

    @Override
    public String pedirFolioVale() {
        String folio = JOptionPane.showInputDialog(this, "Folio del vale (por ejemplo VR-0001):",
                "Canjear vale de reembolso", JOptionPane.QUESTION_MESSAGE);
        return folio == null || folio.trim().isEmpty() ? null : folio.trim();
    }

    @Override
    public boolean confirmar(String titulo, String mensaje) {
        return JOptionPane.showConfirmDialog(this, mensaje, titulo,
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    @Override
    public void mostrar() {
        setVisible(true);
    }

    /* ================================================================== */
    /*  Construcción de la interfaz                                        */
    /* ================================================================== */

    private void construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(FONDO);
        raiz.add(crearEncabezado(), BorderLayout.NORTH);

        JPanel contenido = new JPanel(new BorderLayout(22, 0));
        contenido.setBackground(FONDO);
        contenido.setBorder(new EmptyBorder(18, 22, 18, 22));
        contenido.add(crearPanelIzquierdo(), BorderLayout.CENTER);
        contenido.add(crearPanelDerecho(), BorderLayout.EAST);
        raiz.add(contenido, BorderLayout.CENTER);

        setContentPane(raiz);
    }

    private JPanel crearEncabezado() {
        JPanel enc = new JPanel(new BorderLayout());
        enc.setBackground(AZUL_OSCURO);
        enc.setBorder(new EmptyBorder(12, 22, 12, 22));

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        izq.setOpaque(false);
        izq.add(new LogoEngrane());
        izq.add(etiqueta("Refaccionaria y Taller Automotriz · Punto de Venta", 24, true, Color.WHITE));
        enc.add(izq, BorderLayout.WEST);

        enc.add(etiqueta("Usuario: Cajero", 16, false, Color.WHITE), BorderLayout.EAST);
        return enc;
    }

    private JPanel crearPanelIzquierdo() {
        JPanel izq = new JPanel(new BorderLayout(0, 12));
        izq.setOpaque(false);

        JPanel superior = new JPanel(new BorderLayout(0, 10));
        superior.setOpaque(false);
        superior.add(crearBarraVehiculo(), BorderLayout.NORTH);
        superior.add(crearBuscador(), BorderLayout.CENTER);
        izq.add(superior, BorderLayout.NORTH);

        izq.add(crearPestanas(), BorderLayout.CENTER);
        return izq;
    }

    /** Captura del vehículo (RF-01): JComboBox de marca y modelo + JSpinner de año. */
    private JPanel crearBarraVehiculo() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 8));
        barra.setBackground(AZUL_CLARO);
        barra.setBorder(new LineBorder(BORDE, 1, true));

        cmbMarca = new JComboBox<String>();
        cmbModelo = new JComboBox<String>();
        spnAnio = new JSpinner(new SpinnerNumberModel(2018, 1980, 2026, 1));
        spnAnio.setEditor(new JSpinner.NumberEditor(spnAnio, "0"));
        for (JComponent c : new JComponent[]{cmbMarca, cmbModelo, spnAnio}) {
            c.setFont(fuente(false, 15));
        }
        cmbMarca.setPreferredSize(new Dimension(125, 34));
        cmbModelo.setPreferredSize(new Dimension(110, 34));
        spnAnio.setPreferredSize(new Dimension(80, 34));

        cmbMarca.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED && eventos != null) {
                eventos.onMarcaSeleccionada((String) cmbMarca.getSelectedItem());
            }
        });

        btnValidar = boton("Validar compatibilidad", AZUL, Color.WHITE);
        btnValidar.setPreferredSize(new Dimension(190, 34));
        btnValidar.addActionListener(e -> {
            if (eventos != null && !cargandoModelos) {
                eventos.onValidarVehiculo((String) cmbMarca.getSelectedItem(),
                        (String) cmbModelo.getSelectedItem(),
                        ((Number) spnAnio.getValue()).intValue());
            }
        });

        barra.add(etiqueta("Vehículo:", 15, true, AZUL_OSCURO));
        barra.add(etiqueta("Marca", 15, false, AZUL_OSCURO));
        barra.add(cmbMarca);
        barra.add(etiqueta("Modelo", 15, false, AZUL_OSCURO));
        barra.add(cmbModelo);
        barra.add(etiqueta("Año", 15, false, AZUL_OSCURO));
        barra.add(spnAnio);
        barra.add(btnValidar);
        return barra;
    }

    /** Búsqueda por código o nombre (RF-11): JTextField con texto de ayuda. */
    private JTextField crearBuscador() {
        txtBuscar = new JTextField() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(new Color(0x64748B));
                    g2.setFont(getFont());
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString("Buscar producto por código o nombre…", getInsets().left,
                            (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                    g2.dispose();
                }
            }
        };
        txtBuscar.setFont(fuente(false, 15));
        txtBuscar.setPreferredSize(new Dimension(100, 42));
        txtBuscar.setBorder(new CompoundBorder(new LineBorder(BORDE_CAMPO, 1, true),
                new EmptyBorder(0, 16, 0, 16)));
        DocumentListener dl = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { avisarBusqueda(); }
            @Override public void removeUpdate(DocumentEvent e) { avisarBusqueda(); }
            @Override public void changedUpdate(DocumentEvent e) { avisarBusqueda(); }
        };
        txtBuscar.getDocument().addDocumentListener(dl);
        return txtBuscar;
    }

    private void avisarBusqueda() {
        if (eventos != null) {
            eventos.onBuscar(txtBuscar.getText().trim());
        }
    }

    /** JTabbedPane: una pestaña por tipo de producto, cada una con su cuadrícula de tarjetas. */
    private JTabbedPane crearPestanas() {
        pestanas = new JTabbedPane();
        pestanas.setFont(fuente(true, 15));
        String[] titulos = {"Refacciones nuevas", "Piezas reconstruidas", "Fluidos y lubricantes"};
        for (int i = 0; i < titulos.length; i++) {
            cuadriculas[i] = new JPanel(new GridLayout(0, 4, 14, 14));
            cuadriculas[i].setBackground(FONDO);
            JPanel envoltura = new JPanel(new BorderLayout());
            envoltura.setBackground(FONDO);
            envoltura.setBorder(new EmptyBorder(14, 0, 4, 6));
            envoltura.add(cuadriculas[i], BorderLayout.NORTH);

            JScrollPane scroll = new JScrollPane(envoltura,
                    ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                    ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.setBorder(null);
            scroll.getVerticalScrollBar().setUnitIncrement(18);
            scroll.getViewport().setBackground(FONDO);
            pestanas.addTab(titulos[i], scroll);
        }
        return pestanas;
    }

    /** Tarjeta de producto: JPanel con JLabel (ícono, nombre, precio, estado) y JButton. */
    private JPanel crearTarjeta(ProductoVista p) {
        EstadoProducto est = p.getEstado();
        boolean habilitado = est == EstadoProducto.COMPATIBLE || est == EstadoProducto.UNIVERSAL;

        JPanel t = new JPanel();
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.setBackground(habilitado ? Color.WHITE : new Color(0xF3F4F6));
        t.setBorder(new CompoundBorder(new LineBorder(new Color(0xD5DDEC), 1, true),
                new EmptyBorder(10, 8, 12, 8)));
        t.setPreferredSize(new Dimension(200, 250));

        JLabel icono = new JLabel(new IconoProducto(p.getIcono(), habilitado));
        JLabel nombre = new JLabel("<html><div style='text-align:center;width:140px'>"
                + escapar(p.getNombre()) + "</div></html>", SwingConstants.CENTER);
        nombre.setFont(fuente(true, 13));
        nombre.setForeground(AZUL_OSCURO);
        nombre.setPreferredSize(new Dimension(180, 42));
        nombre.setMaximumSize(new Dimension(180, 42));

        JLabel precio = etiqueta(MONEDA.format(p.getPrecio()), 17, true,
                habilitado ? VERDE_PRECIO : new Color(0x6B8E6F));

        JLabel estado;
        switch (est) {
            case SIN_EXISTENCIA:
                estado = pildora("Sin existencia", new Color(0xE5E7EB), new Color(0x475569));
                break;
            case UNIVERSAL:
                estado = pildora("Uso universal", new Color(0xE3F4E6), VERDE_PRECIO);
                break;
            case COMPATIBLE:
                estado = pildora("Compatible", new Color(0xE3F4E6), VERDE_PRECIO);
                break;
            default:
                estado = pildora("No compatible", new Color(0xFDE7E5), ROJO);
                break;
        }

        boolean sinStock = est == EstadoProducto.SIN_EXISTENCIA;
        JLabel stock = pildora("Stock: " + p.getExistencia(),
                sinStock ? new Color(0xE5E7EB) : p.isStockBajo() ? new Color(0xFDE7C4) : new Color(0xBCD7EE),
                sinStock ? new Color(0x6B7280) : p.isStockBajo() ? new Color(0x8A4B00) : AZUL_OSCURO);

        JButton agregar = boton("Agregar", habilitado ? AZUL : GRIS_DESHAB, Color.WHITE);
        agregar.setEnabled(habilitado);
        agregar.setPreferredSize(new Dimension(130, 32));
        agregar.setMaximumSize(new Dimension(130, 32));
        final String codigo = p.getCodigo();
        agregar.addActionListener(e -> {
            if (eventos != null) {
                eventos.onAgregarProducto(codigo);
            }
        });

        for (JComponent c : new JComponent[]{icono, nombre, precio, estado, stock, agregar}) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        t.add(icono);
        t.add(Box.createVerticalStrut(6));
        t.add(nombre);
        t.add(Box.createVerticalStrut(2));
        t.add(precio);
        t.add(Box.createVerticalStrut(4));
        t.add(estado);
        t.add(Box.createVerticalStrut(6));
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
        JButton btnVale = boton("Canjear vale", AZUL, Color.WHITE);
        for (JButton b : new JButton[]{btnConfirmar, btnCancelar, btnVale}) {
            b.setFont(fuente(true, 13));
            b.setMargin(new Insets(2, 2, 2, 2));
        }
        btnConfirmar.addActionListener(e -> { if (eventos != null) eventos.onConfirmarVenta(); });
        btnCancelar.addActionListener(e -> { if (eventos != null) eventos.onCancelarNota(); });
        btnVale.addActionListener(e -> { if (eventos != null) eventos.onCanjearVale(); });
        JPanel botones = new JPanel(new GridLayout(1, 3, 10, 0));
        botones.setOpaque(false);
        botones.setPreferredSize(new Dimension(100, 46));
        botones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        botones.add(btnConfirmar);
        botones.add(btnCancelar);
        botones.add(btnVale);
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

    /* ================================================================== */
    /*  Utilidades de presentación                                         */
    /* ================================================================== */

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

    private static JLabel pildora(String texto, Color fondo, Color color) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(fuente(true, 12));
        l.setOpaque(true);
        l.setBackground(fondo);
        l.setForeground(color);
        l.setBorder(new EmptyBorder(2, 12, 2, 12));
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
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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

    /** Aplica el estilo Metal (respeta los colores de los botones). Llamar al inicio del main. */
    public static void aplicarEstilo() {
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ex) {
            // se usa el estilo por defecto
        }
    }
}

/* ====================================================================== */
/*  Íconos dibujados con Java2D (se pueden cambiar por ImageIcon)          */
/* ====================================================================== */

class IconoProducto implements Icon {
    private final String tipo;
    private final boolean habilitado;

    IconoProducto(String tipo, boolean habilitado) {
        this.tipo = tipo == null ? "" : tipo;
        this.habilitado = habilitado;
    }

    @Override public int getIconWidth() { return 96; }
    @Override public int getIconHeight() { return 70; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (!habilitado) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        }
        Color gris = new Color(0x6B7280);
        Color grisClaro = new Color(0x9CA3AF);
        Color oscuro = new Color(0x374151);
        switch (tipo) {
            case "DISCO":
                g2.setColor(gris);
                g2.fillOval(18, 4, 62, 62);
                g2.setColor(grisClaro);
                g2.fillOval(26, 12, 46, 46);
                g2.setColor(oscuro);
                g2.fillOval(41, 27, 16, 16);
                int[][] huecos = {{47, 19}, {62, 30}, {56, 46}, {38, 46}, {32, 30}};
                for (int[] h : huecos) {
                    g2.fillOval(h[0], h[1], 6, 6);
                }
                break;
            case "DISCO_BALATA":
                g2.setColor(oscuro);
                g2.fillRoundRect(14, 14, 68, 24, 12, 12);
                g2.setColor(new Color(0xB45309));
                g2.fillRoundRect(14, 38, 68, 14, 8, 8);
                g2.setColor(grisClaro);
                g2.fillOval(22, 22, 8, 8);
                g2.fillOval(66, 22, 8, 8);
                break;
            case "FILTRO":
                g2.setColor(gris);
                g2.fillRect(38, 6, 20, 10);
                g2.setColor(new Color(0xE67E22));
                g2.fillRoundRect(32, 14, 32, 46, 8, 8);
                g2.setColor(new Color(255, 255, 255, 120));
                g2.fillRect(32, 28, 32, 2);
                g2.fillRect(32, 38, 32, 2);
                g2.setColor(oscuro);
                g2.fillRoundRect(28, 58, 40, 8, 4, 4);
                break;
            case "BUJIA":
                for (int dx : new int[]{22, 56}) {
                    g2.setColor(new Color(0xF3F4F6));
                    g2.fillRoundRect(dx, 4, 14, 28, 6, 6);
                    g2.setColor(grisClaro);
                    g2.drawRoundRect(dx, 4, 14, 28, 6, 6);
                    g2.fillRect(dx - 3, 32, 20, 10);
                    g2.setColor(gris);
                    g2.fillRect(dx + 3, 42, 8, 12);
                    g2.setColor(oscuro);
                    g2.fillRect(dx + 6, 54, 2, 10);
                }
                break;
            case "AMORTIGUADOR":
                g2.setColor(grisClaro);
                g2.fillRect(45, 2, 6, 18);
                g2.setColor(oscuro);
                g2.fillRoundRect(36, 18, 24, 48, 6, 6);
                g2.setColor(new Color(0xDC2626));
                g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int yy = 26; yy <= 56; yy += 10) {
                    g2.drawLine(30, yy, 66, yy + 5);
                    g2.drawLine(66, yy + 5, 30, yy + 10);
                }
                break;
            case "BANDA":
                g2.setColor(new Color(0x1F2937));
                g2.setStroke(new BasicStroke(8f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        10f, new float[]{4f, 3f}, 0f));
                g2.drawOval(10, 17, 76, 36);
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(gris);
                g2.drawOval(19, 24, 58, 22);
                break;
            case "ENGRANE":
                g2.setColor(oscuro);
                g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        10f, new float[]{5f, 3.5f}, 0f));
                g2.drawOval(22, 9, 52, 52);
                g2.setColor(new Color(0x94A3B8));
                g2.fillOval(29, 16, 38, 38);
                g2.setColor(oscuro);
                g2.fillOval(42, 29, 12, 12);
                break;
            case "BATERIA":
                g2.setColor(grisClaro);
                g2.fillRect(24, 10, 12, 8);
                g2.fillRect(60, 10, 12, 8);
                g2.setColor(new Color(0x1F2937));
                g2.fillRoundRect(12, 17, 72, 46, 6, 6);
                g2.setColor(new Color(0xF59E0B));
                g2.fillRect(12, 40, 72, 5);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawLine(26, 29, 34, 29);
                g2.drawLine(30, 25, 30, 33);
                g2.drawLine(62, 29, 70, 29);
                break;
            default: // BOTE_AMARILLO, BOTE_ROJO, BOTE_VERDE
                Color color = tipo.endsWith("ROJO") ? new Color(0xDC2626)
                        : tipo.endsWith("VERDE") ? new Color(0x16A34A) : new Color(0xF59E0B);
                g2.setColor(gris);
                g2.fillRect(40, 5, 16, 10);
                g2.setColor(color);
                g2.fillRoundRect(28, 14, 40, 52, 10, 10);
                g2.setColor(Color.WHITE);
                g2.fillRect(34, 32, 28, 18);
                g2.setColor(oscuro);
                g2.fillRect(38, 38, 20, 3);
                break;
        }
        g2.dispose();
    }
}

/** Logo circular de la barra de título (engrane dibujado). */
class LogoEngrane extends JComponent {
    private static final long serialVersionUID = 1L;

    LogoEngrane() {
        setPreferredSize(new Dimension(46, 46));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.fillOval(0, 0, 46, 46);
        g2.setColor(new Color(0x12284A));
        g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{5.4f, 3.4f}, 0f));
        g2.drawOval(12, 12, 22, 22);
        g2.fillOval(13, 13, 20, 20);
        g2.setColor(Color.WHITE);
        g2.fillOval(19, 19, 8, 8);
        g2.dispose();
    }
}
