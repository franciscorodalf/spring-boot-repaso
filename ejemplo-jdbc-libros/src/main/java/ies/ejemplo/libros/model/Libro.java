package ies.ejemplo.libros.model;

public class Libro {
    private final long identificador;
    private final String titulo;
    private final String autor;
    private final int paginas;

    public Libro(long identificador, String titulo, String autor, int paginas) {
        this.identificador = identificador;
        this.titulo = titulo;
        this.autor = autor;
        this.paginas = paginas;
    }

    public long getIdentificador() {
        return identificador;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public int getPaginas() {
        return paginas;
    }
}
