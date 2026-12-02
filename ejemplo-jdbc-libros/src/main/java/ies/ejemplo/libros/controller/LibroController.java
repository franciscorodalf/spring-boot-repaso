package ies.ejemplo.libros.controller;

import ies.ejemplo.libros.controller.api.LibroRequest;
import ies.ejemplo.libros.controller.api.LibroResponse;
import ies.ejemplo.libros.controller.api.ResumenAutorResponse;
import ies.ejemplo.libros.mapper.LibroApiMapper;
import ies.ejemplo.libros.model.Libro;
import ies.ejemplo.libros.service.ILibroService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/libros")
public class LibroController {
    private final ILibroService servicio;

    public LibroController(ILibroService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Listar libros por identificador")
    @ApiResponse(responseCode = "200", description = "Lista de libros, vacía si no hay ninguno")
    @GetMapping
    public List<LibroResponse> listar() {
        return servicio.listar().stream().map(LibroApiMapper::toApi).toList();
    }

    @Operation(summary = "Consultar un libro por identificador")
    @ApiResponse(responseCode = "200", description = "Libro encontrado")
    @ApiResponse(responseCode = "404", description = "No existe un libro con ese id")
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable @Positive long id) {
        Optional<Libro> libro = servicio.buscarPorId(id);
        if (libro.isEmpty()) {
            return ResponseEntity.of(ProblemDetail.forStatus(HttpStatus.NOT_FOUND)).build();
        }
        return ResponseEntity.ok(LibroApiMapper.toApi(libro.get()));
    }

    @Operation(summary = "Crear un libro y devolver su ubicación")
    @ApiResponse(responseCode = "201", description = "Libro creado, con su URL en Location")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @PostMapping
    public ResponseEntity<LibroResponse> crear(@Valid @RequestBody LibroRequest request) {
        Libro creado = servicio.crear(LibroApiMapper.toDomain(request));
        URI uri = URI.create("/api/v1/libros/" + creado.getIdentificador());
        return ResponseEntity.created(uri).body(LibroApiMapper.toApi(creado));
    }

    @Operation(summary = "Actualizar un libro existente")
    @ApiResponse(responseCode = "200", description = "Libro actualizado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe un libro con ese id")
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable @Positive long id, @Valid @RequestBody LibroRequest request) {
        Optional<Libro> libro = servicio.actualizar(id, LibroApiMapper.toDomain(request));
        if (libro.isEmpty()) {
            return ResponseEntity.of(ProblemDetail.forStatus(HttpStatus.NOT_FOUND)).build();
        }
        return ResponseEntity.ok(LibroApiMapper.toApi(libro.get()));
    }

    @Operation(summary = "Eliminar un libro")
    @ApiResponse(responseCode = "204", description = "Libro eliminado")
    @ApiResponse(responseCode = "404", description = "No existe un libro con ese id")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable @Positive long id) {
        if (servicio.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.of(ProblemDetail.forStatus(HttpStatus.NOT_FOUND)).build();
    }

    @Operation(summary = "Buscar libros por parte del título")
    @GetMapping("/busquedas/por-titulo")
    public List<LibroResponse> buscarPorTitulo(
            @RequestParam @NotBlank @Size(max = 120) @Pattern(regexp = "[^%_]*") String texto) {
        return servicio.buscarPorTitulo(texto).stream().map(LibroApiMapper::toApi).toList();
    }

    @Operation(summary = "Buscar libros por intervalo de páginas")
    @GetMapping("/busquedas/por-paginas")
    public List<LibroResponse> buscarPorPaginas(
            @RequestParam @Min(1) @Max(5000) int desde,
            @RequestParam @Min(1) @Max(5000) int hasta) {
        if (desde > hasta) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "desde no puede ser mayor que hasta");
        }
        return servicio.buscarPorPaginas(desde, hasta).stream().map(LibroApiMapper::toApi).toList();
    }

    @Operation(summary = "Encontrar el libro más largo de un autor")
    @GetMapping("/busquedas/mas-largo")
    public ResponseEntity<?> buscarMasLargoDeAutor(@RequestParam @NotBlank @Size(max = 60) String autor) {
        Optional<Libro> libro = servicio.buscarMasLargoDeAutor(autor);
        if (libro.isEmpty()) {
            return ResponseEntity.of(ProblemDetail.forStatus(HttpStatus.NOT_FOUND)).build();
        }
        return ResponseEntity.ok(LibroApiMapper.toApi(libro.get()));
    }

    @Operation(summary = "Contar libros por autor con un mínimo")
    @GetMapping("/busquedas/resumen-autores")
    public List<ResumenAutorResponse> buscarAutoresConMinimoDeLibros(@RequestParam @Min(1) int minimo) {
        return servicio.buscarAutoresConMinimoDeLibros(minimo).stream().map(LibroApiMapper::toApi).toList();
    }
}
