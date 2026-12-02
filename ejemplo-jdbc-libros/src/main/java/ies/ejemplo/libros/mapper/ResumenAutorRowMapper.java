package ies.ejemplo.libros.mapper;

import ies.ejemplo.libros.model.ResumenAutor;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class ResumenAutorRowMapper implements RowMapper<ResumenAutor> {
    @Override
    public ResumenAutor mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new ResumenAutor(rs.getString("autor"), rs.getLong("total_libros"));
    }
}
