package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

public class HotelGraph {
    // Lista de adyacencia: cada vértice (sede o punto turístico) tiene su lista de conexiones con distancia
    private Map<String, List<Edge>> adyacencias;

    public HotelGraph() {
        this.adyacencias = new LinkedHashMap<>();
    }

    // 1. Agregar un vértice (sede hotelera o terminal/destino)
    public boolean agregarVertice(String vertice) {
        if (adyacencias.containsKey(vertice)) {
            return false;
        }
        adyacencias.put(vertice, new ArrayList<>());
        return true;
    }

    // 2. Eliminar un vértice y limpiar todas las conexiones que apuntaban a él
    public boolean eliminarVertice(String vertice) {
        if (!adyacencias.containsKey(vertice)) {
            return false;
        }
        adyacencias.remove(vertice);
        for (List<Edge> lista : adyacencias.values()) {
            lista.removeIf(edge -> edge.getDestino().equalsIgnoreCase(vertice));
        }
        return true;
    }

    // 3. Agregar una conexión bidireccional (Grafo No Dirigido y Ponderado)
    public boolean agregarConexion(String origen, String destino, double distanciaKm) {
        if (!adyacencias.containsKey(origen) || !adyacencias.containsKey(destino)) {
            return false;
        }
        if (existeConexionDirecta(origen, destino)) {
            return false; // Evita duplicar la misma conexión
        }
        adyacencias.get(origen).add(new Edge(destino, distanciaKm));
        adyacencias.get(destino).add(new Edge(origen, distanciaKm));
        return true;
    }

    // 4. Eliminar una conexión entre dos vértices
    public boolean eliminarConexion(String origen, String destino) {
        if (!adyacencias.containsKey(origen) || !adyacencias.containsKey(destino)) {
            return false;
        }
        boolean elim1 = adyacencias.get(origen).removeIf(e -> e.getDestino().equalsIgnoreCase(destino));
        boolean elim2 = adyacencias.get(destino).removeIf(e -> e.getDestino().equalsIgnoreCase(origen));
        return elim1 || elim2;
    }

    // 5. Verificar si existe conexión directa entre dos vértices
    public boolean existeConexionDirecta(String origen, String destino) {
        if (!adyacencias.containsKey(origen)) return false;
        for (Edge e : adyacencias.get(origen)) {
            if (e.getDestino().equalsIgnoreCase(destino)) {
                return true;
            }
        }
        return false;
    }

    // 6. Consultar grado (cantidad de conexiones directas de un vértice)
    public int obtenerGrado(String vertice) {
        if (!adyacencias.containsKey(vertice)) return -1;
        return adyacencias.get(vertice).size();
    }

    // 7. Consultar vecinos directos de un vértice
    public List<Edge> obtenerVecinos(String vertice) {
        return adyacencias.getOrDefault(vertice, Collections.emptyList());
    }

    public Set<String> obtenerVertices() {
        return adyacencias.keySet();
    }

    // 8. Recorrido BFS (Anchura - usa Cola / Queue para explorar por niveles de distancia)
    public void recorridoBFS(String inicio) {
        if (!adyacencias.containsKey(inicio)) {
            System.out.println("El punto '" + inicio + "' no existe en la red.");
            return;
        }
        System.out.println("\n--- RECORRIDO BFS (Por niveles de cercanía desde " + inicio + ") ---");
        Set<String> visitados = new HashSet<>();
        Queue<String> cola = new LinkedList<>();
        Map<String, Integer> nivel = new HashMap<>();

        visitados.add(inicio);
        cola.add(inicio);
        nivel.put(inicio, 0);

        while (!cola.isEmpty()) {
            String actual = cola.poll();
            int n = nivel.get(actual);
            System.out.println("  [Nivel " + n + "] " + actual);

            for (Edge vecino : adyacencias.get(actual)) {
                if (!visitados.contains(vecino.getDestino())) {
                    visitados.add(vecino.getDestino());
                    nivel.put(vecino.getDestino(), n + 1);
                    cola.add(vecino.getDestino());
                }
            }
        }
    }

    // 9. Recorrido DFS (Profundidad - usa recursividad/pila para ir hasta el fondo de cada rama)
    public void recorridoDFS(String inicio) {
        if (!adyacencias.containsKey(inicio)) {
            System.out.println("El punto '" + inicio + "' no existe en la red.");
            return;
        }
        System.out.println("\n--- RECORRIDO DFS (En profundidad desde " + inicio + ") ---");
        Set<String> visitados = new HashSet<>();
        dfsRecursivo(inicio, visitados);
    }

    private void dfsRecursivo(String actual, Set<String> visitados) {
        visitados.add(actual);
        System.out.println("  -> " + actual);
        for (Edge vecino : adyacencias.get(actual)) {
            if (!visitados.contains(vecino.getDestino())) {
                dfsRecursivo(vecino.getDestino(), visitados);
            }
        }
    }

    // 10. Problema concreto del Grafo: Ruta de traslado más corta usando DIJKSTRA
    public void calcularRutaMasCorta(String origen, String destino) {
        if (!adyacencias.containsKey(origen) || !adyacencias.containsKey(destino)) {
            System.out.println("Uno o ambos puntos no existen en la red de traslados.");
            return;
        }

        Map<String, Double> distancias = new HashMap<>();
        Map<String, String> predecesores = new HashMap<>();
        PriorityQueue<String> colaPrioridad = new PriorityQueue<>(Comparator.comparingDouble(distancias::get));

        for (String v : adyacencias.keySet()) {
            distancias.put(v, Double.POSITIVE_INFINITY);
        }
        distancias.put(origen, 0.0);
        colaPrioridad.add(origen);

        while (!colaPrioridad.isEmpty()) {
            String actual = colaPrioridad.poll();
            if (actual.equals(destino)) break;

            for (Edge arista : adyacencias.get(actual)) {
                String vecino = arista.getDestino();
                double nuevaDistancia = distancias.get(actual) + arista.getDistanciaKm();
                if (nuevaDistancia < distancias.get(vecino)) {
                    distancias.put(vecino, nuevaDistancia);
                    predecesores.put(vecino, actual);
                    colaPrioridad.remove(vecino);
                    colaPrioridad.add(vecino);
                }
            }
        }

        if (distancias.get(destino) == Double.POSITIVE_INFINITY) {
            System.out.println("No existe ninguna ruta de traslado entre '" + origen + "' y '" + destino + "'.");
            return;
        }

        // Reconstruir el camino desde destino hasta origen
        List<String> ruta = new ArrayList<>();
        for (String paso = destino; paso != null; paso = predecesores.get(paso)) {
            ruta.add(paso);
        }
        Collections.reverse(ruta);

        System.out.println("\n=== RUTA ÓPTIMA DE TRASLADO (DIJKSTRA) ===");
        System.out.println("Origen: " + origen + " -> Destino: " + destino);
        System.out.println("Recorrido: " + String.join(" ---> ", ruta));
        System.out.println("Distancia total mínima: " + distancias.get(destino) + " km");
    }

    // Mostrar toda la red de conexiones (Lista de adyacencia)
    public void mostrarRedCompleta() {
        System.out.println("\n=== RED DE TRASLADOS ENTRE SEDES Y PUNTOS TURÍSTICOS ===");
        for (Map.Entry<String, List<Edge>> entry : adyacencias.entrySet()) {
            System.out.println("• " + entry.getKey() + " [Grado: " + entry.getValue().size() + "] -> " + entry.getValue());
        }
    }
}
