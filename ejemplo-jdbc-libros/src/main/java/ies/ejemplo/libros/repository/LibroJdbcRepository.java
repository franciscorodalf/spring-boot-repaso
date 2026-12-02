package ies.ejemplo.libros.repository;

import ies.ejemplo.libros.mapper.LibroEntityMapper;
import ies.ejemplo.libros.mapper.LibroRowMapper;
import ies.ejemplo.libros.mapper.ResumenAutorRowMapper;
import ies.ejemplo.libros.model.Libro;
import ies.ejemplo.libros.model.NuevoLibro;
import ies.ejemplo.libros.model.ResumenAutor;
import ies.ejemplo.libros.repository.entity.LibroEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class LibroJdbcRepository implements LibroRepository {
    private final JdbcTemplate jdbc;

    public LibroJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Libro> listar() {
        List<LibroEntity> entidades = jdbc.query(
                "SELECT id, titulo, autor, paginas FROM libros ORDER BY id",
                new LibroRowMapper());
        List<Libro> libros = new ArrayList<>();
        for (LibroEntity entidad : entidades) {
            libros.add(LibroEntityMapper.toDomain(entidad));
        }
        return libros;
    }

    @Override
    public Optional<Libro> buscarPorId(long id) {
        List<LibroEntity> entidades = jdbc.query(
                "SELECT id, titulo, autor, paginas FROM libros WHERE id = ?",
                new LibroRowMapper(),
                id);
        if (entidades.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(LibroEntityMapper.toDomain(entidades.get(0)));
    }

    @Override
    public Libro crear(NuevoLibro libro) {
        Long id = jdbc.queryForObject(
                "INSERT INTO libros (titulo, autor, paginas) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                libro.titulo(), libro.autor(), libro.paginas());
        return new Libro(id, libro.titulo(), libro.autor(), libro.paginas());
    }

    @Override
    public boolean actualizar(Libro libro) {
        int filas = jdbc.update(
                "UPDATE libros SET titulo = ?, autor = ?, paginas = ? WHERE id = ?",
                libro.getTitulo(), libro.getAutor(), libro.getPaginas(), libro.getIdentificador());
        return filas == 1;
    }

    @Override
    public boolean eliminar(long id) {
        int filas = jdbc.update(
                "DELETE FROM libros WHERE id = ?",
                id);
        return filas == 1;
    }

    @Override
    public List<Libro> buscarPorTitulo(String texto) {
        List<LibroEntity> entidades = jdbc.query(
                "SELECT id, titulo, autor, paginas FROM libros WHERE titulo LIKE ? ORDER BY titulo, id",
                new LibroRowMapper(),
                "%" + texto + "%");
        List<Libro> libros = new ArrayList<>();
        for (LibroEntity entidad : entidades) {
            libros.add(LibroEntityMapper.toDomain(entidad));
        }
        return libros;
    }

    @Override
    public List<Libro> buscarPorPaginas(int desde, int hasta) {
        List<LibroEntity> entidades = jdbc.query(
                "SELECT id, titulo, autor, paginas FROM libros WHERE paginas BETWEEN ? AND ? ORDER BY paginas, id",
                new LibroRowMapper(),    
                desde, hasta);
        List<Libro> libros = new ArrayList<>();
        for (LibroEntity entidad : entidades) {
            libros.add(LibroEntityMapper.toDomain(entidad));
        }
        return libros;
    }

    @Override
    public Optional<Libro> buscarMasLargoDeAutor(String autor) {
        List<LibroEntity> entidades = jdbc.query(
                "SELECT id, titulo, autor, paginas FROM libros WHERE autor = ? ORDER BY paginas DESC, id LIMIT 1",
                new LibroRowMapper(),
                autor);
        if (entidades.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(LibroEntityMapper.toDomain(entidades.get(0)));
    }

    @Override
    public List<ResumenAutor> buscarAutoresConMinimoDeLibros(int minimo) {
        return jdbc.query(
                "SELECT autor, COUNT(*) AS total_libros FROM libros GROUP BY autor HAVING COUNT(*) >= ? ORDER BY total_libros DESC, autor",
                new ResumenAutorRowMapper(),
                minimo);
    }
}
