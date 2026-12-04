package graph;

public class Edge {
    private String destino;
    private double distanciaKm; // Peso de la conexión (ej. distancia en km entre sedes/puntos)

    public Edge(String destino, double distanciaKm) {
        this.destino = destino;
        this.distanciaKm = distanciaKm;
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        this.destino = destino;
    }

    public double getDistanciaKm() {
        return distanciaKm;
    }

    public void setDistanciaKm(double distanciaKm) {
        this.distanciaKm = distanciaKm;
    }

    @Override
    public String toString() {
        return destino + " (" + distanciaKm + " km)";
    }
}
