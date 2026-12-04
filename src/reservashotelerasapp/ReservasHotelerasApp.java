package reservashotelerasapp;

import graph.Edge;
import graph.HotelGraph;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import model.ElementoHotel;
import tree.HotelTree;
import tree.TreeNode;

public class ReservasHotelerasApp extends JFrame {

    private HotelTree arbolHotel;
    private HotelGraph grafoTraslados;

    // Componentes Árbol
    private JTree jTreeVisual;
    private JTextArea infoNodoArbol;

    // Componentes Grafo
    private DefaultTableModel modeloGrafo;
    private JComboBox<String> cbOrigen;
    private JComboBox<String> cbDestino;
    private JTextArea salidaGrafo;

    // Componentes Reserva
    private JComboBox<String> cbHabitaciones;
    private JTextArea salidaReserva;

    public ReservasHotelerasApp() {
        cargarDatosIniciales();
        iniciarInterfaz();
        refrescarDatos();
    }

    private void iniciarInterfaz() {
        setTitle("Sistema de Reservas Hoteleras - Caso 23");
        setSize(880, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        topBar.setBackground(new Color(33, 47, 61));
        JLabel lblTitulo = new JLabel("Sistema de Reservas Hoteleras  |  Árbol General & Grafo");
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        topBar.add(lblTitulo);
        add(topBar, BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pestanas.addTab("1. Hoteles y Habitaciones (Árbol)", construirTabArbol());
        pestanas.addTab("2. Red de Traslados (Grafo)", construirTabGrafo());
        pestanas.addTab("3. Reservar Habitación", construirTabReserva());
        add(pestanas, BorderLayout.CENTER);
    }

    // ==================== TAB 1: ÁRBOL INTUITIVO ====================
    private JPanel construirTabArbol() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        panel.setBackground(Color.WHITE);

        JPanel barraAcciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        barraAcciones.setBackground(Color.WHITE);

        JButton btnAgregar = botonSencillo("+ Agregar aquí");
        JButton btnBuscar = botonSencillo("Buscar por ID");
        JButton btnEditar = botonSencillo("Modificar");
        JButton btnEliminar = botonSencillo("Eliminar");
        JButton btnRecorridos = botonSencillo("Ver Recorridos");
        JButton btnAltura = botonSencillo("Ver Altura");

        barraAcciones.add(btnAgregar);
        barraAcciones.add(btnBuscar);
        barraAcciones.add(btnEditar);
        barraAcciones.add(btnEliminar);
        barraAcciones.add(btnRecorridos);
        barraAcciones.add(btnAltura);

        // Árbol único ocupando todo el ancho
        jTreeVisual = new JTree();
        jTreeVisual.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        jTreeVisual.setRowHeight(24);
        JScrollPane scrollTree = new JScrollPane(jTreeVisual);
        scrollTree.setBorder(new TitledBorder("Haga clic sobre cualquier sede, categoría o habitación para ver su detalle"));

        // Panel inferior limpio para mostrar detalles o recorridos
        infoNodoArbol = crearAreaTexto();
        infoNodoArbol.setRows(7);
        infoNodoArbol.setText("Seleccione cualquier elemento del árbol arriba para ver su nivel, padre e hijos.");
        JScrollPane scrollInfo = new JScrollPane(infoNodoArbol);
        scrollInfo.setPreferredSize(new Dimension(0, 165));
        scrollInfo.setBorder(new TitledBorder("Detalle / Resultado"));

        // Al hacer clic en cualquier nodo del árbol, muestra sus datos automáticamente
        jTreeVisual.addTreeSelectionListener(e -> {
            String idSel = obtenerIdSeleccionado();
            if (idSel != null) {
                mostrarDetalleNodo(idSel);
            }
        });

        // Agregar tomando automáticamente el nodo seleccionado como padre
        btnAgregar.addActionListener(e -> {
            String idPadreDefecto = obtenerIdSeleccionado();
            if (idPadreDefecto == null) idPadreDefecto = "CAT-CTG-EST";

            JTextField txtPadre = new JTextField(idPadreDefecto);
            JTextField txtId = new JTextField();
            JTextField txtNombre = new JTextField();
            JComboBox<String> cbTipo = new JComboBox<>(new String[]{"Habitacion", "Categoria", "Sede"});
            JTextField txtDetalle = new JTextField("Disponible - $300.000/noche");

            Object[] form = {
                "ID del Padre (se toma el seleccionado):", txtPadre,
                "Nuevo ID único (ej. HAB-302):", txtId,
                "Nombre (ej. Habitación 302):", txtNombre,
                "Tipo:", cbTipo,
                "Detalle / Tarifa:", txtDetalle
            };
            if (JOptionPane.showConfirmDialog(this, form, "Agregar Elemento", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                boolean ok = arbolHotel.insertar(txtPadre.getText().trim(),
                        new ElementoHotel(txtId.getText().trim(), txtNombre.getText().trim(),
                                cbTipo.getSelectedItem().toString(), txtDetalle.getText().trim()));
                if (ok) {
                    refrescarDatos();
                    infoNodoArbol.setText("Elemento '" + txtNombre.getText().trim() + "' agregado bajo '" + txtPadre.getText().trim() + "'.");
                } else {
                    JOptionPane.showMessageDialog(this, "No se pudo agregar. Verifique que el ID padre exista y el nuevo ID no esté repetido.");
                }
            }
        });

        btnBuscar.addActionListener(e -> {
            String id = JOptionPane.showInputDialog(this, "Digite el ID a buscar (ej. HAB-1001, SED-CTG):");
            if (id != null && !id.trim().isEmpty()) {
                mostrarDetalleNodo(id.trim());
            }
        });

        btnEditar.addActionListener(e -> {
            String id = obtenerIdSeleccionado();
            if (id == null) {
                id = JOptionPane.showInputDialog(this, "ID del elemento a modificar:");
            }
            if (id == null || id.trim().isEmpty()) return;
            TreeNode nodo = arbolHotel.buscar(id.trim());
            if (nodo == null) {
                JOptionPane.showMessageDialog(this, "ID no encontrado.");
                return;
            }
            JTextField txtNom = new JTextField(nodo.getData().getNombre());
            JTextField txtDet = new JTextField(nodo.getData().getDetalle());
            if (JOptionPane.showConfirmDialog(this, new Object[]{"Nombre:", txtNom, "Detalle / Estado:", txtDet},
                    "Modificar " + id, JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                arbolHotel.modificar(id.trim(), txtNom.getText().trim(), txtDet.getText().trim());
                refrescarDatos();
                mostrarDetalleNodo(id.trim());
            }
        });

        btnEliminar.addActionListener(e -> {
            String id = obtenerIdSeleccionado();
            if (id == null) {
                id = JOptionPane.showInputDialog(this, "ID del elemento a eliminar:");
            }
            if (id != null && !id.trim().isEmpty()) {
                int conf = JOptionPane.showConfirmDialog(this, "¿Desea eliminar el nodo " + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
                if (conf == JOptionPane.YES_OPTION) {
                    String res = arbolHotel.eliminar(id.trim());
                    refrescarDatos();
                    infoNodoArbol.setText(res);
                }
            }
        });

        btnRecorridos.addActionListener(e -> infoNodoArbol.setText(capturarSalida(() -> {
            arbolHotel.recorridoProfundidad();
            arbolHotel.recorridoPorNiveles();
        })));

        btnAltura.addActionListener(e -> infoNodoArbol.setText("Altura total del árbol: " + arbolHotel.obtenerAltura() + " niveles (de Nivel 0 a Nivel " + arbolHotel.obtenerAltura() + ")."));

        panel.add(barraAcciones, BorderLayout.NORTH);
        panel.add(scrollTree, BorderLayout.CENTER);
        panel.add(scrollInfo, BorderLayout.SOUTH);
        return panel;
    }

    private String obtenerIdSeleccionado() {
        DefaultMutableTreeNode sel = (DefaultMutableTreeNode) jTreeVisual.getLastSelectedPathComponent();
        if (sel == null) return null;
        String texto = sel.toString();
        if (texto.startsWith("[") && texto.contains("]")) {
            return texto.substring(1, texto.indexOf("]"));
        }
        return null;
    }

    private void mostrarDetalleNodo(String id) {
        TreeNode nodo = arbolHotel.buscar(id);
        if (nodo == null) {
            infoNodoArbol.setText("No se encontró ningún elemento con el ID: " + id);
            return;
        }
        String padre = (nodo.getParent() != null)
                ? nodo.getParent().getData().getNombre() + " [" + nodo.getParent().getData().getId() + "]"
                : "Ninguno (Es la Raíz)";
        StringBuilder sb = new StringBuilder();
        sb.append("Elemento: ").append(nodo.getData().getNombre()).append("  [").append(nodo.getData().getId()).append("]\n");
        sb.append("Tipo: ").append(nodo.getData().getTipo()).append("   |   Detalle: ").append(nodo.getData().getDetalle()).append("\n");
        sb.append("Nivel jerárquico: ").append(arbolHotel.obtenerNivel(id)).append("   |   Padre: ").append(padre).append("\n");
        sb.append("Hijos directos (").append(nodo.getChildren().size()).append("): ");
        if (nodo.getChildren().isEmpty()) {
            sb.append("Ninguno (Nodo hoja)");
        } else {
            for (int i = 0; i < nodo.getChildren().size(); i++) {
                sb.append(nodo.getChildren().get(i).getData().getNombre());
                if (i < nodo.getChildren().size() - 1) sb.append(", ");
            }
        }
        infoNodoArbol.setText(sb.toString());
    }

    // ==================== TAB 2: GRAFO ====================
    private JPanel construirTabGrafo() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        panel.setBackground(Color.WHITE);

        JPanel panelTop = new JPanel(new GridLayout(2, 1, 6, 6));
        panelTop.setBackground(Color.WHITE);

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        fila1.setBackground(Color.WHITE);
        cbOrigen = new JComboBox<>();
        cbDestino = new JComboBox<>();
        JButton btnRuta = botonDestacado("Calcular Ruta Óptima");
        JButton btnDirecta = botonSencillo("¿Conexión Directa?");

        fila1.add(new JLabel("Origen:"));
        fila1.add(cbOrigen);
        fila1.add(new JLabel("Destino:"));
        fila1.add(cbDestino);
        fila1.add(btnRuta);
        fila1.add(btnDirecta);

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        fila2.setBackground(Color.WHITE);
        JButton btnBFS = botonSencillo("Recorrido BFS");
        JButton btnDFS = botonSencillo("Recorrido DFS");
        JButton btnAddV = botonSencillo("+ Punto");
        JButton btnAddA = botonSencillo("+ Conexión");
        JButton btnDelV = botonSencillo("- Punto");
        JButton btnDelA = botonSencillo("- Conexión");

        fila2.add(btnBFS);
        fila2.add(btnDFS);
        fila2.add(btnAddV);
        fila2.add(btnAddA);
        fila2.add(btnDelV);
        fila2.add(btnDelA);

        panelTop.add(fila1);
        panelTop.add(fila2);

        modeloGrafo = new DefaultTableModel(new String[]{"Punto / Sede", "Grado", "Destinos Conectados y Distancia (km)"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modeloGrafo);
        tabla.setRowHeight(24);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.getColumnModel().getColumn(0).setPreferredWidth(210);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(60);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(540);

        salidaGrafo = crearAreaTexto();
        salidaGrafo.setRows(6);
        salidaGrafo.setText("Seleccione un origen y un destino arriba y presione 'Calcular Ruta Óptima'.");
        JScrollPane scrollRes = new JScrollPane(salidaGrafo);
        scrollRes.setPreferredSize(new Dimension(0, 155));
        scrollRes.setBorder(new TitledBorder("Resultado"));

        btnRuta.addActionListener(e -> {
            String o = (String) cbOrigen.getSelectedItem();
            String d = (String) cbDestino.getSelectedItem();
            salidaGrafo.setText(capturarSalida(() -> grafoTraslados.calcularRutaMasCorta(o, d)));
        });

        btnDirecta.addActionListener(e -> {
            String o = (String) cbOrigen.getSelectedItem();
            String d = (String) cbDestino.getSelectedItem();
            boolean ok = grafoTraslados.existeConexionDirecta(o, d);
            salidaGrafo.setText("Punto: " + o + " (Conexiones directas: " + grafoTraslados.obtenerGrado(o) + ")\n"
                    + "¿Conexión directa con " + d + "?: " + (ok ? "SÍ EXISTE" : "NO EXISTE (Requiere escala)"));
        });

        btnBFS.addActionListener(e -> salidaGrafo.setText(capturarSalida(() -> grafoTraslados.recorridoBFS((String) cbOrigen.getSelectedItem()))));
        btnDFS.addActionListener(e -> salidaGrafo.setText(capturarSalida(() -> grafoTraslados.recorridoDFS((String) cbOrigen.getSelectedItem()))));

        btnAddV.addActionListener(e -> {
            String v = JOptionPane.showInputDialog(this, "Nombre del nuevo punto o sede:");
            if (v != null && !v.trim().isEmpty() && grafoTraslados.agregarVertice(v.trim())) {
                refrescarDatos();
                salidaGrafo.setText("Punto agregado: " + v.trim());
            }
        });

        btnAddA.addActionListener(e -> {
            String o = (String) cbOrigen.getSelectedItem();
            String d = (String) cbDestino.getSelectedItem();
            String km = JOptionPane.showInputDialog(this, "Distancia en km entre " + o + " y " + d + ":");
            if (km != null) {
                try {
                    if (grafoTraslados.agregarConexion(o, d, Double.parseDouble(km.trim()))) {
                        refrescarDatos();
                        salidaGrafo.setText("Conexión creada: " + o + " <-> " + d + " (" + km + " km)");
                    } else {
                        JOptionPane.showMessageDialog(this, "No se pudo crear la conexión.");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Ingrese un número válido.");
                }
            }
        });

        btnDelV.addActionListener(e -> {
            String o = (String) cbOrigen.getSelectedItem();
            if (JOptionPane.showConfirmDialog(this, "¿Eliminar " + o + "?") == JOptionPane.YES_OPTION) {
                grafoTraslados.eliminarVertice(o);
                refrescarDatos();
            }
        });

        btnDelA.addActionListener(e -> {
            String o = (String) cbOrigen.getSelectedItem();
            String d = (String) cbDestino.getSelectedItem();
            if (grafoTraslados.eliminarConexion(o, d)) {
                refrescarDatos();
                salidaGrafo.setText("Conexión eliminada entre " + o + " y " + d);
            } else {
                JOptionPane.showMessageDialog(this, "No existe conexión directa entre esos puntos.");
            }
        });

        panel.add(panelTop, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(scrollRes, BorderLayout.SOUTH);
        return panel;
    }

    // ==================== TAB 3: RESERVA INTEGRADA ====================
    private JPanel construirTabReserva() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setBackground(Color.WHITE);

        JPanel filaReserva = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filaReserva.setBackground(Color.WHITE);
        cbHabitaciones = new JComboBox<>();
        cbHabitaciones.setPreferredSize(new Dimension(420, 30));
        JButton btnConfirmar = botonDestacado("Reservar y Calcular Traslado");

        filaReserva.add(new JLabel("Habitación disponible:"));
        filaReserva.add(cbHabitaciones);
        filaReserva.add(btnConfirmar);

        salidaReserva = crearAreaTexto();
        salidaReserva.setText("Elija una habitación disponible arriba para confirmarla en el árbol y calcular su ruta desde el aeropuerto.");

        btnConfirmar.addActionListener(e -> {
            String sel = (String) cbHabitaciones.getSelectedItem();
            if (sel == null) return;
            String idHab = sel.split(" - ")[0].trim();
            TreeNode hab = arbolHotel.buscar(idHab);
            if (hab == null) return;

            TreeNode actual = hab;
            while (actual != null && !actual.getData().getTipo().equalsIgnoreCase("Sede")) {
                actual = actual.getParent();
            }
            String sede = (actual != null) ? actual.getData().getNombre() : "Sede Cartagena Bocagrande";
            String nuevoEstado = hab.getData().getDetalle().replace("Disponible", "Reservada");
            arbolHotel.modificar(idHab, hab.getData().getNombre(), nuevoEstado);

            String ruta = capturarSalida(() -> grafoTraslados.calcularRutaMasCorta("Aeropuerto Rafael Nunez", sede));
            salidaReserva.setText("RESERVA CONFIRMADA\n"
                    + "--------------------------------------------------\n"
                    + "Habitación:  " + hab.getData().getNombre() + " (" + idHab + ")\n"
                    + "Sede:        " + sede + "\n"
                    + "Estado:      " + nuevoEstado + "\n\n"
                    + ruta);
            refrescarDatos();
        });

        panel.add(filaReserva, BorderLayout.NORTH);
        panel.add(new JScrollPane(salidaReserva), BorderLayout.CENTER);
        return panel;
    }

    // ==================== HELPERS ====================
    private JButton botonSencillo(String texto) {
        JButton b = new JButton(texto);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setBackground(new Color(242, 244, 244));
        b.setForeground(new Color(33, 47, 61));
        b.setFocusPainted(false);
        return b;
    }

    private JButton botonDestacado(String texto) {
        JButton b = new JButton(texto);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(new Color(39, 174, 96));
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        return b;
    }

    private JTextArea crearAreaTexto() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setMargin(new Insets(10, 10, 10, 10));
        area.setBackground(new Color(250, 251, 252));
        return area;
    }

    private void refrescarDatos() {
        DefaultMutableTreeNode raizVisual = construirNodoVisual(arbolHotel.getRoot());
        jTreeVisual.setModel(new DefaultTreeModel(raizVisual));
        for (int i = 0; i < jTreeVisual.getRowCount(); i++) {
            jTreeVisual.expandRow(i);
        }

        modeloGrafo.setRowCount(0);
        cbOrigen.removeAllItems();
        cbDestino.removeAllItems();
        for (String v : grafoTraslados.obtenerVertices()) {
            cbOrigen.addItem(v);
            cbDestino.addItem(v);
            List<Edge> vecinos = grafoTraslados.obtenerVecinos(v);
            modeloGrafo.addRow(new Object[]{v, vecinos.size(), vecinos.toString()});
        }
        if (cbDestino.getItemCount() > 1) cbDestino.setSelectedIndex(1);

        cbHabitaciones.removeAllItems();
        cargarHabitacionesCombo(arbolHotel.getRoot());
    }

    private DefaultMutableTreeNode construirNodoVisual(TreeNode nodo) {
        if (nodo == null) return null;
        DefaultMutableTreeNode visual = new DefaultMutableTreeNode(nodo.getData().toString());
        for (TreeNode hijo : nodo.getChildren()) {
            visual.add(construirNodoVisual(hijo));
        }
        return visual;
    }

    private void cargarHabitacionesCombo(TreeNode nodo) {
        if (nodo == null) return;
        ElementoHotel d = nodo.getData();
        if (d.getTipo().equalsIgnoreCase("Habitacion") && d.getDetalle().contains("Disponible")) {
            cbHabitaciones.addItem(d.getId() + " - " + d.getNombre() + " (" + d.getDetalle() + ")");
        }
        for (TreeNode h : nodo.getChildren()) {
            cargarHabitacionesCombo(h);
        }
    }

    private String capturarSalida(Runnable accion) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream ant = System.out;
        System.setOut(ps);
        accion.run();
        System.out.flush();
        System.setOut(ant);
        return baos.toString();
    }

    private void cargarDatosIniciales() {
        arbolHotel = new HotelTree(new ElementoHotel("CAD-01", "Cadena Caribe Real", "Cadena", "Grupo Hotelero Nacional"));

        arbolHotel.insertar("CAD-01", new ElementoHotel("SED-CTG", "Sede Cartagena Bocagrande", "Sede", "Frente al mar"));
        arbolHotel.insertar("CAD-01", new ElementoHotel("SED-SMR", "Sede Santa Marta Rodadero", "Sede", "Zona turistica"));
        arbolHotel.insertar("CAD-01", new ElementoHotel("SED-ADZ", "Sede San Andres Centro", "Sede", "Vista a la bahia"));

        arbolHotel.insertar("SED-CTG", new ElementoHotel("CAT-CTG-SUI", "Suites Presidenciales CTG", "Categoria", "Piso 10"));
        arbolHotel.insertar("SED-CTG", new ElementoHotel("CAT-CTG-EST", "Estandar Doble CTG", "Categoria", "Piso 3"));
        arbolHotel.insertar("SED-SMR", new ElementoHotel("CAT-SMR-FAM", "Familiar Vista Mar SMR", "Categoria", "Piso 5"));
        arbolHotel.insertar("SED-ADZ", new ElementoHotel("CAT-ADZ-VIP", "Bungalows VIP ADZ", "Categoria", "Zona Playa"));
        arbolHotel.insertar("SED-ADZ", new ElementoHotel("CAT-ADZ-EST", "Estandar Isla ADZ", "Categoria", "Piso 2"));

        arbolHotel.insertar("CAT-CTG-SUI", new ElementoHotel("HAB-1001", "Suite 1001", "Habitacion", "Disponible - $650.000/noche"));
        arbolHotel.insertar("CAT-CTG-SUI", new ElementoHotel("HAB-1002", "Suite 1002", "Habitacion", "Ocupada - $650.000/noche"));
        arbolHotel.insertar("CAT-CTG-EST", new ElementoHotel("HAB-301", "Habitacion 301", "Habitacion", "Disponible - $280.000/noche"));
        arbolHotel.insertar("CAT-SMR-FAM", new ElementoHotel("HAB-501", "Habitacion 501", "Habitacion", "Disponible - $420.000/noche"));
        arbolHotel.insertar("CAT-SMR-FAM", new ElementoHotel("HAB-502", "Habitacion 502", "Habitacion", "Disponible - $420.000/noche"));
        arbolHotel.insertar("CAT-ADZ-VIP", new ElementoHotel("HAB-B01", "Bungalow 01", "Habitacion", "Disponible - $720.000/noche"));
        arbolHotel.insertar("CAT-ADZ-EST", new ElementoHotel("HAB-201", "Habitacion 201", "Habitacion", "Disponible - $310.000/noche"));

        grafoTraslados = new HotelGraph();
        String[] lugares = {
            "Aeropuerto Rafael Nunez", "Sede Cartagena Bocagrande", "Centro Historico CTG",
            "Castillo San Felipe", "Muelle La Bodeguita", "Zona Norte Serena del Mar",
            "Terminal de Transportes", "Boquilla Eco-Resort", "Sede Santa Marta Rodadero",
            "Aeropuerto Simon Bolivar", "Parque Tayrona", "Sede San Andres Centro"
        };
        for (String lugar : lugares) {
            grafoTraslados.agregarVertice(lugar);
        }

        grafoTraslados.agregarConexion("Aeropuerto Rafael Nunez", "Centro Historico CTG", 5.2);
        grafoTraslados.agregarConexion("Aeropuerto Rafael Nunez", "Boquilla Eco-Resort", 4.0);
        grafoTraslados.agregarConexion("Aeropuerto Rafael Nunez", "Castillo San Felipe", 4.8);
        grafoTraslados.agregarConexion("Centro Historico CTG", "Sede Cartagena Bocagrande", 3.5);
        grafoTraslados.agregarConexion("Centro Historico CTG", "Muelle La Bodeguita", 1.2);
        grafoTraslados.agregarConexion("Centro Historico CTG", "Castillo San Felipe", 1.8);
        grafoTraslados.agregarConexion("Sede Cartagena Bocagrande", "Muelle La Bodeguita", 2.6);
        grafoTraslados.agregarConexion("Sede Cartagena Bocagrande", "Castillo San Felipe", 4.1);
        grafoTraslados.agregarConexion("Castillo San Felipe", "Terminal de Transportes", 9.5);
        grafoTraslados.agregarConexion("Boquilla Eco-Resort", "Zona Norte Serena del Mar", 7.3);
        grafoTraslados.agregarConexion("Zona Norte Serena del Mar", "Terminal de Transportes", 14.0);
        grafoTraslados.agregarConexion("Terminal de Transportes", "Sede Santa Marta Rodadero", 215.0);
        grafoTraslados.agregarConexion("Aeropuerto Simon Bolivar", "Sede Santa Marta Rodadero", 10.5);
        grafoTraslados.agregarConexion("Sede Santa Marta Rodadero", "Parque Tayrona", 38.0);
        grafoTraslados.agregarConexion("Aeropuerto Simon Bolivar", "Parque Tayrona", 46.0);
        grafoTraslados.agregarConexion("Aeropuerto Rafael Nunez", "Sede San Andres Centro", 720.0);
        grafoTraslados.agregarConexion("Muelle La Bodeguita", "Sede San Andres Centro", 725.0);
        grafoTraslados.agregarConexion("Boquilla Eco-Resort", "Centro Historico CTG", 8.4);
        grafoTraslados.agregarConexion("Zona Norte Serena del Mar", "Aeropuerto Rafael Nunez", 11.2);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ReservasHotelerasApp().setVisible(true));
    }
}