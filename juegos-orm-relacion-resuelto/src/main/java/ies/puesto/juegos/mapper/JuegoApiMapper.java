package ies.puesto.juegos.mapper;

import ies.puesto.juegos.api.JuegoRequest;
import ies.puesto.juegos.api.JuegoResponse;
import ies.puesto.juegos.api.ResumenCategoriaResponse;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.ResumenCategoria;

public final class JuegoApiMapper {
    private JuegoApiMapper() {
    }

    public static DatosJuego toDomain(JuegoRequest request) {
        if (request == null) {
            return null;
        }
        return new DatosJuego(request.nombre(), request.precioCentimos(), request.minJugadores(),
                request.maxJugadores(), request.duracionMinutos(), request.categoriaId());
    }

    public static JuegoResponse toApi(Juego juego) {
        if (juego == null) {
            return null;
        }
        return new JuegoResponse(juego.getIdentificador(), juego.getTitulo(), juego.getCosteEnCentimos(),
                juego.getJugadoresMinimos(), juego.getJugadoresMaximos(), juego.getMinutosDePartida(),
                juego.getCategoria().getIdentificador(), juego.getCategoria().getNombre());
    }

    public static ResumenCategoriaResponse toApi(ResumenCategoria resumen) {
        if (resumen == null) {
            return null;
        }
        return new ResumenCategoriaResponse(resumen.nombreCategoria(), resumen.numeroJuegos());
    }
}
