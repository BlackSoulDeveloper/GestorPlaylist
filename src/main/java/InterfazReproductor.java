import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;

/** Interfaz de escritorio inspirada en reproductores musicales modernos. */
public class InterfazReproductor extends JFrame {
    private static final Color FONDO = new Color(18, 18, 18);
    private static final Color PANEL = new Color(24, 24, 24);
    private static final Color PANEL_CLARO = new Color(38, 38, 38);
    private static final Color VERDE = new Color(30, 215, 96);
    private static final Color TEXTO = new Color(0, 142, 12);
    private static final Color TEXTO_SUAVE = new Color(170, 170, 170);

    private final ListaReproduccion playlist = new ListaReproduccion();
    private final PersistenciaPlaylist persistencia = new PersistenciaPlaylist();
    private final ReproductorAudio reproductorAudio = new ReproductorAudio();
    private final ModeloCanciones modelo = new ModeloCanciones();
    private final JTable tabla = new JTable(modelo);
    private final JTextField busqueda = new JTextField();
    private final JLabel tituloActual = new JLabel("Elige una canción");
    private final JLabel artistaActual = new JLabel("Tu música aparecerá aquí");
    private final JLabel duracionTotal = new JLabel("0 canciones · 0:00 min");
    private final JLabel estado = new JLabel("Listo para reproducir");
    private final JLabel miniPortada = new JLabel("♫", SwingConstants.CENTER);
    private final Portada portadaGrande = new Portada();
    private final JButton reproducir = new JButton();
    private int idReproduciendo = -1;
    private boolean enReproduccion;

