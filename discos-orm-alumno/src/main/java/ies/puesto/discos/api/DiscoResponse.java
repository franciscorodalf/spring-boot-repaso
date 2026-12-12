package ies.puesto.discos.api;

public record DiscoResponse(
        long id,
        String titulo,
        String artista,
        String genero,
        int anioPublicacion,
        int precioCentimos,
        int numCanciones) {
}
