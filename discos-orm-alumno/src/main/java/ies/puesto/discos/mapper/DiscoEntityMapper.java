package ies.puesto.discos.mapper;

import ies.puesto.discos.entity.DiscoEntity;
import ies.puesto.discos.model.DatosDisco;
import ies.puesto.discos.model.Disco;

public final class DiscoEntityMapper {
    private DiscoEntityMapper() {
    }

  
    public static DiscoEntity toEntity(DatosDisco datos) {
        DiscoEntity discoEntity = new DiscoEntity();
        discoEntity.setTituloDisco(datos.tituloSolicitado());
        discoEntity.setArtistaDisco(datos.artistaSolicitado());
        discoEntity.setGeneroDisco(datos.generoSolicitado());
        discoEntity.setAnioDisco(datos.anioSolicitado());
        discoEntity.setPrecioDisco(datos.precioSolicitado());
        discoEntity.setCancionesDisco(datos.cancionesSolicitadas());
        return discoEntity;
    }

 
    public static DiscoEntity toEntity(Disco disco) {
        return new DiscoEntity(disco.getIdentificador(), disco.getNombre(), disco.getAutor(), disco.getEstilo(),
                disco.getAnio(), disco.getCoste(), disco.getPistas());
    }

    public static Disco toDomain(DiscoEntity entity) {
        return new Disco(entity.getIdDisco(), entity.getTituloDisco(), entity.getArtistaDisco(),
                entity.getGeneroDisco(), entity.getAnioDisco(), entity.getPrecioDisco(), entity.getCancionesDisco());
    }
}
