package ies.puesto.discos.mapper;

import ies.puesto.discos.api.DiscoRequest;
import ies.puesto.discos.api.DiscoResponse;
import ies.puesto.discos.model.DatosDisco;
import ies.puesto.discos.model.Disco;

public final class DiscoApiMapper {
    private DiscoApiMapper() {
    }

    public static DatosDisco toDomain(DiscoRequest request) {
        return new DatosDisco(request.titulo(), request.artista(), request.genero(), request.anioPublicacion(),
                request.precioCentimos(), request.numCanciones());
    }

    public static DiscoResponse toApi(Disco disco) {
        return new DiscoResponse(disco.getIdentificador(), disco.getNombre(), disco.getAutor(), disco.getEstilo(),
                disco.getAnio(), disco.getCoste(), disco.getPistas());
    }
}
