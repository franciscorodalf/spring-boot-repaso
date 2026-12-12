package ies.puesto.discos.model;

public record DatosDisco(
        String tituloSolicitado,
        String artistaSolicitado,
        String generoSolicitado,
        int anioSolicitado,
        int precioSolicitado,
        int cancionesSolicitadas) {
}
