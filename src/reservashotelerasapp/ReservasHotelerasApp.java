package reservashotelerasapp;

import graph.HotelGraph;
import java.util.Scanner;
import model.ElementoHotel;
import tree.HotelTree;
import tree.TreeNode;

public class ReservasHotelerasApp {

    private static HotelTree arbolHotel;
    private static HotelGraph grafoTraslados;
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        cargarDatosIniciales();
        int opcion = -1;

        while (opcion != 0) {
            System.out.println("\n=======================================================");
            System.out.println("   SISTEMA DE RESERVAS HOTELERAS (ÁRBOL + GRAFO)");
            System.out.println("=======================================================");
            System.out.println("1.  [Árbol] Ver jerarquía completa de hoteles y habitaciones");
            System.out.println("2.  [Árbol] Insertar nueva sede, categoría o habitación");
            System.out.println("3.  [Árbol] Buscar elemento por ID y ver nivel / padre / hijos");
            System.out.println("4.  [Árbol] Modificar datos de un elemento");
            System.out.println("5.  [Árbol] Eliminar elemento (solo si no tiene hijos)");
            System.out.println("6.  [Árbol] Ver recorridos (Profundidad y Niveles) y Altura");
            System.out.println("-------------------------------------------------------");
            System.out.println("7.  [Grafo] Ver red de traslados entre sedes y destinos");
            System.out.println("8.  [Grafo] Agregar nueva sede/destino o conexión (arista)");
            System.out.println("9.  [Grafo] Eliminar sede/destino o conexión");
            System.out.println("10. [Grafo] Consultar conexión directa y grado de un punto");
            System.out.println("11. [Grafo] Recorridos BFS (Anchura) y DFS (Profundidad)");
            System.out.println("12. [Grafo] Calcular ruta óptima de traslado (Dijkstra)");
            System.out.println("-------------------------------------------------------");
            System.out.println("13. [Integrado] Reservar habitación + Ruta desde Aeropuerto");
            System.out.println("0.  Salir");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Por favor, ingrese un número válido.");
                continue;
            }

