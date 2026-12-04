package tree;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import model.ElementoHotel;

public class HotelTree {
    private TreeNode root;

    public HotelTree(ElementoHotel rootData) {
        this.root = new TreeNode(rootData);
    }

    public TreeNode getRoot() {
        return root;
    }

    // 1. Buscar un nodo por su ID (recorrido recursivo)
    public TreeNode buscar(String id) {
        return buscarRecursivo(root, id);
    }

    private TreeNode buscarRecursivo(TreeNode actual, String id) {
        if (actual == null) return null;
        if (actual.getData().getId().equalsIgnoreCase(id)) {
            return actual;
        }
        for (TreeNode hijo : actual.getChildren()) {
            TreeNode encontrado = buscarRecursivo(hijo, id);
            if (encontrado != null) return encontrado;
        }
        return null;
    }

    // 2. Insertar un nuevo elemento bajo un nodo padre específico
    public boolean insertar(String idPadre, ElementoHotel nuevoElemento) {
        if (buscar(nuevoElemento.getId()) != null) {
            return false; // Ya existe un elemento con ese ID
        }
        TreeNode padre = buscar(idPadre);
        if (padre == null) {
            return false; // No se encontró el padre
        }
        padre.addChild(new TreeNode(nuevoElemento));
        return true;
    }

    // 3. Modificar información de un nodo existente sin dañar sus enlaces
    public boolean modificar(String id, String nuevoNombre, String nuevoDetalle) {
        TreeNode nodo = buscar(id);
        if (nodo == null) return false;
        nodo.getData().setNombre(nuevoNombre);
        nodo.getData().setDetalle(nuevoDetalle);
        return true;
    }

    // 4. Eliminar un nodo (Política: solo se permite si NO tiene descendientes/hijos)
    public String eliminar(String id) {
        if (root.getData().getId().equalsIgnoreCase(id)) {
            return "ERROR: No se puede eliminar la raíz de la cadena hotelera.";
        }
        TreeNode nodo = buscar(id);
        if (nodo == null) {
            return "ERROR: No existe ningún elemento con el ID '" + id + "'.";
        }
        if (!nodo.getChildren().isEmpty()) {
            return "BLOQUEADO: No se puede eliminar '" + nodo.getData().getNombre()
                    + "' porque tiene " + nodo.getChildren().size() + " sub-elementos asociados.";
        }
        nodo.getParent().getChildren().remove(nodo);
        return "EXITO: Elemento '" + nodo.getData().getNombre() + "' eliminado correctamente.";
    }

    // 5. Consultar el nivel de un nodo (Raíz = Nivel 0)
    public int obtenerNivel(String id) {
        TreeNode nodo = buscar(id);
        if (nodo == null) return -1;
        int nivel = 0;
        while (nodo.getParent() != null) {
            nivel++;
            nodo = nodo.getParent();
        }
        return nivel;
    }

    // 6. Calcular la altura del árbol completo
    public int obtenerAltura() {
        return calcularAlturaRecursivo(root);
    }

    private int calcularAlturaRecursivo(TreeNode nodo) {
        if (nodo == null) return -1;
        if (nodo.getChildren().isEmpty()) return 0;
        int maxAlturaHijos = 0;
        for (TreeNode hijo : nodo.getChildren()) {
            maxAlturaHijos = Math.max(maxAlturaHijos, calcularAlturaRecursivo(hijo));
        }
        return 1 + maxAlturaHijos;
    }

    // 7. Recorrido en Profundidad (Preorden)
    public void recorridoProfundidad() {
        System.out.println("\n--- RECORRIDO EN PROFUNDIDAD (PREORDEN: Padre -> Hijos) ---");
        profundidadRecursivo(root);
    }

    private void profundidadRecursivo(TreeNode nodo) {
        if (nodo == null) return;
        System.out.println("  -> " + nodo.getData());
        for (TreeNode hijo : nodo.getChildren()) {
            profundidadRecursivo(hijo);
        }
    }

    // 8. Recorrido por Niveles (usando una Cola / Queue)
    public void recorridoPorNiveles() {
        System.out.println("\n--- RECORRIDO POR NIVELES (BFS en Árbol) ---");
        if (root == null) return;
        Queue<TreeNode> cola = new LinkedList<>();
        cola.add(root);

        while (!cola.isEmpty()) {
            TreeNode actual = cola.poll();
            int nivel = obtenerNivel(actual.getData().getId());
            System.out.println("  [Nivel " + nivel + "] " + actual.getData());
            cola.addAll(actual.getChildren());
        }
    }

    // 9. Representación visual jerárquica en consola
    public void imprimirJerarquia() {
        System.out.println("\n=== ESTRUCTURA JERÁRQUICA DE LA CADENA HOTELERA ===");
        imprimirRecursivo(root, "", true);
    }

    private void imprimirRecursivo(TreeNode nodo, String prefijo, boolean esUltimo) {
        System.out.println(prefijo + (esUltimo ? "└── " : "├── ") + nodo.getData());
        List<TreeNode> hijos = nodo.getChildren();
        for (int i = 0; i < hijos.size(); i++) {
            imprimirRecursivo(hijos.get(i), prefijo + (esUltimo ? "    " : "│   "), i == hijos.size() - 1);
        }
    }
}
