package ies.puesto.juegos.repository;

import ies.puesto.juegos.entity.CategoriaEntity;
import ies.puesto.juegos.mapper.CategoriaEntityMapper;
import ies.puesto.juegos.model.Categoria;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

@Repository("categoriaOrmRepository")
public class CategoriaOrmRepository implements ICategoriaRepository {
    private final ICategoriaJpaRepository categoriaJpa;

    public CategoriaOrmRepository(ICategoriaJpaRepository categoriaJpa) {
        this.categoriaJpa = categoriaJpa;
    }

    @Override
    public List<Categoria> listar() {
        List<CategoriaEntity> entidades = categoriaJpa.findAllByOrderByIdCategoriaAsc();
        List<Categoria> categorias = new ArrayList<>();

        for (CategoriaEntity entidad : entidades) {
            categorias.add(CategoriaEntityMapper.toDomain(entidad));
        }

        return categorias;
    }

    @Override
    public Optional<Categoria> buscarPorId(long id) {
        Optional<CategoriaEntity> entidad = categoriaJpa.findById(id);
        if (entidad.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(CategoriaEntityMapper.toDomain(entidad.get()));
    }
}
