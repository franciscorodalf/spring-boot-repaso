package aula.tareas.repository;

import aula.tareas.entity.TareaEntityOrm;
import aula.tareas.mapper.TareaMapperOrm;
import aula.tareas.modelo.Tarea;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@Qualifier("tareaRepositoryOrm")
public class TareaRepositoryOrm implements ITareaRepository {
    private final ITareaRepositoryJpa jpa;

    public TareaRepositoryOrm(ITareaRepositoryJpa jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Tarea> findAll() {
        List<TareaEntityOrm> resultado = jpa.findAll();
        List<Tarea> tareas = new ArrayList<>();
        for (TareaEntityOrm tarea : resultado) {
            tareas.add(TareaMapperOrm.toDomain(tarea));
        }
        return tareas;
    }

    @Override
    public Optional<Tarea> findById(long id) {
        return jpa.findById(id).map(TareaMapperOrm::toDomain);
    }

    @Override
    public Tarea create(Tarea tarea) {
        TareaEntityOrm guardada = jpa.save(TareaMapperOrm.toEntity(tarea));
        return TareaMapperOrm.toDomain(guardada);
    }

    @Override
    public Optional<Tarea> update(Tarea tarea) {
        if (!jpa.existsById(tarea.identificador())) {
            return Optional.empty();
        }
        TareaEntityOrm guardada = jpa.save(TareaMapperOrm.toEntity(tarea));
        return Optional.of(TareaMapperOrm.toDomain(guardada));
    }

    @Override
    public boolean delete(long id) {
        if (!jpa.existsById(id)) {
            return false;
        }
        jpa.deleteById(id);
        return true;
    }
}
