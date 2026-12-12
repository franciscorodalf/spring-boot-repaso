package ies.puesto.juegos.mapper;

import ies.puesto.juegos.entity.CategoriaEntity;
import ies.puesto.juegos.model.Categoria;

public final class CategoriaEntityMapper {
    private CategoriaEntityMapper() {
    }

    public static Categoria toDomain(CategoriaEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Categoria(entity.getIdCategoria(), entity.getNombreCategoria(), entity.getDescripcionCategoria());
    }
}
