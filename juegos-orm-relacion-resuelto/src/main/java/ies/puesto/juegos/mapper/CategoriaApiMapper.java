package ies.puesto.juegos.mapper;

import ies.puesto.juegos.api.CategoriaResponse;
import ies.puesto.juegos.model.Categoria;

public final class CategoriaApiMapper {
    private CategoriaApiMapper() {
    }

    public static CategoriaResponse toApi(Categoria categoria) {
        if (categoria == null) {
            return null;
        }
        return new CategoriaResponse(categoria.getIdentificador(), categoria.getNombre(), categoria.getDescripcion());
    }
}
