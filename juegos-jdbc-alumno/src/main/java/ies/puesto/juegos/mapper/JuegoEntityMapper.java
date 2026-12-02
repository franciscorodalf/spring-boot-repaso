package ies.puesto.juegos.mapper;

import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.repository.entity.JuegoEntity;

public final class JuegoEntityMapper {
    private JuegoEntityMapper() {
    }

    public static JuegoEntity toEntity(Juego juego) {
        if (juego == null) {
            return null;
        }
        return new JuegoEntity(juego.getIdentificador(), juego.getTitulo(), juego.getGenero(),
                juego.getCosteEnCentimos(), juego.getJugadoresMinimos(), juego.getJugadoresMaximos(),
                juego.getMinutosDePartida());
    }

    public static Juego toDomain(JuegoEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Juego(entity.getIdFila(), entity.getNombreFila(), entity.getCategoriaFila(), entity.getPrecioFila(),
                entity.getMinJugadoresFila(), entity.getMaxJugadoresFila(), entity.getDuracionFila());
    }
}
