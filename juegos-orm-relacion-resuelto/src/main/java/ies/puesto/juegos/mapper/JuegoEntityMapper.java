package ies.puesto.juegos.mapper;

import ies.puesto.juegos.entity.CategoriaEntity;
import ies.puesto.juegos.entity.JuegoEntity;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;

public final class JuegoEntityMapper {
    private JuegoEntityMapper() {
    }

    public static JuegoEntity toEntity(DatosJuego datos, CategoriaEntity categoria) {
        if (datos == null) {
            return null;
        }
        return new JuegoEntity(null, datos.nombreSolicitado(), datos.precioSolicitado(),
                datos.minJugadoresSolicitado(), datos.maxJugadoresSolicitado(), datos.duracionSolicitada(),
                categoria);
    }

    public static JuegoEntity toEntity(long id, DatosJuego datos, CategoriaEntity categoria) {
        if (datos == null) {
            return null;
        }
        return new JuegoEntity(id, datos.nombreSolicitado(), datos.precioSolicitado(),
                datos.minJugadoresSolicitado(), datos.maxJugadoresSolicitado(), datos.duracionSolicitada(),
                categoria);
    }

    public static Juego toDomain(JuegoEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Juego(entity.getIdFila(), entity.getNombreFila(), entity.getPrecioFila(),
                entity.getMinJugadoresFila(), entity.getMaxJugadoresFila(), entity.getDuracionFila(),
                CategoriaEntityMapper.toDomain(entity.getCategoriaFila()));
    }
}
