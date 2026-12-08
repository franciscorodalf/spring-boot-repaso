package ies.puesto.juegos.controller;

import ies.puesto.juegos.api.JuegoRequest;
import ies.puesto.juegos.api.JuegoResponse;
import ies.puesto.juegos.mapper.JuegoApiMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.service.IJuegoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/juegos")
public class JuegoJdbcController {

    private final IJuegoService juegoService;


    public JuegoJdbcController( @Qualifier("juegoService") IJuegoService juegoService) {
        this.juegoService = juegoService;
    }

    @GetMapping
    @Operation(summary = "Listar juegos por identificador", description = "Devuelve todos los juegos ordenados por id ascendente")
    @ApiResponse(responseCode = "200", description = "Lista de juegos, vacía si no hay ninguno")
    public List<JuegoResponse> listar() {
        List<Juego> juegos = juegoService.listar();
        List<JuegoResponse> juegosResponse = new ArrayList<>();

        for (Juego juego : juegos) {
            juegosResponse.add(JuegoApiMapper.toApi(juego));
        }

        return juegosResponse;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un juego por identificador")
    @ApiResponse(responseCode = "200", description = "Juego encontrado", content = @Content(schema = @Schema(implementation = JuegoResponse.class)))
    @ApiResponse(responseCode = "400", description = "El id no es un entero positivo", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "No existe un juego con ese id", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<?> buscarPorId(
            @Parameter(description = "Identificador del juego, entero positivo") @PathVariable("id") @Positive long id) {
        Optional<Juego> juego = juegoService.buscarPorId(id);
        if (juego.isEmpty()) {
            return ResponseEntity.of(ProblemDetail.forStatus(HttpStatus.NOT_FOUND)).build();
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }

    @PostMapping
    @Operation(summary = "Crear un juego y devolver su ubicación")
    @ApiResponse(responseCode = "201", description = "Juego creado con su id generado y su URL en Location", content = @Content(schema = @Schema(implementation = JuegoResponse.class)))
    @ApiResponse(responseCode = "400", description = "Cuerpo no válido o mínimo de jugadores mayor que el máximo", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<JuegoResponse> crear(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Datos completos del juego") @Valid @RequestBody JuegoRequest request) {
        if (request.maxJugadores() < request.minJugadores()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El máximo de jugadores no puede ser menor que el mínimo");
        }
        Juego creado = juegoService.crear(JuegoApiMapper.toDomain(request));
        URI uri = URI.create("/api/v1/juegos/" + creado.getIdentificador());
        return ResponseEntity.created(uri).body(JuegoApiMapper.toApi(creado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un juego existente")
    @ApiResponse(responseCode = "200", description = "Juego actualizado con el mismo id", content = @Content(schema = @Schema(implementation = JuegoResponse.class)))
    @ApiResponse(responseCode = "400", description = "Id o cuerpo no válidos, o mínimo de jugadores mayor que el máximo", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "No existe un juego con ese id", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<?> actualizar(
            @Parameter(description = "Identificador del juego, entero positivo") @PathVariable("id") @Positive long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Datos completos del juego") @Valid @RequestBody JuegoRequest request) {
        if (request.maxJugadores() < request.minJugadores()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El máximo de jugadores no puede ser menor que el mínimo");
        }
        Optional<Juego> juego = juegoService.actualizar(id, JuegoApiMapper.toDomain(request));
        if (juego.isEmpty()) {
            return ResponseEntity.of(ProblemDetail.forStatus(HttpStatus.NOT_FOUND)).build();
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un juego")
    @ApiResponse(responseCode = "204", description = "Juego eliminado, sin cuerpo", content = @Content)
    @ApiResponse(responseCode = "400", description = "El id no es un entero positivo", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "No existe un juego con ese id", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<?> eliminar(
            @Parameter(description = "Identificador del juego, entero positivo") @PathVariable("id") @Positive long id) {
        if (juegoService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.of(ProblemDetail.forStatus(HttpStatus.NOT_FOUND)).build();
    }

    @GetMapping("/busquedas/nombre")
    @Operation(summary = "Buscar juegos cuyo nombre contiene un texto", description = "Coincidencia literal que distingue mayúsculas, minúsculas y tildes, ordenada por id ascendente")
    @ApiResponse(responseCode = "200", description = "Juegos que coinciden, vacía si no hay ninguno")
    @ApiResponse(responseCode = "400", description = "Falta el texto o no es válido", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public List<JuegoResponse> buscarPorNombre(
            @Parameter(description = "Texto a buscar en el nombre, hasta 120 caracteres y no vacío") @RequestParam("texto") @NotBlank @Size(max = 120) String texto) {
        List<Juego> juegos = juegoService.buscarPorNombre(texto);
        List<JuegoResponse> juegosResponse = new ArrayList<>();

        for (Juego juego : juegos) {
            juegosResponse.add(JuegoApiMapper.toApi(juego));
        }

        return juegosResponse;
    }

    @GetMapping("/busquedas/categoria-y-duracion")
    @Operation(summary = "Buscar juegos por categoría y duración máxima", description = "Ordenados por duración ascendente y, si empatan, por id ascendente")
    @ApiResponse(responseCode = "200", description = "Juegos que coinciden, vacía si no hay ninguno")
    @ApiResponse(responseCode = "400", description = "Falta un filtro o no es válido", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public List<JuegoResponse> buscarPorCategoriaYDuracion(
            @Parameter(description = "Categoría exacta, hasta 60 caracteres y no vacía") @RequestParam("categoria") @NotBlank @Size(max = 60) String categoria,
            @Parameter(description = "Duración máxima en minutos, de 1 a 600") @RequestParam("maxMinutos") @Min(1) @Max(600) int maxMinutos) {
        List<Juego> juegos = juegoService.buscarPorCategoriaYDuracion(categoria, maxMinutos);
        List<JuegoResponse> juegosResponse = new ArrayList<>();

        for (Juego juego : juegos) {
            juegosResponse.add(JuegoApiMapper.toApi(juego));
        }

        return juegosResponse;
    }

    @GetMapping("/busquedas/mas-barato-para-grupo")
    @Operation(summary = "Encontrar el juego más barato para un grupo", description = "Entre los juegos que admiten al grupo y no superan la duración máxima, el de menor precio y, si empatan, el de menor id")
    @ApiResponse(responseCode = "200", description = "Juego encontrado", content = @Content(schema = @Schema(implementation = JuegoResponse.class)))
    @ApiResponse(responseCode = "400", description = "Falta un filtro o no es válido", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Ningún juego cumple los filtros", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<?> buscarMasBaratoParaGrupo(
            @Parameter(description = "Número de jugadores del grupo, de 1 a 20") @RequestParam("jugadores") @Min(1) @Max(20) int jugadores,
            @Parameter(description = "Duración máxima en minutos, de 1 a 600") @RequestParam("maxMinutos") @Min(1) @Max(600) int maxMinutos) {
        Optional<Juego> juego = juegoService.buscarMasBaratoParaGrupo(jugadores, maxMinutos);
        if (juego.isEmpty()) {
            return ResponseEntity.of(ProblemDetail.forStatus(HttpStatus.NOT_FOUND)).build();
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }
}
