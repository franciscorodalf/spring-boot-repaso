package ies.ejemplo.libros.mapper;

import ies.ejemplo.libros.repository.entity.LibroEntity;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class LibroRowMapper implements RowMapper<LibroEntity> {
    @Override
    public LibroEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new LibroEntity(
                rs.getLong("id"),
                rs.getString("titulo"),
                rs.getString("autor"),
                rs.getInt("paginas"));
    }
}
