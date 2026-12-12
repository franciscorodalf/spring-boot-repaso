package ies.puesto.juegos.model;

public class Juego {
    private final long identificador;
    private final String titulo;
    private final int costeEnCentimos;
    private final int jugadoresMinimos;
    private final int jugadoresMaximos;
    private final int minutosDePartida;
    private final Categoria categoria;

    public Juego(
            long identificador,
            String titulo,
            int costeEnCentimos,
            int jugadoresMinimos,
            int jugadoresMaximos,
            int minutosDePartida,
            Categoria categoria) {
        this.identificador = identificador;
        this.titulo = titulo;
        this.costeEnCentimos = costeEnCentimos;
        this.jugadoresMinimos = jugadoresMinimos;
        this.jugadoresMaximos = jugadoresMaximos;
        this.minutosDePartida = minutosDePartida;
        this.categoria = categoria;
    }

    public long getIdentificador() {
        return identificador;
    }

    public String getTitulo() {
        return titulo;
    }

    public int getCosteEnCentimos() {
        return costeEnCentimos;
    }

    public int getJugadoresMinimos() {
        return jugadoresMinimos;
    }

    public int getJugadoresMaximos() {
        return jugadoresMaximos;
    }

    public int getMinutosDePartida() {
        return minutosDePartida;
    }

    public Categoria getCategoria() {
        return categoria;
    }
}
