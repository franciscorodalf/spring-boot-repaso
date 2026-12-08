package ies.puesto.juegos.repository;

import ies.puesto.juegos.entity.JuegoEntity;
import ies.puesto.juegos.mapper.JuegoDominioMapper;
import ies.puesto.juegos.mapper.JuegoEntityMapper;
import ies.puesto.juegos.mapper.JuegoRowMapper;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository("juegoJdbcRepository")
public class JuegoJdbcRepository implements IJuegoRepository {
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
    public long crear(DatosJuego datos) {
        Long id = jdbc.queryForObject(
                "INSERT INTO juegos (nombre,categoria,precio_centimos,min_jugadores,max_jugadores, duracion_minutos) VALUES (?,?,?,?,?,?) RETURNING id",
                Long.class, datos.nombreSolicitado(), datos.categoriaSolicitada(), datos.precioSolicitado(),
                datos.minJugadoresSolicitado(), datos.maxJugadoresSolicitado(), datos.duracionSolicitada());
        return id;
    }

    @Override
    public Optional<Juego> actualizar(long id, DatosJuego datos) {
        Juego juego = JuegoDominioMapper.aJuego(id, datos);
        JuegoEntity entity = JuegoEntityMapper.toEntity(juego);
        int filas = jdbc.update(
                "UPDATE juegos SET nombre = ?,categoria = ?, precio_centimos = ?, min_jugadores = ?, max_jugadores = ?, duracion_minutos = ? WHERE id = ?",
                entity.getNombreFila(), entity.getCategoriaFila(), entity.getPrecioFila(), entity.getMinJugadoresFila(),
                entity.getMaxJugadoresFila(), entity.getDuracionFila(), entity.getIdFila());
        if (filas == 0) {
            return Optional.empty();
        }
        return Optional.of(juego);
    }

    @Override
    public boolean eliminar(long id) {
         int filas = jdbc.update("DELETE FROM juegos WHERE id = ?", id);
        return filas > 0;
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        List<JuegoEntity> juegosEntity = jdbc.query(
                "SELECT id,nombre,categoria,precio_centimos,min_jugadores,max_jugadores, duracion_minutos FROM Juegos WHERE instr(nombre, ?) > 0 ORDER BY id ASC",
                new JuegoRowMapper(), texto);
        List<Juego> juegos = new ArrayList<>();

        for (JuegoEntity entidad : juegosEntity) {
            juegos.add(JuegoEntityMapper.toDomain(entidad));
        }
        return juegos;
    }

    @Override
    public List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        List<JuegoEntity> juegosEntity = jdbc.query(
                "SELECT id,nombre,categoria,precio_centimos,min_jugadores,max_jugadores, duracion_minutos FROM Juegos WHERE categoria = ? AND duracion_minutos <= ? ORDER BY duracion_minutos ASC, id ASC",
                new JuegoRowMapper(), categoria, maxMinutos);
        List<Juego> juegos = new ArrayList<>();

        for (JuegoEntity entidad : juegosEntity) {
            juegos.add(JuegoEntityMapper.toDomain(entidad));
        }
        return juegos;
    }

    @Override
    public Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos) {
        List<JuegoEntity> juegosEntity = jdbc.query(
                "SELECT id,nombre,categoria,precio_centimos,min_jugadores,max_jugadores, duracion_minutos FROM Juegos WHERE min_jugadores <= ? AND max_jugadores >= ? AND duracion_minutos <= ? ORDER BY precio_centimos ASC, id ASC LIMIT 1",
                new JuegoRowMapper(), jugadores, jugadores, maxMinutos);
        if (juegosEntity.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(JuegoEntityMapper.toDomain(juegosEntity.get(0)));
    }
}
