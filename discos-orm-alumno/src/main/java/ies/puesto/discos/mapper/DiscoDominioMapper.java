package ies.puesto.discos.mapper;

import ies.puesto.discos.model.DatosDisco;
import ies.puesto.discos.model.Disco;

public final class DiscoDominioMapper {
    private DiscoDominioMapper() {
    }

    public static Disco aDisco(long id, DatosDisco datos) {
        return new Disco(id, datos.tituloSolicitado(), datos.artistaSolicitado(), datos.generoSolicitado(),
                datos.anioSolicitado(), datos.precioSolicitado(), datos.cancionesSolicitadas());
    }
}
