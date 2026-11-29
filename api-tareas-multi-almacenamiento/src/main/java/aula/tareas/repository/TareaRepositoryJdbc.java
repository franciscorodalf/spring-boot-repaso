package aula.tareas.repository;

import aula.tareas.entity.TareaEntityJdbc;
import aula.tareas.mapper.TareaMapperJdbc;
import aula.tareas.modelo.Tarea;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
@Qualifier("tareaRepositoryJdbc")
public class TareaRepositoryJdbc implements ITareaRepository {
    private final JdbcTemplate jdbc;

    public TareaRepositoryJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private Tarea convertir(ResultSet fila, int numeroFila) throws SQLException {
        TareaEntityJdbc entity = new TareaEntityJdbc(fila.getLong("id"), fila.getString("titulo"));
        return TareaMapperJdbc.toDomain(entity);
    }

    @Override
    public List<Tarea> findAll() {
        return jdbc.query("SELECT id, titulo FROM tareas_jdbc ORDER BY id", this::convertir);
    }

    @Override
    public Optional<Tarea> findById(long id) {
        return jdbc.query("SELECT id, titulo FROM tareas_jdbc WHERE id = ?", this::convertir, id)
                .stream()
                .findFirst();
    }

    @Override
    public Tarea create(Tarea tarea) {
        TareaEntityJdbc entity = TareaMapperJdbc.toEntity(tarea);
        Long id = jdbc.queryForObject("INSERT INTO tareas_jdbc (titulo) VALUES (?) RETURNING id",
                Long.class, entity.nombreTarea());
        return new Tarea(id, tarea.nombre());
    }

    @Override
    public Optional<Tarea> update(Tarea tarea) {
        TareaEntityJdbc entity = TareaMapperJdbc.toEntity(tarea);
        int filas = jdbc.update("UPDATE tareas_jdbc SET titulo = ? WHERE id = ?",
                entity.nombreTarea(), entity.idTarea());
        if (filas == 0) {
            return Optional.empty();
        }
        return Optional.of(tarea);
    }

    @Override
    public boolean delete(long id) {
        int filas = jdbc.update("DELETE FROM tareas_jdbc WHERE id = ?", id);
        return filas > 0;
    }
}