            switch (opcion) {
                case 1 -> arbolHotel.imprimirJerarquia();
                case 2 -> menuInsertarArbol();
                case 3 -> menuBuscarArbol();
                case 4 -> menuModificarArbol();
                case 5 -> menuEliminarArbol();
                case 6 -> {
                    System.out.println("\nAltura total del árbol: " + arbolHotel.obtenerAltura());
                    arbolHotel.recorridoProfundidad();
                    arbolHotel.recorridoPorNiveles();
                }
                case 7 -> grafoTraslados.mostrarRedCompleta();
                case 8 -> menuAgregarGrafo();
                case 9 -> menuEliminarGrafo();
                case 10 -> menuConsultarGrafo();
                case 11 -> menuRecorridosGrafo();
                case 12 -> menuRutaCorta();
                case 13 -> flujoIntegradoReserva();
                case 0 -> System.out.println("Saliendo del sistema...");
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    // Carga obligatoria: >= 15 nodos en el árbol y >= 12 vértices / >= 18 aristas en el grafo
    private static void cargarDatosIniciales() {
        // --- 1. ÁRBOL GENERAL (16 Nodos en total) ---
        arbolHotel = new HotelTree(new ElementoHotel("CAD-01", "Cadena Caribe Real", "Cadena", "Grupo Hotelero Nacional"));

        // Nivel 1: 3 Sedes
        arbolHotel.insertar("CAD-01", new ElementoHotel("SED-CTG", "Sede Cartagena Bocagrande", "Sede", "Frente al mar"));
        arbolHotel.insertar("CAD-01", new ElementoHotel("SED-SMR", "Sede Santa Marta Rodadero", "Sede", "Zona turística"));
        arbolHotel.insertar("CAD-01", new ElementoHotel("SED-ADZ", "Sede San Andrés Centro", "Sede", "Vista a la bahía"));

        // Nivel 2: 5 Categorías de Habitación
        arbolHotel.insertar("SED-CTG", new ElementoHotel("CAT-CTG-SUI", "Suites Presidenciales CTG", "Categoria", "Piso 10"));
        arbolHotel.insertar("SED-CTG", new ElementoHotel("CAT-CTG-EST", "Estándar Doble CTG", "Categoria", "Piso 3"));
        arbolHotel.insertar("SED-SMR", new ElementoHotel("CAT-SMR-FAM", "Familiar Vista Mar SMR", "Categoria", "Piso 5"));
        arbolHotel.insertar("SED-ADZ", new ElementoHotel("CAT-ADZ-VIP", "Bungalows VIP ADZ", "Categoria", "Zona Playa"));
        arbolHotel.insertar("SED-ADZ", new ElementoHotel("CAT-ADZ-EST", "Estándar Isla ADZ", "Categoria", "Piso 2"));

        // Nivel 3: 7 Habitaciones (Total: 1 + 3 + 5 + 7 = 16 nodos)
        arbolHotel.insertar("CAT-CTG-SUI", new ElementoHotel("HAB-1001", "Suite 1001", "Habitacion", "Disponible - $650.000/noche"));
        arbolHotel.insertar("CAT-CTG-SUI", new ElementoHotel("HAB-1002", "Suite 1002", "Habitacion", "Ocupada - $650.000/noche"));
        arbolHotel.insertar("CAT-CTG-EST", new ElementoHotel("HAB-301", "Habitación 301", "Habitacion", "Disponible - $280.000/noche"));
        arbolHotel.insertar("CAT-SMR-FAM", new ElementoHotel("HAB-501", "Habitación 501", "Habitacion", "Disponible - $420.000/noche"));
        arbolHotel.insertar("CAT-SMR-FAM", new ElementoHotel("HAB-502", "Habitación 502", "Habitacion", "Disponible - $420.000/noche"));
        arbolHotel.insertar("CAT-ADZ-VIP", new ElementoHotel("HAB-B01", "Bungalow 01", "Habitacion", "Disponible - $720.000/noche"));
        arbolHotel.insertar("CAT-ADZ-EST", new ElementoHotel("HAB-201", "Habitación 201", "Habitacion", "Disponible - $310.000/noche"));

        // --- 2. GRAFO NO DIRIGIDO PONDERADO (12 Vértices y 19 Aristas) ---
        grafoTraslados = new HotelGraph();
        String[] lugares = {
            "Aeropuerto Rafael Núñez", "Sede Cartagena Bocagrande", "Centro Histórico CTG",
            "Castillo San Felipe", "Muelle La Bodeguita", "Zona Norte Serena del Mar",
            "Terminal de Transportes", "Boquilla Eco-Resort", "Sede Santa Marta Rodadero",
            "Aeropuerto Simón Bolívar", "Parque Tayrona", "Sede San Andrés Centro"
        };
        for (String lugar : lugares) {
            grafoTraslados.agregarVertice(lugar);
        }

        // 19 Conexiones bidireccionales con distancia en km
        grafoTraslados.agregarConexion("Aeropuerto Rafael Núñez", "Centro Histórico CTG", 5.2);
        grafoTraslados.agregarConexion("Aeropuerto Rafael Núñez", "Boquilla Eco-Resort", 4.0);
        grafoTraslados.agregarConexion("Aeropuerto Rafael Núñez", "Castillo San Felipe", 4.8);
        grafoTraslados.agregarConexion("Centro Histórico CTG", "Sede Cartagena Bocagrande", 3.5);
        grafoTraslados.agregarConexion("Centro Histórico CTG", "Muelle La Bodeguita", 1.2);
        grafoTraslados.agregarConexion("Centro Histórico CTG", "Castillo San Felipe", 1.8);
        grafoTraslados.agregarConexion("Sede Cartagena Bocagrande", "Muelle La Bodeguita", 2.6);
        grafoTraslados.agregarConexion("Sede Cartagena Bocagrande", "Castillo San Felipe", 4.1);
        grafoTraslados.agregarConexion("Castillo San Felipe", "Terminal de Transportes", 9.5);
        grafoTraslados.agregarConexion("Boquilla Eco-Resort", "Zona Norte Serena del Mar", 7.3);
        grafoTraslados.agregarConexion("Zona Norte Serena del Mar", "Terminal de Transportes", 14.0);
        grafoTraslados.agregarConexion("Terminal de Transportes", "Sede Santa Marta Rodadero", 215.0);
        grafoTraslados.agregarConexion("Aeropuerto Simón Bolívar", "Sede Santa Marta Rodadero", 10.5);
        grafoTraslados.agregarConexion("Sede Santa Marta Rodadero", "Parque Tayrona", 38.0);
        grafoTraslados.agregarConexion("Aeropuerto Simón Bolívar", "Parque Tayrona", 46.0);
        grafoTraslados.agregarConexion("Aeropuerto Rafael Núñez", "Sede San Andrés Centro", 720.0);
        grafoTraslados.agregarConexion("Muelle La Bodeguita", "Sede San Andrés Centro", 725.0);
        grafoTraslados.agregarConexion("Boquilla Eco-Resort", "Centro Histórico CTG", 8.4);
        grafoTraslados.agregarConexion("Zona Norte Serena del Mar", "Aeropuerto Rafael Núñez", 11.2);
    }

    private static void menuInsertarArbol() {
        System.out.print("ID del nodo padre (ej. SED-CTG, CAT-CTG-EST): ");
        String idPadre = sc.nextLine().trim();
        System.out.print("Nuevo ID único (ej. HAB-302): ");
        String id = sc.nextLine().trim();
        System.out.print("Nombre (ej. Habitación 302): ");
        String nombre = sc.nextLine().trim();
        System.out.print("Tipo (Sede / Categoria / Habitacion): ");
        String tipo = sc.nextLine().trim();
        System.out.print("Detalle o tarifa (ej. Disponible - $290.000/noche): ");
        String detalle = sc.nextLine().trim();

        boolean ok = arbolHotel.insertar(idPadre, new ElementoHotel(id, nombre, tipo, detalle));
        System.out.println(ok ? "Elemento insertado correctamente." : "Error: Verifique que el ID padre exista y el nuevo ID no esté repetido.");
    }

    private static void menuBuscarArbol() {
        System.out.print("Ingrese el ID a buscar (ej. HAB-1001, SED-CTG): ");
        String id = sc.nextLine().trim();
        TreeNode nodo = arbolHotel.buscar(id);
        if (nodo == null) {
            System.out.println("No se encontró ningún elemento con ese ID.");
            return;
        }
        System.out.println("Encontrado: " + nodo.getData());
        System.out.println("Nivel en el árbol: " + arbolHotel.obtenerNivel(id));
        System.out.println("Padre directo: " + (nodo.getParent() != null ? nodo.getParent().getData().getNombre() : "Ninguno (Es la raíz)"));
        System.out.println("Cantidad de hijos directos: " + nodo.getChildren().size());
        for (TreeNode h : nodo.getChildren()) {
            System.out.println("   - Hijo: " + h.getData());
        }
    }

    private static void menuModificarArbol() {
        System.out.print("ID del elemento a modificar: ");
        String id = sc.nextLine().trim();
        System.out.print("Nuevo nombre: ");
        String nombre = sc.nextLine().trim();
        System.out.print("Nuevo detalle/estado: ");
        String detalle = sc.nextLine().trim();
        System.out.println(arbolHotel.modificar(id, nombre, detalle) ? "Modificado con éxito." : "No se encontró el ID.");
    }

    private static void menuEliminarArbol() {
        System.out.print("ID del elemento a eliminar: ");
        String id = sc.nextLine().trim();
        System.out.println(arbolHotel.eliminar(id));
    }

    private static void menuAgregarGrafo() {
        System.out.println("1. Agregar nuevo vértice (lugar/sede) | 2. Agregar conexión (arista)");
        String op = sc.nextLine().trim();
        if (op.equals("1")) {
            System.out.print("Nombre del nuevo punto: ");
            String v = sc.nextLine().trim();
            System.out.println(grafoTraslados.agregarVertice(v) ? "Punto agregado." : "Ese punto ya existe.");
        } else if (op.equals("2")) {
            System.out.print("Punto origen: ");
            String o = sc.nextLine().trim();
            System.out.print("Punto destino: ");
            String d = sc.nextLine().trim();
            System.out.print("Distancia en km: ");
            double km = Double.parseDouble(sc.nextLine().trim());
            System.out.println(grafoTraslados.agregarConexion(o, d, km) ? "Conexión agregada." : "Error al agregar conexión.");
        }
    }

    private static void menuEliminarGrafo() {
        System.out.println("1. Eliminar vértice (lugar/sede) | 2. Eliminar conexión (arista)");
        String op = sc.nextLine().trim();
        if (op.equals("1")) {
            System.out.print("Nombre del punto a eliminar: ");
            String v = sc.nextLine().trim();
            System.out.println(grafoTraslados.eliminarVertice(v) ? "Punto y sus conexiones eliminados." : "No existe ese punto.");
        } else if (op.equals("2")) {
            System.out.print("Punto origen: ");
            String o = sc.nextLine().trim();
            System.out.print("Punto destino: ");
            String d = sc.nextLine().trim();
            System.out.println(grafoTraslados.eliminarConexion(o, d) ? "Conexión eliminada." : "No existe esa conexión.");
        }
    }

    private static void menuConsultarGrafo() {
        System.out.print("Nombre del punto a consultar: ");
        String v = sc.nextLine().trim();
        int grado = grafoTraslados.obtenerGrado(v);
        if (grado == -1) {
            System.out.println("El punto no existe en la red.");
            return;
        }
        System.out.println("Grado del vértice (conexiones directas): " + grado);
        System.out.println("Vecinos directos: " + grafoTraslados.obtenerVecinos(v));
        System.out.print("¿Desea verificar conexión directa con otro punto? Escriba el nombre (o Enter para omitir): ");
        String otro = sc.nextLine().trim();
        if (!otro.isEmpty()) {
            boolean directa = grafoTraslados.existeConexionDirecta(v, otro);
            System.out.println("¿Existe conexión directa entre '" + v + "' y '" + otro + "'?: " + (directa ? "SÍ" : "NO"));
        }
    }

    private static void menuRecorridosGrafo() {
        System.out.print("Punto de partida (ej. Aeropuerto Rafael Núñez): ");
        String inicio = sc.nextLine().trim();
        grafoTraslados.recorridoBFS(inicio);
        grafoTraslados.recorridoDFS(inicio);
    }

    private static void menuRutaCorta() {
        System.out.print("Punto de origen (ej. Aeropuerto Rafael Núñez): ");
        String o = sc.nextLine().trim();
        System.out.print("Punto de destino (ej. Sede Cartagena Bocagrande): ");
        String d = sc.nextLine().trim();
        grafoTraslados.calcularRutaMasCorta(o, d);
    }

    private static void flujoIntegradoReserva() {
        System.out.println("\n=== FLUJO INTEGRADO: RESERVA DE HABITACIÓN + TRASLADO ===");
        arbolHotel.imprimirJerarquia();
        System.out.print("\nIngrese el ID de la habitación disponible a reservar (ej. HAB-1001): ");
        String idHab = sc.nextLine().trim();
        TreeNode hab = arbolHotel.buscar(idHab);

        if (hab == null || !hab.getData().getTipo().equalsIgnoreCase("Habitacion")) {
            System.out.println("ID inválido o no corresponde a una habitación.");
            return;
        }
        if (!hab.getData().getDetalle().contains("Disponible")) {
            System.out.println("Esa habitación ya se encuentra ocupada.");
            return;
        }

        // Subir por el árbol hasta encontrar el nodo Sede (Nivel 1)
        TreeNode actual = hab;
        while (actual != null && !actual.getData().getTipo().equalsIgnoreCase("Sede")) {
            actual = actual.getParent();
        }
        String nombreSede = (actual != null) ? actual.getData().getNombre() : "Sede Cartagena Bocagrande";

        // Actualizar estado en el árbol
        String nuevoDetalle = hab.getData().getDetalle().replace("Disponible", "Reservada");
        arbolHotel.modificar(idHab, hab.getData().getNombre(), nuevoDetalle);

        System.out.println("\n¡Reserva confirmada para " + hab.getData().getNombre() + " en " + nombreSede + "!");
        System.out.println("Calculando automáticamente traslado óptimo desde el Aeropuerto hasta la sede...");
        grafoTraslados.calcularRutaMasCorta("Aeropuerto Rafael Núñez", nombreSede);
    }
}
