package ies.puesto.discos.mapper;

import ies.puesto.discos.api.DiscoRequest;
import ies.puesto.discos.api.DiscoResponse;
import ies.puesto.discos.api.ResumenArtistaResponse;
import ies.puesto.discos.model.DatosDisco;
import ies.puesto.discos.model.Disco;
import ies.puesto.discos.model.ResumenArtista;

public final class DiscoApiMapper {
    private DiscoApiMapper() {
    }

    public static DatosDisco toDomain(DiscoRequest request) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public static DiscoResponse toApi(Disco disco) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public static ResumenArtistaResponse toApi(ResumenArtista resumen) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
