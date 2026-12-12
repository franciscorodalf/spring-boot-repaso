package ies.puesto.discos.mapper;

import ies.puesto.discos.entity.ArtistaEntity;
import ies.puesto.discos.entity.DiscoEntity;
import ies.puesto.discos.model.DatosDisco;
import ies.puesto.discos.model.Disco;

public final class DiscoEntityMapper {
    private DiscoEntityMapper() {
    }

    public static DiscoEntity toEntity(DatosDisco datos, ArtistaEntity artista) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public static DiscoEntity toEntity(long id, DatosDisco datos, ArtistaEntity artista) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public static Disco toDomain(DiscoEntity entity) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
