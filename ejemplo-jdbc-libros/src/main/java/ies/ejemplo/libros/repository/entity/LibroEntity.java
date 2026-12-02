package ies.ejemplo.libros.repository.entity;

public class LibroEntity {
    private final long idFila;
    private final String tituloFila;
    private final String autorFila;
    private final int paginasFila;

    public LibroEntity(long idFila, String tituloFila, String autorFila, int paginasFila) {
        this.idFila = idFila;
        this.tituloFila = tituloFila;
        this.autorFila = autorFila;
        this.paginasFila = paginasFila;
    }

    public long getIdFila() {
        return idFila;
    }

    public String getTituloFila() {
        return tituloFila;
    }

    public String getAutorFila() {
        return autorFila;
    }

    public int getPaginasFila() {
        return paginasFila;
    }
}
