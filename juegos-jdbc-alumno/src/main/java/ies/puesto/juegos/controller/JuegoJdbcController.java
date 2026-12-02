package ies.puesto.juegos.controller;

import ies.puesto.juegos.controller.api.JuegoRequest;
import ies.puesto.juegos.controller.api.JuegoResponse;
import ies.puesto.juegos.controller.api.ResumenCategoriaResponse;
import ies.puesto.juegos.mapper.JuegoApiMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.ResumenCategoria;
import ies.puesto.juegos.service.IJuegoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/v1/juegos")
public class JuegoJdbcController {

    private final IJuegoService servicio;

    public JuegoJdbcController(IJuegoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping()
    @Operation(summary = "Listar juegos por identificador")
    @ApiResponse(responseCode = "200", description = "Listar juegos por identificador ")
    public List<JuegoResponse> listar() {
        List<Juego> juegos = servicio.listar();
        List<JuegoResponse> juegosResponse = new ArrayList<>();

        for (Juego juego : juegos) {
            juegosResponse.add(JuegoApiMapper.toApi(juego));
        }

        return juegosResponse;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un juego por identificador")
    @ApiResponse(responseCode = "200", description = "Juego encontrado")
    @ApiResponse(responseCode = "404", description = "No existe un juego con ese id")
    public ResponseEntity<?> buscarPorId(@PathVariable @Positive long id) {
        Optional<Juego> juego = servicio.buscarPorId(id);
        if (juego.isEmpty()) {
            return ResponseEntity.of(ProblemDetail.forStatus(HttpStatus.NOT_FOUND)).build();
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }

    @PostMapping()
    @Operation(summary = "Crear un juego y devolver su ubicacion")
    @ApiResponse(responseCode = "201", description = "Juego creado")
    public ResponseEntity<JuegoResponse> crear(@Valid @RequestBody JuegoRequest request) {
        if (request.maxJugadores() < request.minJugadores()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El máximo de jugadores no puede ser menor que el mínimo");
        }
        Juego creado = servicio.crear(JuegoApiMapper.toDomain(request));
        URI uri = URI.create("/api/v1/juegos/" + creado.getIdentificador());
        return ResponseEntity.created(uri).body(JuegoApiMapper.toApi(creado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un juego existente")
    @ApiResponse(responseCode = "200", description = "Juego Actualizado")
    @ApiResponse(responseCode = "404", description = "No existe un juego con ese id")
    public ResponseEntity<?> actualizar(@PathVariable @Positive long id, @Valid @RequestBody JuegoRequest request) {
        if (request.maxJugadores() < request.minJugadores()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El máximo de jugadores no puede ser menor que el mínimo");
        }
        Optional<Juego> juego = servicio.actualizar(id, JuegoApiMapper.toDomain(request));
        if (juego.isEmpty()) {
            return ResponseEntity.of(ProblemDetail.forStatus(HttpStatus.NOT_FOUND)).build();
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un juego")
    @ApiResponse(responseCode = "204", description = "juego eliminado")
    @ApiResponse(responseCode = "404", description = "No existe un juego con ese id")
    public ResponseEntity<?> eliminar(@PathVariable @Positive long id) {
        if (servicio.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.of(ProblemDetail.forStatus(HttpStatus.NOT_FOUND)).build();
    }

    @GetMapping("/busquedas/por-nombre")
    @Operation(summary = "Buscar juegos por parte del nombre")
    public List<JuegoResponse> buscarPorNombre(
            @RequestParam @NotBlank @Size(max = 120) @Pattern(regexp = "[^%_]*") String texto) {
        List<Juego> juegos = servicio.buscarPorNombre(texto);
        List<JuegoResponse> juegosResponse = new ArrayList<>();

        for (Juego juego : juegos) {
            juegosResponse.add(JuegoApiMapper.toApi(juego));
        }

        return juegosResponse;
    }

    @GetMapping("/busquedas/por-precio-y-duracion")
    @Operation(summary = "Buscar juegos por intervalo de precio y duracion maxima")
    public List<JuegoResponse> buscarPorPrecioYDuracion(@RequestParam @Min(0) @Max(1000000) int desde,
            @RequestParam @Min(0) @Max(1000000) int hasta,
            @RequestParam @Min(1) @Max(600) int maxMinutos) {
        if (desde > hasta) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "desde no puede ser mayor que hasta");
        }
        List<Juego> juegos = servicio.buscarPorPrecioYDuracion(desde, hasta, maxMinutos);
        List<JuegoResponse> juegosResponse = new ArrayList<>();

        for (Juego juego : juegos) {
            juegosResponse.add(JuegoApiMapper.toApi(juego));
        }

        return juegosResponse;
    }

    @GetMapping("/busquedas/para-grupo")
    @Operation(summary = "Buscar juegos compatibles con un tamaño de grupo")
    public List<JuegoResponse> buscarParaGrupo(@RequestParam @Min(1) @Max(20) int jugadores) {
        List<Juego> juegos = servicio.buscarParaGrupo(jugadores);
        List<JuegoResponse> juegosResponse = new ArrayList<>();

        for (Juego juego : juegos) {
            juegosResponse.add(JuegoApiMapper.toApi(juego));
        }

        return juegosResponse;
    }

    @GetMapping("/busquedas/mas-corto")
    @Operation(summary = "Encontrar el juego mas corto de una categoria")
    public ResponseEntity<?> buscarMasCortoDeCategoria(@RequestParam @NotBlank @Size(max = 60) String categoria) {
        Optional<Juego> juego = servicio.buscarMasCortoDeCategoria(categoria);
        if (juego.isEmpty()) {
            return ResponseEntity.of(ProblemDetail.forStatus(HttpStatus.NOT_FOUND)).build();
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }

    @GetMapping("/busquedas/resumen-categorias")
    @Operation(summary = "Contar juegos por categoria con un minimo")
    public List<ResumenCategoriaResponse> buscarCategoriasConMinimoDeJuegos(@RequestParam @Min(1) int minimo) {
        List<ResumenCategoria> categorias = servicio.buscarCategoriasConMinimoDeJuegos(minimo);
        List<ResumenCategoriaResponse> categoriaResponse = new ArrayList<>();

        for (ResumenCategoria categoria : categorias) {
            categoriaResponse.add(JuegoApiMapper.toApi(categoria));
        }

        return categoriaResponse;
    }

}
