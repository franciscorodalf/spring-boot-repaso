package ies.puesto.discos.repository;

import ies.puesto.discos.model.DatosDisco;
import ies.puesto.discos.model.Disco;
import ies.puesto.discos.model.ResumenArtista;

import java.util.List;
import java.util.Optional;

public interface IDiscoRepository {
    List<Disco> listar();

    Optional<Disco> buscarPorId(long id);

    Optional<Disco> crear(DatosDisco datos);

    Optional<Disco> actualizar(long id, DatosDisco datos);

    boolean eliminar(long id);

    List<Disco> buscarPorNombreDeArtista(String texto);

    List<Disco> buscarPorPaisYGenero(String pais, String genero);

    Optional<Disco> buscarMasBaratoDeArtista(long artistaId);

    List<ResumenArtista> resumirArtistasConMinimoDeDiscos(int minimo);
}