    public InterfazReproductor() {
        setTitle("Mi Música | Gestor de playlist");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 620));
        setSize(1180, 760);
        setLocationRelativeTo(null);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                guardarPlaylist();
                reproductorAudio.detener();
            }
        });
        getContentPane().setBackground(FONDO);
        setLayout(new BorderLayout(0, 0));

        add(crearBarraLateral(), BorderLayout.WEST);
        add(crearContenido(), BorderLayout.CENTER);
        add(crearReproductor(), BorderLayout.SOUTH);
        configurarTabla();
        try {
            persistencia.prepararCarpetas();
            persistencia.cargarEn(playlist);
        } catch (IOException ex) {
            estado.setText("No se pudo cargar la playlist guardada");
        }
        actualizarVista();
        if (!modelo.canciones.isEmpty()) seleccionarEnTabla(modelo.canciones.get(0));
    }

    private JPanel crearBarraLateral() {
        JPanel lateral = new JPanel();
        lateral.setBackground(PANEL);
        lateral.setPreferredSize(new Dimension(230, 0));
        lateral.setBorder(new EmptyBorder(24, 18, 18, 18));
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));

        JLabel marca = new JLabel("♫  Onda Libre");
        marca.setForeground(VERDE);
        marca.setFont(new Font("SansSerif", Font.BOLD, 21));
        marca.setAlignmentX(Component.LEFT_ALIGNMENT);
        lateral.add(marca);
        lateral.add(Box.createVerticalStrut(34));

        lateral.add(etiquetaSeccion("TU BIBLIOTECA"));
        lateral.add(Box.createVerticalStrut(12));
        lateral.add(botonLateral("♫   Mi playlist", true));
        lateral.add(Box.createVerticalStrut(8));
        lateral.add(botonLateral("＋   Agregar canción", false, this::agregarCancion));
        lateral.add(Box.createVerticalStrut(8));
        lateral.add(botonLateral("⌕   Buscar música", false, () -> busqueda.requestFocusInWindow()));

        lateral.add(Box.createVerticalGlue());
        JLabel nota = new JLabel("Lista enlazada simple");
        nota.setForeground(TEXTO_SUAVE);
        nota.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lateral.add(nota);
        return lateral;
    }

    private JPanel crearContenido() {
        JPanel contenido = new JPanel(new BorderLayout(0, 0));
        contenido.setBackground(FONDO);

        JPanel cabecera = new JPanel(new BorderLayout(24, 8));
        cabecera.setBackground(new Color(47, 91, 67));
        cabecera.setBorder(new EmptyBorder(35, 38, 30, 38));
        cabecera.add(portadaGrande, BorderLayout.WEST);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel tipo = new JLabel("PLAYLIST PÚBLICA");
        tipo.setForeground(TEXTO);
        tipo.setFont(new Font("SansSerif", Font.BOLD, 12));
        JLabel titulo = new JLabel("Mi playlist");
        titulo.setForeground(TEXTO);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 42));
        JLabel descripcion = new JLabel("Tus canciones favoritas, reunidas en un solo lugar.");
        descripcion.setForeground(new Color(226, 236, 229));
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 14));
        textos.add(Box.createVerticalGlue());
        textos.add(tipo);
        textos.add(Box.createVerticalStrut(8));
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(8));
        textos.add(descripcion);
        textos.add(Box.createVerticalGlue());
        cabecera.add(textos, BorderLayout.CENTER);
        contenido.add(cabecera, BorderLayout.NORTH);

        JPanel lista = new JPanel(new BorderLayout(0, 16));
        lista.setBackground(FONDO);
        lista.setBorder(new EmptyBorder(22, 32, 18, 32));
        lista.add(crearBarraAcciones(), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(FONDO);
        scroll.setBackground(FONDO);
        lista.add(scroll, BorderLayout.CENTER);
        contenido.add(lista, BorderLayout.CENTER);
        return contenido;
    }

    private JPanel crearBarraAcciones() {
        JPanel barra = new JPanel(new BorderLayout(12, 0));
        barra.setBackground(FONDO);

        JButton playGrande = new JButton("▶");
        estilizar(playGrande, VERDE, Color.BLACK, true);
        playGrande.setText("");
        playGrande.setIcon(new IconoReproduccion(false, Color.BLACK, 22));
        playGrande.setPreferredSize(new Dimension(54, 54));
        playGrande.addActionListener(e -> reproducirSeleccionada());
        barra.add(playGrande, BorderLayout.WEST);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 7));
        controles.setOpaque(false);
        JButton insertar = botonAccion("＋ Agregar", this::agregarCancion);
        JButton siguiente = botonAccion("↑ Reproducir siguiente", this::agregarSiguiente);
        JButton despues = botonAccion("↳ Insertar después", this::insertarDespues);
        JButton editar = botonAccion("Editar", this::editarSeleccionada);
        JButton eliminar = botonAccion("Eliminar", this::eliminarSeleccionada);
        controles.add(insertar);
        controles.add(siguiente);
        controles.add(despues);
        controles.add(editar);
        controles.add(eliminar);
        barra.add(controles, BorderLayout.CENTER);

        busqueda.setPreferredSize(new Dimension(190, 36));
        busqueda.setToolTipText("Buscar por título o artista");
        busqueda.setBackground(PANEL_CLARO);
        busqueda.setForeground(TEXTO);
        busqueda.setCaretColor(TEXTO);
        busqueda.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 70, 70)),
                new EmptyBorder(6, 10, 6, 10)));
        busqueda.setFont(new Font("SansSerif", Font.PLAIN, 13));
        busqueda.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { filtrarTabla(); }
        });
        barra.add(busqueda, BorderLayout.EAST);
        return barra;
    }

    private JPanel crearReproductor() {
        JPanel reproductor = new JPanel(new BorderLayout(16, 0));
        reproductor.setBackground(new Color(22, 22, 22));
        reproductor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(54, 54, 54)),
                new EmptyBorder(13, 22, 13, 22)));

        JPanel pista = new JPanel(new BorderLayout(12, 2));
        pista.setOpaque(false);
        miniPortada.setOpaque(true);
        miniPortada.setBackground(new Color(53, 105, 75));
        miniPortada.setForeground(TEXTO);
        miniPortada.setFont(new Font("SansSerif", Font.BOLD, 24));
        miniPortada.setPreferredSize(new Dimension(54, 54));
        JPanel datos = new JPanel();
        datos.setOpaque(false);
        datos.setLayout(new BoxLayout(datos, BoxLayout.Y_AXIS));
        tituloActual.setForeground(TEXTO);
        tituloActual.setFont(new Font("SansSerif", Font.BOLD, 13));
        artistaActual.setForeground(TEXTO_SUAVE);
        artistaActual.setFont(new Font("SansSerif", Font.PLAIN, 12));
        datos.add(Box.createVerticalGlue());
        datos.add(tituloActual);
        datos.add(Box.createVerticalStrut(4));
        datos.add(artistaActual);
        datos.add(Box.createVerticalGlue());
        pista.add(miniPortada, BorderLayout.WEST);
        pista.add(datos, BorderLayout.CENTER);
        pista.setPreferredSize(new Dimension(250, 58));
        reproductor.add(pista, BorderLayout.WEST);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        botones.setOpaque(false);
        JButton anterior = botonCircular("|◀");
        anterior.addActionListener(e -> reproducirPrimera());
        reproducir.setPreferredSize(new Dimension(38, 38));
        reproducir.setFocusPainted(false);
        reproducir.setBorderPainted(false);
        reproducir.setBackground(VERDE);
        reproducir.setForeground(Color.BLACK);
        reproducir.setText("");
        reproducir.setIcon(new IconoReproduccion(false, Color.BLACK, 16));
        reproducir.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        reproducir.addActionListener(e -> reproducirSeleccionada());
        JButton siguiente = botonCircular("▶|");
        siguiente.addActionListener(e -> avanzar());
        botones.add(anterior);
        botones.add(reproducir);
        botones.add(siguiente);
        estado.setForeground(TEXTO_SUAVE);
        estado.setFont(new Font("SansSerif", Font.PLAIN, 11));
        estado.setAlignmentX(Component.CENTER_ALIGNMENT);
        centro.add(Box.createVerticalGlue());
        centro.add(botones);
        centro.add(Box.createVerticalStrut(5));
        centro.add(estado);
        centro.add(Box.createVerticalGlue());
        reproductor.add(centro, BorderLayout.CENTER);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 17));
        derecha.setOpaque(false);
        duracionTotal.setForeground(TEXTO_SUAVE);
        duracionTotal.setFont(new Font("SansSerif", Font.PLAIN, 12));
        derecha.add(duracionTotal);
        derecha.setPreferredSize(new Dimension(200, 58));
        reproductor.add(derecha, BorderLayout.EAST);
        return reproductor;
    }

    private void configurarTabla() {
        tabla.setRowHeight(48);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setFillsViewportHeight(true);
        tabla.setBackground(FONDO);
        tabla.setForeground(TEXTO);
        tabla.setSelectionBackground(new Color(52, 76, 61));
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabla.setGridColor(FONDO);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setBackground(FONDO);
        tabla.getTableHeader().setForeground(TEXTO_SUAVE);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabla.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(65, 65, 65)));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(320);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(220);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) actualizarSeleccion();
        });
    }

    private void agregarCancion() {
        FormularioCancion formulario = crearFormulario("Agregar canción", null);
        Cancion nueva = formulario.mostrar();
        if (nueva == null) return;
        if (!playlist.agregarAlFinal(nueva)) {
            mostrarError("Ya existe una canción con ese id.");
            return;
        }
        actualizarVista();
        seleccionarEnTabla(nueva);
        guardarPlaylist();
        estado.setText("Canción agregada a la playlist");
    }

    private void agregarSiguiente() {
        FormularioCancion formulario = crearFormulario("Agregar para reproducir siguiente", null);
        Cancion nueva = formulario.mostrar();
        if (nueva == null) return;
        if (!playlist.agregarAlInicio(nueva)) {
            mostrarError("Ya existe una canción con ese id.");
            return;
        }
        actualizarVista();
        seleccionarEnTabla(nueva);
        guardarPlaylist();
        estado.setText("Canción añadida al inicio de la playlist");
    }

    private void insertarDespues() {
        Cancion seleccionada = seleccionActual();
        if (seleccionada == null) {
            mostrarError("Selecciona la canción de referencia en la lista.");
            return;
        }
        FormularioCancion formulario = crearFormulario("Insertar después de " + seleccionada.getTitulo(), null);
        Cancion nueva = formulario.mostrar();
        if (nueva == null) return;
        if (!playlist.insertarDespuesDe(seleccionada.getId(), nueva)) {
            mostrarError("No se pudo insertar. Verifica que el id sea único.");
            return;
        }
        actualizarVista();
        seleccionarEnTabla(nueva);
        guardarPlaylist();
        estado.setText("Canción insertada en la playlist");
    }

    private void editarSeleccionada() {
        Cancion seleccionada = seleccionActual();
        if (seleccionada == null) { mostrarError("Selecciona una canción para editar."); return; }
        FormularioCancion formulario = crearFormulario("Editar canción", seleccionada);
        Cancion editada = formulario.mostrar();
        if (editada == null) return;
        playlist.actualizar(seleccionada.getId(), editada.getTitulo(), editada.getArtista(),
                editada.getDuracionSegundos(), editada.getRutaArchivo(), editada.getRutaImagen());
        actualizarVista();
        seleccionarEnTabla(seleccionada);
        guardarPlaylist();
        estado.setText("Cambios guardados");
    }

    private void eliminarSeleccionada() {
        Cancion seleccionada = seleccionActual();
        if (seleccionada == null) { mostrarError("Selecciona una canción para eliminar."); return; }
        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Eliminar «" + seleccionada.getTitulo() + "» de la playlist?", "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirmar == JOptionPane.YES_OPTION) {
            playlist.eliminarPorId(seleccionada.getId());
            actualizarVista();
            guardarPlaylist();
            estado.setText("Canción eliminada");
        }
    }

    private void reproducirSeleccionada() {
        Cancion cancion = seleccionActual();
        if (cancion == null) cancion = playlist.getCancionActual();
        if (cancion == null) { estado.setText("Agrega canciones para comenzar"); return; }
        if (enReproduccion && idReproduciendo == cancion.getId()) {
            reproductorAudio.detener();
            enReproduccion = false;
            reproducir.setIcon(new IconoReproduccion(false, Color.BLACK, 16));
            estado.setText("Reproducción detenida");
            return;
        }
        if (cancion.getRutaArchivo() == null) {
            mostrarError("Esta canción no tiene un archivo MP3 asociado. Edita la canción y selecciona su archivo.");
            return;
        }
        playlist.seleccionarPorId(cancion.getId());
        idReproduciendo = cancion.getId();
        tituloActual.setText(cancion.getTitulo());
        artistaActual.setText(cancion.getArtista());
        actualizarPortadas(cancion);
        estado.setText("Reproduciendo ahora…");
        enReproduccion = true;
        reproducir.setIcon(new IconoReproduccion(true, Color.BLACK, 16));
        int id = cancion.getId();
        reproductorAudio.reproducir(cancion.getRutaArchivo(),
                () -> {
                    if (idReproduciendo == id) {
                        enReproduccion = false;
                        reproducir.setIcon(new IconoReproduccion(false, Color.BLACK, 16));
                        estado.setText("Reproducción finalizada");
                    }
                }, mensaje -> JOptionPane.showMessageDialog(this, mensaje, "Audio", JOptionPane.ERROR_MESSAGE));
    }

    private void reproducirPrimera() {
        List<Cancion> canciones = playlist.obtenerCanciones();
        if (canciones.isEmpty()) { estado.setText("La playlist está vacía"); return; }
        seleccionarEnTabla(canciones.get(0));
        reproducirSeleccionada();
    }

    private void avanzar() {
        Cancion siguiente = playlist.avanzarSiguiente();
        if (siguiente == null) { estado.setText("La playlist está vacía"); return; }
        seleccionarEnTabla(siguiente);
        tituloActual.setText(siguiente.getTitulo());
        artistaActual.setText(siguiente.getArtista());
        actualizarPortadas(siguiente);
        idReproduciendo = siguiente.getId();
        enReproduccion = false;
        reproducir.setIcon(new IconoReproduccion(false, Color.BLACK, 16));
        reproducirSeleccionada();
    }

    private void actualizarSeleccion() {
        Cancion cancion = seleccionActual();
        if (cancion != null) {
            playlist.seleccionarPorId(cancion.getId());
            tituloActual.setText(cancion.getTitulo());
            artistaActual.setText(cancion.getArtista());
            actualizarPortadas(cancion);
        }
    }

    private void actualizarPortadas(Cancion cancion) {
        portadaGrande.setRutaImagen(cancion.getRutaImagen());
        if (cancion.getRutaImagen() == null) {
            miniPortada.setIcon(null);
            miniPortada.setText("♫");
        } else {
            ImageIcon icono = new ImageIcon(cancion.getRutaImagen());
            if (icono.getIconWidth() > 0) {
                miniPortada.setText("");
                miniPortada.setIcon(new ImageIcon(icono.getImage().getScaledInstance(54, 54, Image.SCALE_SMOOTH)));
            } else {
                miniPortada.setIcon(null);
                miniPortada.setText("♫");
            }
        }
    }

    private Cancion seleccionActual() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= modelo.canciones.size()) return null;
        return modelo.canciones.get(fila);
    }

    private void seleccionarEnTabla(Cancion cancion) {
        int indice = modelo.canciones.indexOf(cancion);
        if (indice >= 0) {
            tabla.setRowSelectionInterval(indice, indice);
            tabla.scrollRectToVisible(tabla.getCellRect(indice, 0, true));
        }
    }

    private void filtrarTabla() {
        String texto = busqueda.getText().trim().toLowerCase();
        List<Cancion> canciones = playlist.obtenerCanciones();
        if (!texto.isEmpty())
            canciones.removeIf(c -> !c.getTitulo().toLowerCase().contains(texto)
                    && !c.getArtista().toLowerCase().contains(texto));
        modelo.setCanciones(canciones);
    }

    private void actualizarVista() {
        filtrarTabla();
        long total = playlist.duracionTotalSegundos();
        duracionTotal.setText(playlist.getTamanio() + " canciones · " + total / 60 + ":" + String.format("%02d", total % 60) + " min");
        if (playlist.estaVacia()) {
            tituloActual.setText("Elige una canción");
            artistaActual.setText("Tu música aparecerá aquí");
            enReproduccion = false;
            reproducir.setIcon(new IconoReproduccion(false, Color.BLACK, 16));
            portadaGrande.setRutaImagen(null);
            miniPortada.setIcon(null);
            miniPortada.setText("♫");
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Gestor de playlist", JOptionPane.INFORMATION_MESSAGE);
    }

    private FormularioCancion crearFormulario(String titulo, Cancion existente) {
        return new FormularioCancion(this, titulo, existente,
                persistencia.carpetaMusica().toFile(), persistencia.carpetaPortadas().toFile());
    }

    private void guardarPlaylist() {
        try {
            persistencia.guardar(playlist);
        } catch (IOException ex) {
            mostrarError("No se pudo guardar la playlist: " + ex.getMessage());
        }
    }

    private JLabel etiquetaSeccion(String texto) {
        JLabel label = new JLabel(texto);
        label.setForeground(TEXTO_SUAVE);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JButton botonLateral(String texto, boolean activo) {
        return botonLateral(texto, activo, () -> {});
    }

    private JButton botonLateral(String texto, boolean activo, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        boton.setAlignmentX(Component.LEFT_ALIGNMENT);
        boton.setForeground(activo ? TEXTO : TEXTO_SUAVE);
        boton.setBackground(activo ? PANEL_CLARO : PANEL);
        boton.setFont(new Font("SansSerif", activo ? Font.BOLD : Font.PLAIN, 14));
        boton.setBorder(new EmptyBorder(10, 12, 10, 10));
        boton.setFocusPainted(false);
        boton.addActionListener(e -> accion.run());
        return boton;
    }

    private JButton botonAccion(String texto, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.setForeground(TEXTO);
        boton.setBackground(PANEL_CLARO);
        boton.setFont(new Font("SansSerif", Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setBorder(new EmptyBorder(9, 12, 9, 12));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.addActionListener(e -> accion.run());
        return boton;
    }

    private JButton botonCircular(String texto) {
        JButton boton = new JButton(texto);
        boton.setForeground(TEXTO_SUAVE);
        boton.setBackground(new Color(22, 22, 22));
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setFont(new Font("SansSerif", Font.BOLD, 13));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private void estilizar(JButton boton, Color fondo, Color frente, boolean redondo) {
        boton.setBackground(fondo);
        boton.setForeground(frente);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setFont(new Font("SansSerif", Font.BOLD, 14));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static class ModeloCanciones extends AbstractTableModel {
        private final String[] columnas = {"#", "TÍTULO", "ARTISTA", "DURACIÓN"};
        private List<Cancion> canciones = List.of();

        void setCanciones(List<Cancion> nuevas) {
            canciones = nuevas;
            fireTableDataChanged();
        }

        @Override public int getRowCount() { return canciones.size(); }
        @Override public int getColumnCount() { return columnas.length; }
        @Override public String getColumnName(int columna) { return columnas[columna]; }
        @Override public Object getValueAt(int fila, int columna) {
            Cancion c = canciones.get(fila);
            return switch (columna) {
                case 0 -> fila + 1;
                case 1 -> "♫   " + c.getTitulo();
                case 2 -> c.getArtista();
                case 3 -> String.format("%d:%02d", c.getDuracionSegundos() / 60, c.getDuracionSegundos() % 60);
                default -> "";
            };
        }
    }

    private static class Portada extends JPanel {
        private BufferedImage imagen;
        Portada() { setPreferredSize(new Dimension(175, 175)); setOpaque(false); }
        void setRutaImagen(String ruta) {
            try { imagen = ruta == null ? null : ImageIO.read(new File(ruta)); }
            catch (IOException ignored) { imagen = null; }
            repaint();
        }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (imagen != null) {
                g.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 18, 18));
                g.drawImage(imagen, 0, 0, getWidth(), getHeight(), null);
            } else {
                g.setPaint(new GradientPaint(0, 0, new Color(37, 199, 104), getWidth(), getHeight(), new Color(19, 58, 45)));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g.setColor(new Color(255, 255, 255, 225));
                g.setFont(new Font("SansSerif", Font.BOLD, 75));
                FontMetrics fm = g.getFontMetrics();
                String simbolo = "♫";
                g.drawString(simbolo, (getWidth() - fm.stringWidth(simbolo)) / 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
            g.dispose();
        }
    }

    /** Dibuja los controles con geometría, sin depender de que la fuente tenga símbolos musicales. */
    private static class IconoReproduccion implements Icon {
        private final boolean pausa;
        private final Color color;
        private final int tamano;

        IconoReproduccion(boolean pausa, Color color, int tamano) {
            this.pausa = pausa;
            this.color = color;
            this.tamano = tamano;
        }

        @Override public int getIconWidth() { return tamano; }
        @Override public int getIconHeight() { return tamano; }

        @Override public void paintIcon(Component componente, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(color);
            if (pausa) {
                int anchoBarra = Math.max(3, tamano / 4);
                int alto = Math.max(8, tamano - 2);
                int arriba = y + (tamano - alto) / 2;
                g.fillRoundRect(x + 2, arriba, anchoBarra, alto, 2, 2);
                g.fillRoundRect(x + tamano - anchoBarra - 2, arriba, anchoBarra, alto, 2, 2);
            } else {
                int margen = Math.max(1, tamano / 9);
                int alto = tamano - margen * 2;
                Polygon triangulo = new Polygon(
                        new int[]{x + margen, x + tamano - margen, x + margen},
                        new int[]{y + margen, y + tamano / 2, y + tamano - margen}, 3);
                g.fillPolygon(triangulo);
            }
            g.dispose();
        }
    }

    private static class FormularioCancion {
        private final JTextField id = new JTextField(18);
        private final JTextField titulo = new JTextField(18);
        private final JTextField artista = new JTextField(18);
        private final JTextField duracion = new JTextField(18);
        private final JTextField rutaArchivo = new JTextField(22);
        private final JTextField rutaImagen = new JTextField(22);
        private final Component padre;
        private final String encabezado;
        private final File carpetaMusica;
        private final File carpetaPortadas;

        FormularioCancion(Component padre, String encabezado, Cancion existente,
                          File carpetaMusica, File carpetaPortadas) {
            this.padre = padre;
            this.encabezado = encabezado;
            this.carpetaMusica = carpetaMusica;
            this.carpetaPortadas = carpetaPortadas;
            if (existente != null) {
                id.setText(String.valueOf(existente.getId()));
                id.setEditable(false);
                titulo.setText(existente.getTitulo());
                artista.setText(existente.getArtista());
                duracion.setText(String.valueOf(existente.getDuracionSegundos()));
                rutaArchivo.setText(existente.getRutaArchivo() == null ? "" : existente.getRutaArchivo());
                rutaImagen.setText(existente.getRutaImagen() == null ? "" : existente.getRutaImagen());
            }
        }

        Cancion mostrar() {
            while (true) {
                JPanel panel = new JPanel(new GridBagLayout());
                JButton seleccionarArchivo = new JButton("Buscar archivo MP3…");
                seleccionarArchivo.addActionListener(e -> elegirArchivo());
                JButton seleccionarImagen = new JButton("Buscar imagen…");
                seleccionarImagen.addActionListener(e -> elegirImagen());
                agregarFila(panel, 0, "Id:", id, null);
                agregarFila(panel, 1, "Título:", titulo, null);
                agregarFila(panel, 2, "Artista:", artista, null);
                agregarFila(panel, 3, "Duración (segundos):", duracion, null);
                agregarFila(panel, 4, "Archivo MP3:", rutaArchivo, seleccionarArchivo);
                agregarFila(panel, 5, "Imagen de canción:", rutaImagen, seleccionarImagen);
                int resultado = JOptionPane.showConfirmDialog(padre, panel, encabezado,
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                if (resultado != JOptionPane.OK_OPTION) return null;
                try {
                    if (rutaArchivo.getText().isBlank())
                        throw new IllegalArgumentException("Selecciona el archivo MP3 de esta canción.");
                    File archivo = new File(rutaArchivo.getText().trim());
                    if (!archivo.isFile() || !archivo.getName().toLowerCase().endsWith(".mp3"))
                        throw new IllegalArgumentException("Selecciona un archivo MP3 existente.");
                    String imagen = rutaImagen.getText().trim();
                    if (!imagen.isEmpty()) {
                        File archivoImagen = new File(imagen);
                        String nombre = archivoImagen.getName().toLowerCase();
                        if (!archivoImagen.isFile() || !(nombre.endsWith(".png") || nombre.endsWith(".jpg")
                                || nombre.endsWith(".jpeg") || nombre.endsWith(".gif")))
                            throw new IllegalArgumentException("Selecciona una imagen PNG, JPG, JPEG o GIF existente.");
                    }
                    return new Cancion(Integer.parseInt(id.getText().trim()), titulo.getText(), artista.getText(),
                            Integer.parseInt(duracion.getText().trim()), archivo.getAbsolutePath(), imagen);
                } catch (IllegalArgumentException e) {
                    JOptionPane.showMessageDialog(padre, e.getMessage(), "Revisa los datos", JOptionPane.WARNING_MESSAGE);
                }
            }
        }

        private void elegirArchivo() {
            JFileChooser selector = new JFileChooser();
            selector.setDialogTitle("Selecciona la canción en formato MP3");
            selector.setCurrentDirectory(carpetaMusica);
            selector.setFileFilter(new FileNameExtensionFilter("Audio MP3 (*.mp3)", "mp3"));
            if (selector.showOpenDialog(padre) == JFileChooser.APPROVE_OPTION)
                rutaArchivo.setText(selector.getSelectedFile().getAbsolutePath());
        }

        private void elegirImagen() {
            JFileChooser selector = new JFileChooser();
            selector.setDialogTitle("Selecciona la imagen de la canción");
            selector.setCurrentDirectory(carpetaPortadas);
            selector.setFileFilter(new FileNameExtensionFilter("Imágenes (PNG, JPG, GIF)", "png", "jpg", "jpeg", "gif"));
            if (selector.showOpenDialog(padre) == JFileChooser.APPROVE_OPTION)
                rutaImagen.setText(selector.getSelectedFile().getAbsolutePath());
        }

        private void agregarFila(JPanel panel, int fila, String nombre, JTextField campo, JButton boton) {
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(5, 5, 5, 5);
            c.gridy = fila;
            c.gridx = 0;
            c.anchor = GridBagConstraints.LINE_END;
            panel.add(new JLabel(nombre), c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            campo.setColumns(22);
            panel.add(campo, c);
            if (boton != null) {
                c.gridx = 2;
                c.weightx = 0;
                c.fill = GridBagConstraints.NONE;
                panel.add(boton, c);
            }
        }
    }
}
