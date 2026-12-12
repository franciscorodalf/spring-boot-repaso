package ies.puesto.juegos.model;

public class Categoria {
    private final long identificador;
    private final String nombre;
    private final String descripcion;

    public Categoria(long identificador, String nombre, String descripcion) {
        this.identificador = identificador;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public long getIdentificador() {
        return identificador;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
