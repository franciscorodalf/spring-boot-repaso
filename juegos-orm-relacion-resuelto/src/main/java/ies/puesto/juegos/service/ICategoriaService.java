package ies.puesto.juegos.service;

import ies.puesto.juegos.model.Categoria;

import java.util.List;
import java.util.Optional;

public interface ICategoriaService {
    List<Categoria> listar();

    Optional<Categoria> buscarPorId(long id);
}
