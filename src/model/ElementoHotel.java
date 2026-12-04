package model;

public class ElementoHotel {
    private String id;
    private String nombre;
    private String tipo;    // Ej: "Cadena", "Sede", "TipoHabitacion", "Habitacion"
    private String detalle; // Ej: "5 Estrellas", "$250.000/noche", "Disponible"

    public ElementoHotel(String id, String nombre, String tipo, String detalle) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.detalle = detalle;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + nombre + " (" + tipo + " - " + detalle + ")";
    }
}
