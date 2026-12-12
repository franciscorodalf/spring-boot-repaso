package ies.puesto.juegos.repository;

import ies.puesto.juegos.entity.CategoriaEntity;
import ies.puesto.juegos.entity.JuegoEntity;
import ies.puesto.juegos.mapper.JuegoEntityMapper;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.ResumenCategoria;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

@Repository("juegoOrmRepository")
public class JuegoOrmRepository implements IJuegoRepository {
    private final IJuegoJpaRepository juegoJpa;
    private final ICategoriaJpaRepository categoriaJpa;

    public JuegoOrmRepository(IJuegoJpaRepository juegoJpa, ICategoriaJpaRepository categoriaJpa) {
        this.juegoJpa = juegoJpa;
        this.categoriaJpa = categoriaJpa;
    }

    @Override
    public List<Juego> listar() {
        List<JuegoEntity> entidades = juegoJpa.findAllByOrderByIdFilaAsc();
        List<Juego> juegos = new ArrayList<>();

        for (JuegoEntity entidad : entidades) {
            juegos.add(JuegoEntityMapper.toDomain(entidad));
        }

        return juegos;
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        Optional<JuegoEntity> entidad = juegoJpa.findById(id);
        if (entidad.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(JuegoEntityMapper.toDomain(entidad.get()));
    }

    @Override
    public Optional<Juego> crear(DatosJuego datos) {
        Optional<CategoriaEntity> categoria = categoriaJpa.findById(datos.categoriaSolicitada());
        if (categoria.isEmpty()) {
            return Optional.empty();
        }
        JuegoEntity nueva = JuegoEntityMapper.toEntity(datos, categoria.get());
        JuegoEntity guardada = juegoJpa.save(nueva);
        return Optional.of(JuegoEntityMapper.toDomain(guardada));
    }

    @Override
    public Optional<Juego> actualizar(long id, DatosJuego datos) {
        if (!juegoJpa.existsById(id)) {
            return Optional.empty();
        }
        Optional<CategoriaEntity> categoria = categoriaJpa.findById(datos.categoriaSolicitada());
        if (categoria.isEmpty()) {
            return Optional.empty();
        }
        JuegoEntity cambiada = JuegoEntityMapper.toEntity(id, datos, categoria.get());
        JuegoEntity guardada = juegoJpa.save(cambiada);
        return Optional.of(JuegoEntityMapper.toDomain(guardada));
    }

    @Override
    public boolean eliminar(long id) {
        if (!juegoJpa.existsById(id)) {
            return false;
        }
        juegoJpa.deleteById(id);
        return true;
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        List<JuegoEntity> entidades = juegoJpa.findByNombreFilaContainingOrderByIdFilaAsc(texto);
        List<Juego> juegos = new ArrayList<>();

        for (JuegoEntity entidad : entidades) {
            juegos.add(JuegoEntityMapper.toDomain(entidad));
        }

        return juegos;
    }

    @Override
    public List<Juego> buscarPorCategoria(String nombreCategoria) {
        List<JuegoEntity> entidades = juegoJpa.findByCategoriaFilaNombreCategoriaOrderByIdFilaAsc(nombreCategoria);
        List<Juego> juegos = new ArrayList<>();

        for (JuegoEntity entidad : entidades) {
            juegos.add(JuegoEntityMapper.toDomain(entidad));
        }

        return juegos;
    }

    @Override
    public List<Juego> buscarPorPrecioYDuracion(int precioMinimo, int precioMaximo, int duracionMaxima) {
        List<JuegoEntity> entidades = juegoJpa
                .findByPrecioFilaBetweenAndDuracionFilaLessThanEqualOrderByPrecioFilaAscIdFilaAsc(precioMinimo,
                        precioMaximo, duracionMaxima);
        List<Juego> juegos = new ArrayList<>();

        for (JuegoEntity entidad : entidades) {
            juegos.add(JuegoEntityMapper.toDomain(entidad));
        }

        return juegos;
    }

    @Override
    public List<Juego> buscarParaGrupo(int jugadores) {
        List<JuegoEntity> entidades = juegoJpa.buscarParaGrupo(jugadores);
        List<Juego> juegos = new ArrayList<>();

        for (JuegoEntity entidad : entidades) {
            juegos.add(JuegoEntityMapper.toDomain(entidad));
        }

        return juegos;
    }

    @Override
    public Optional<Juego> buscarMasCortoDeCategoria(long categoriaId) {
        Optional<JuegoEntity> entidad = juegoJpa
                .findFirstByCategoriaFilaIdCategoriaOrderByDuracionFilaAscIdFilaAsc(categoriaId);
        if (entidad.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(JuegoEntityMapper.toDomain(entidad.get()));
    }

    @Override
    public long contarDeCategoria(long categoriaId) {
        return juegoJpa.countByCategoriaFilaIdCategoria(categoriaId);
    }

    @Override
    public List<ResumenCategoria> resumirCategorias(int minimo) {
        return juegoJpa.resumirCategorias(minimo);
    }
}
