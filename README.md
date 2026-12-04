# Sistema de Reservas Hoteleras (`ReservasHotelerasApp`)

Proyecto académico desarrollado en **Java** (Apache NetBeans) para la asignatura de **Estructura de Datos** (Caso 23). Implementa desde cero un **Árbol General** y un **Grafo No Dirigido Ponderado** sin depender de librerías externas de grafos o árboles.

---

## Arquitectura del Proyecto

El código fuente se encuentra organizado en paquetes según su responsabilidad:

* `model/ElementoHotel.java`: Entidad de dominio que representa cada nodo jerárquico (`id`, `nombre`, `tipo`, `detalle`).
* `tree/TreeNode.java`: Nodo genérico de árbol general con referencia a su nodo padre y lista dinámica de hijos.
* `tree/HotelTree.java`: Implementación del árbol general con inserción, búsqueda recursiva, modificación, eliminación controlada (solo nodos hoja), cálculo de nivel y altura, representación visual jerárquica y recorridos en profundidad (Preorden) y por niveles (BFS con cola).
* `graph/Edge.java`: Representación de arista ponderada (`destino`, `distanciaKm`).
* `graph/HotelGraph.java`: Implementación de grafo no dirigido ponderado mediante lista de adyacencia (`Map<String, List<Edge>>`), con gestión de vértices y aristas, consulta de grado y vecinos, recorridos BFS y DFS, y cálculo de ruta mínima mediante el algoritmo de **Dijkstra**.
* `reservashotelerasapp/ReservasHotelerasApp.java`: Clase principal con menú interactivo por consola, precarga de datos y flujo integrado de reserva + cálculo de traslado.

---

## Datos Precargados

* **Árbol General (16 nodos):**
  * **Nivel 0 (Raíz):** Cadena Caribe Real (`CAD-01`)
  * **Nivel 1 (3 Sedes):** Cartagena Bocagrande (`SED-CTG`), Santa Marta Rodadero (`SED-SMR`), San Andrés Centro (`SED-ADZ`)
  * **Nivel 2 (5 Categorías):** Suites, Estándar, Familiar y Bungalows VIP
  * **Nivel 3 (7 Habitaciones):** Habitaciones individuales con tarifa y estado (`Disponible` / `Ocupada`)
* **Grafo No Dirigido Ponderado (12 vértices y 19 aristas):**
  * Red de sedes hoteleras, aeropuertos, terminales y puntos turísticos conectados bidireccionalmente con distancias reales en kilómetros.

---

## Cómo Ejecutar

1. Clonar el repositorio:
   ```bash
   git clone [https://github.com/ysolisr-web/ReservasHotelerasApp.git](https://github.com/ysolisr-web/ReservasHotelerasApp.git)
