package ies.puesto.discos.api;

public record DiscoResponse(
        long id,
        String titulo,
        String genero,
        int anioPublicacion,
        int precioCentimos,
        int numCanciones,
        long artistaId,
        String artistaNombre) {
}
