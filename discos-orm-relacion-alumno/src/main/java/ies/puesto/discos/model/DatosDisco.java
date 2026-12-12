package ies.puesto.discos.model;

public record DatosDisco(
        String tituloSolicitado,
        String generoSolicitado,
        int anioSolicitado,
        int precioSolicitado,
        int cancionesSolicitadas,
        long artistaSolicitado) {
}
