package ies.puesto.juegos.api;

public record JuegoResponse(
        long id,
        String nombre,
        int precioCentimos,
        int minJugadores,
        int maxJugadores,
        int duracionMinutos,
        long categoriaId,
        String categoria) {
}
