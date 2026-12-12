package ies.puesto.juegos.service;

import ies.puesto.juegos.model.Categoria;
import ies.puesto.juegos.repository.ICategoriaRepository;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service("categoriaService")
public class CategoriaService implements ICategoriaService {
    private final ICategoriaRepository repositorio;

    public CategoriaService(@Qualifier("categoriaOrmRepository") ICategoriaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public List<Categoria> listar() {
        return repositorio.listar();
    }

    @Override
    public Optional<Categoria> buscarPorId(long id) {
        return repositorio.buscarPorId(id);
    }
}
