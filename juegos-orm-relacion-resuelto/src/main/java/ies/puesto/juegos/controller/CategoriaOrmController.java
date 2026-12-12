package ies.puesto.juegos.controller;

import ies.puesto.juegos.api.CategoriaResponse;
import ies.puesto.juegos.mapper.CategoriaApiMapper;
import ies.puesto.juegos.model.Categoria;
import ies.puesto.juegos.service.ICategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.constraints.Positive;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/categorias")
public class CategoriaOrmController {

    private final ICategoriaService categoriaService;

    public CategoriaOrmController(@Qualifier("categoriaService") ICategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    @Operation(summary = "Listar categorías por identificador")
    @ApiResponse(responseCode = "200", description = "Lista de categorías, vacía si no hay ninguna")
    public List<CategoriaResponse> listar() {
        List<Categoria> categorias = categoriaService.listar();
        List<CategoriaResponse> categoriasResponse = new ArrayList<>();

        for (Categoria categoria : categorias) {
            categoriasResponse.add(CategoriaApiMapper.toApi(categoria));
        }

        return categoriasResponse;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar una categoría por identificador")
    @ApiResponse(responseCode = "200", description = "Categoría encontrada", content = @Content(schema = @Schema(implementation = CategoriaResponse.class)))
    @ApiResponse(responseCode = "400", description = "El id no es un entero positivo", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "No existe una categoría con ese id", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<?> buscarPorId(
            @Parameter(description = "Identificador de la categoría, entero positivo") @PathVariable("id") @Positive long id) {
        Optional<Categoria> categoria = categoriaService.buscarPorId(id);
        if (categoria.isEmpty()) {
            return ResponseEntity.of(ProblemDetail.forStatus(HttpStatus.NOT_FOUND)).build();
        }
        return ResponseEntity.ok(CategoriaApiMapper.toApi(categoria.get()));
    }
}
