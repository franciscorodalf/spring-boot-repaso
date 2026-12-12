package ies.puesto.discos.model;

public class Disco {
    private long identificador;
    private String nombre;
    private String autor;
    private String estilo;
    private int anio;
    private int coste;
    private int pistas;

    public Disco() {
    }

    public Disco(long identificador, String nombre, String autor, String estilo, int anio, int coste, int pistas) {
        this.identificador = identificador;
        this.nombre = nombre;
        this.autor = autor;
        this.estilo = estilo;
        this.anio = anio;
        this.coste = coste;
        this.pistas = pistas;
    }

    public void setIdentificador(long identificador) {
        this.identificador = identificador;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public void setEstilo(String estilo) {
        this.estilo = estilo;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public void setCoste(int coste) {
        this.coste = coste;
    }

    public void setPistas(int pistas) {
        this.pistas = pistas;
    }

    public long getIdentificador() {
        return identificador;
    }

    public String getNombre() {
        return nombre;
    }

    public String getAutor() {
        return autor;
    }

    public String getEstilo() {
        return estilo;
    }

    public int getAnio() {
        return anio;
    }

    public int getCoste() {
        return coste;
    }

    public int getPistas() {
        return pistas;
    }

}
