package ies.puesto.juegos.model;

public record DatosJuego(
        String nombreSolicitado,
        int precioSolicitado,
        int minJugadoresSolicitado,
        int maxJugadoresSolicitado,
        int duracionSolicitada,
        long categoriaSolicitada) {
}
