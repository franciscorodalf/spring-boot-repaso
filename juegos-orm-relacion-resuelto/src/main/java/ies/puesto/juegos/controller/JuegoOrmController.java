package ies.puesto.juegos.controller;

import ies.puesto.juegos.api.JuegoRequest;
import ies.puesto.juegos.api.JuegoResponse;
import ies.puesto.juegos.api.ResumenCategoriaResponse;
import ies.puesto.juegos.mapper.JuegoApiMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.ResumenCategoria;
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
public class JuegoOrmController {

    private final IJuegoService juegoService;

    public JuegoOrmController(@Qualifier("juegoService") IJuegoService juegoService) {
        this.juegoService = juegoService;
    }

    @GetMapping
    @Operation(summary = "Listar juegos por identificador", description = "Devuelve todos los juegos con su categoría, ordenados por id ascendente")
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
    @ApiResponse(responseCode = "404", description = "No existe la categoría indicada", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<?> crear(@Valid @RequestBody JuegoRequest request) {
        if (request.maxJugadores() < request.minJugadores()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El máximo de jugadores no puede ser menor que el mínimo");
        }
        Optional<Juego> creado = juegoService.crear(JuegoApiMapper.toDomain(request));
        if (creado.isEmpty()) {
            return ResponseEntity.of(ProblemDetail.forStatus(HttpStatus.NOT_FOUND)).build();
        }
        URI uri = URI.create("/api/v1/juegos/" + creado.get().getIdentificador());
        return ResponseEntity.created(uri).body(JuegoApiMapper.toApi(creado.get()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un juego existente")
    @ApiResponse(responseCode = "200", description = "Juego actualizado con el mismo id", content = @Content(schema = @Schema(implementation = JuegoResponse.class)))
    @ApiResponse(responseCode = "400", description = "Id o cuerpo no válidos, o mínimo de jugadores mayor que el máximo", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "No existe el juego o la categoría indicada", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<?> actualizar(
            @Parameter(description = "Identificador del juego, entero positivo") @PathVariable("id") @Positive long id,
            @Valid @RequestBody JuegoRequest request) {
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
    @Operation(summary = "Buscar juegos cuyo nombre contiene un texto", description = "En SQLite no distingue mayúsculas de minúsculas. Ordenados por id ascendente")
    @ApiResponse(responseCode = "200", description = "Juegos que coinciden, vacía si no hay ninguno")
    @ApiResponse(responseCode = "400", description = "Falta el texto o no es válido", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public List<JuegoResponse> buscarPorNombre(
            @Parameter(description = "Texto a buscar en el nombre, de 1 a 120 caracteres") @RequestParam("texto") @NotBlank @Size(max = 120) String texto) {
        List<Juego> juegos = juegoService.buscarPorNombre(texto);
        List<JuegoResponse> juegosResponse = new ArrayList<>();

        for (Juego juego : juegos) {
            juegosResponse.add(JuegoApiMapper.toApi(juego));
        }

        return juegosResponse;
    }

    @GetMapping("/busquedas/categoria")
    @Operation(summary = "Buscar juegos por el nombre de su categoría", description = "Nombre exacto de la categoría. Ordenados por id ascendente")
    @ApiResponse(responseCode = "200", description = "Juegos de esa categoría, vacía si no hay ninguno")
    @ApiResponse(responseCode = "400", description = "Falta el nombre o no es válido", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public List<JuegoResponse> buscarPorCategoria(
            @Parameter(description = "Nombre exacto de la categoría, de 1 a 60 caracteres") @RequestParam("nombre") @NotBlank @Size(max = 60) String nombre) {
        List<Juego> juegos = juegoService.buscarPorCategoria(nombre);
        List<JuegoResponse> juegosResponse = new ArrayList<>();

        for (Juego juego : juegos) {
            juegosResponse.add(JuegoApiMapper.toApi(juego));
        }

        return juegosResponse;
    }

    @GetMapping("/busquedas/precio-y-duracion")
    @Operation(summary = "Buscar juegos por intervalo de precio y duración máxima", description = "Precio entre mínimo y máximo, los dos incluidos. Ordenados por precio y, si empatan, por id")
    @ApiResponse(responseCode = "200", description = "Juegos que coinciden, vacía si no hay ninguno")
    @ApiResponse(responseCode = "400", description = "Falta un filtro, no es válido o el mínimo es mayor que el máximo", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public List<JuegoResponse> buscarPorPrecioYDuracion(
            @Parameter(description = "Precio mínimo en céntimos, de 0 a 1000000") @RequestParam("minimo") @Min(0) @Max(1_000_000) int minimo,
            @Parameter(description = "Precio máximo en céntimos, de 0 a 1000000") @RequestParam("maximo") @Min(0) @Max(1_000_000) int maximo,
            @Parameter(description = "Duración máxima en minutos, de 1 a 600") @RequestParam("duracionMaxima") @Min(1) @Max(600) int duracionMaxima) {
        if (minimo > maximo) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El precio mínimo no puede ser mayor que el máximo");
        }
        List<Juego> juegos = juegoService.buscarPorPrecioYDuracion(minimo, maximo, duracionMaxima);
        List<JuegoResponse> juegosResponse = new ArrayList<>();

        for (Juego juego : juegos) {
            juegosResponse.add(JuegoApiMapper.toApi(juego));
        }

        return juegosResponse;
    }

    @GetMapping("/busquedas/para-grupo")
    @Operation(summary = "Buscar juegos compatibles con un tamaño de grupo", description = "Juegos con mínimo de jugadores menor o igual y máximo mayor o igual que el grupo. Ordenados por id")
    @ApiResponse(responseCode = "200", description = "Juegos que admiten al grupo, vacía si no hay ninguno")
    @ApiResponse(responseCode = "400", description = "Falta el número de jugadores o no es válido", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public List<JuegoResponse> buscarParaGrupo(
            @Parameter(description = "Número de jugadores del grupo, de 1 a 20") @RequestParam("jugadores") @Min(1) @Max(20) int jugadores) {
        List<Juego> juegos = juegoService.buscarParaGrupo(jugadores);
        List<JuegoResponse> juegosResponse = new ArrayList<>();

        for (Juego juego : juegos) {
            juegosResponse.add(JuegoApiMapper.toApi(juego));
        }

        return juegosResponse;
    }

    @GetMapping("/busquedas/mas-corto")
    @Operation(summary = "Encontrar el juego más corto de una categoría", description = "El de menor duración y, si empatan, el de menor id")
    @ApiResponse(responseCode = "200", description = "Juego encontrado", content = @Content(schema = @Schema(implementation = JuegoResponse.class)))
    @ApiResponse(responseCode = "400", description = "Falta el id de la categoría o no es válido", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "La categoría no existe o no tiene juegos", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<?> buscarMasCortoDeCategoria(
            @Parameter(description = "Identificador de la categoría, entero positivo") @RequestParam("categoriaId") @Positive long categoriaId) {
        Optional<Juego> juego = juegoService.buscarMasCortoDeCategoria(categoriaId);
        if (juego.isEmpty()) {
            return ResponseEntity.of(ProblemDetail.forStatus(HttpStatus.NOT_FOUND)).build();
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }

    @GetMapping("/busquedas/contar")
    @Operation(summary = "Contar los juegos de una categoría", description = "Devuelve 0 si la categoría no existe o no tiene juegos")
    @ApiResponse(responseCode = "200", description = "Número de juegos")
    @ApiResponse(responseCode = "400", description = "Falta el id de la categoría o no es válido", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public long contarDeCategoria(
            @Parameter(description = "Identificador de la categoría, entero positivo") @RequestParam("categoriaId") @Positive long categoriaId) {
        return juegoService.contarDeCategoria(categoriaId);
    }

    @GetMapping("/busquedas/resumen-categorias")
    @Operation(summary = "Contar juegos por categoría con un mínimo", description = "Categorías con al menos ese número de juegos. Ordenadas por total descendente y, si empatan, por nombre")
    @ApiResponse(responseCode = "200", description = "Resumen por categoría, vacío si ninguna llega al mínimo")
    @ApiResponse(responseCode = "400", description = "Falta el mínimo o no es válido", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public List<ResumenCategoriaResponse> resumirCategorias(
            @Parameter(description = "Mínimo de juegos por categoría, de 1 a 100") @RequestParam("minimo") @Min(1) @Max(100) int minimo) {
        List<ResumenCategoria> resumenes = juegoService.resumirCategorias(minimo);
        List<ResumenCategoriaResponse> resumenesResponse = new ArrayList<>();

        for (ResumenCategoria resumen : resumenes) {
            resumenesResponse.add(JuegoApiMapper.toApi(resumen));
        }

        return resumenesResponse;
    }
}
