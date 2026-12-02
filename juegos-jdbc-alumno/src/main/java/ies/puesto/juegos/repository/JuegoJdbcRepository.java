package ies.puesto.juegos.repository;

import ies.puesto.juegos.mapper.JuegoEntityMapper;
import ies.puesto.juegos.mapper.JuegoRowMapper;
import ies.puesto.juegos.mapper.ResumenCategoriaRowMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.NuevoJuego;
import ies.puesto.juegos.model.ResumenCategoria;
import ies.puesto.juegos.repository.entity.JuegoEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JuegoJdbcRepository implements JuegoRepository {
    private final JdbcTemplate jdbc;

    public JuegoJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Juego> listar() {
        List<JuegoEntity> juegosEntity = jdbc.query(
                "SELECT id,nombre,categoria,precio_centimos,min_jugadores,max_jugadores, duracion_minutos FROM Juegos order by id ASC",
                new JuegoRowMapper());
        List<Juego> juegos = new ArrayList<>();

        for (JuegoEntity entidad : juegosEntity) {
            juegos.add(JuegoEntityMapper.toDomain(entidad));
        }
        return juegos;
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        List<JuegoEntity> juegosEntity = jdbc.query(
                "SELECT id,nombre,categoria,precio_centimos,min_jugadores,max_jugadores, duracion_minutos FROM Juegos WHERE id = ?",
                new JuegoRowMapper(), id);
        if (juegosEntity.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(JuegoEntityMapper.toDomain(juegosEntity.get(0)));
    }

    @Override
    public Juego crear(NuevoJuego juego) {
        Long id = jdbc.queryForObject(
                "INSERT INTO juegos (nombre,categoria,precio_centimos,min_jugadores,max_jugadores, duracion_minutos) VALUES (?,?,?,?,?,?) RETURNING id",
                Long.class, juego.titulo(), juego.genero(), juego.costeEnCentimos(), juego.jugadoresMinimos(),
                juego.jugadoresMaximos(), juego.minutosDePartida());
        return new Juego(id, juego.titulo(), juego.genero(), juego.costeEnCentimos(), juego.jugadoresMinimos(),
                juego.jugadoresMaximos(), juego.minutosDePartida());
    }

    @Override
    public boolean actualizar(Juego juego) {
        JuegoEntity entity = JuegoEntityMapper.toEntity(juego);
        int filas = jdbc.update(
                "UPDATE juegos SET nombre = ?,categoria = ?, precio_centimos = ?, min_jugadores = ?, max_jugadores = ?, duracion_minutos = ? WHERE id = ?",
                entity.getNombreFila(), entity.getCategoriaFila(), entity.getPrecioFila(), entity.getMinJugadoresFila(),
                entity.getMaxJugadoresFila(), entity.getDuracionFila(), entity.getIdFila());
        if (filas == 0) {
            return false;
        }
        return true;
    }

    @Override
    public boolean eliminar(long id) {
        int filas = jdbc.update("DELETE FROM juegos WHERE id = ?", id);
        return filas > 0;
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        List<Juego> juegos = new ArrayList<>();
        List<JuegoEntity> juegosEntity = jdbc.query(
                "SELECT id,nombre,categoria,precio_centimos,min_jugadores,max_jugadores, duracion_minutos FROM Juegos WHERE nombre LIKE ? ORDER BY nombre,id",
                new JuegoRowMapper(), "%" + texto + "%");

        for (JuegoEntity entidad : juegosEntity) {
            juegos.add(JuegoEntityMapper.toDomain(entidad));
        }

        return juegos;
    }

    @Override
    public List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos) {
        List<JuegoEntity> entidades = jdbc.query(
                "SELECT id,nombre,categoria,precio_centimos,min_jugadores,max_jugadores, duracion_minutos FROM Juegos WHERE precio_centimos BETWEEN ? AND ? AND duracion_minutos <= ? ORDER BY precio_centimos,id ASC",
                new JuegoRowMapper(), desde, hasta, maxMinutos);
        List<Juego> juegos = new ArrayList<>();
        for (JuegoEntity entidad : entidades) {
            juegos.add(JuegoEntityMapper.toDomain(entidad));
        }
        return juegos;
    }

    @Override
    public List<Juego> buscarParaGrupo(int jugadores) {
        List<JuegoEntity> entidades = jdbc.query(
                "SELECT id,nombre,categoria,precio_centimos,min_jugadores,max_jugadores, duracion_minutos FROM Juegos WHERE ? BETWEEN min_jugadores AND max_jugadores ORDER BY duracion_minutos,id ASC",
                new JuegoRowMapper(), jugadores);
        List<Juego> juegos = new ArrayList<>();
        for (JuegoEntity entidad : entidades) {
            juegos.add(JuegoEntityMapper.toDomain(entidad));
        }
        return juegos;
    }

    @Override
    public Optional<Juego> buscarMasCortoDeCategoria(String categoria) {
        List<JuegoEntity> juegosEntity = jdbc.query(
                "SELECT id,nombre,categoria,precio_centimos,min_jugadores,max_jugadores, duracion_minutos FROM Juegos WHERE categoria = ?  ORDER BY duracion_minutos,id ASC LIMIT 1",
                new JuegoRowMapper(), categoria);
        if (juegosEntity.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(JuegoEntityMapper.toDomain(juegosEntity.get(0)));
    }

    @Override
    public List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo) {
        List<ResumenCategoria> entidades = jdbc.query(
                "SELECT categoria, COUNT(*) AS total_juegos FROM juegos GROUP BY categoria HAVING COUNT(*) >= ? ORDER BY total_juegos DESC, categoria",
                new ResumenCategoriaRowMapper(), minimo);

        return entidades;
    }
}
