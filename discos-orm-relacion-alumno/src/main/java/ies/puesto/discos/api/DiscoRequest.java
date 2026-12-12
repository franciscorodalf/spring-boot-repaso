package ies.puesto.discos.api;

public record DiscoRequest(
        String titulo,
        String genero,
        Integer anioPublicacion,
        Integer precioCentimos,
        Integer numCanciones,
        Long artistaId) {
}
