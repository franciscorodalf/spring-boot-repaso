package ies.puesto.discos.repository;

import ies.puesto.discos.model.DatosDisco;
import ies.puesto.discos.model.Disco;

import java.util.List;
import java.util.Optional;

public interface IDiscoRepository {
    List<Disco> listar();

    Optional<Disco> buscarPorId(long id);

    Disco crear(DatosDisco datos);

    Optional<Disco> actualizar(long id, DatosDisco datos);

    boolean eliminar(long id);

    List<Disco> buscarPorTitulo(String texto);

    List<Disco> buscarPorGeneroYAnios(String genero, int desde, int hasta);

    Optional<Disco> buscarMasBaratoDeArtista(String artista);

    List<Disco> buscarConMinimoDeCanciones(int minimo);
}
