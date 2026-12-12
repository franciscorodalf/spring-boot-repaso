package ies.puesto.talleres.mapper;

import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;

public final class TallerDominioMapper {
    private TallerDominioMapper() {
    }

   /**
    *   private final long identificador;
    private final String titulo;
    private final String categoriaCultural;
    private final int costeEnCentimos;
    private final int participantesMinimos;
    private final int participantesMaximos;
    private final int minutosDeSesion;
    */
    public static Taller aTaller(long id, DatosTaller datos) {
        return new Taller(id,datos.nombreSolicitado(),datos.categoriaSolicitada(),datos.precioSolicitado(),datos.minParticipantesSolicitado(),datos.maxParticipantesSolicitado(),datos.duracionSolicitada());
    }
}
