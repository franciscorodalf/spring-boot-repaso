package ies.puesto.juegos.repository;

import ies.puesto.juegos.model.Categoria;

import java.util.List;
import java.util.Optional;

public interface ICategoriaRepository {
    List<Categoria> listar();

    Optional<Categoria> buscarPorId(long id);
}
