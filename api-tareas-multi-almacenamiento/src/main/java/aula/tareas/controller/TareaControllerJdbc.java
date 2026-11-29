package aula.tareas.controller;

import aula.tareas.api.TareaRequest;
import aula.tareas.api.TareaResponse;
import aula.tareas.mapper.TareaMapperApi;
import aula.tareas.modelo.Tarea;
import aula.tareas.service.ITareaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@Tag(name = "JDBC", description = "Tareas guardadas en SQLite escribiendo el SQL con JdbcTemplate")
@RestController
@RequestMapping("/api/jdbc/tareas")
public class TareaControllerJdbc {
    private final ITareaService servicio;

    public TareaControllerJdbc(@Qualifier("tareaServiceJdbc") ITareaService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Listar todas las tareas")
    @ApiResponse(responseCode = "200", description = "Lista de tareas, vacía si no hay ninguna")
    @GetMapping
    public List<TareaResponse> listar() {
        return servicio.listar().stream().map(TareaMapperApi::toResponse).toList();
    }

    @Operation(summary = "Buscar una tarea por su id")
    @ApiResponse(responseCode = "200", description = "Tarea encontrada")
    @ApiResponse(responseCode = "404", description = "No existe ninguna tarea con ese id")
    @GetMapping("/{id}")
    public ResponseEntity<TareaResponse> buscar(@PathVariable long id) {
        return ResponseEntity.of(servicio.buscar(id).map(TareaMapperApi::toResponse));
    }

    @Operation(summary = "Crear una tarea")
    @ApiResponse(responseCode = "201", description = "Tarea creada, con su URL en la cabecera Location")
    @ApiResponse(responseCode = "400", description = "El título está vacío")
    @PostMapping
    public ResponseEntity<TareaResponse> crear(@Valid @RequestBody TareaRequest request) {
        Tarea tareaCreada = servicio.crear(request);
        URI uri = URI.create("/api/jdbc/tareas/" + tareaCreada.identificador());
        return ResponseEntity.created(uri).body(TareaMapperApi.toResponse(tareaCreada));
    }

    @Operation(summary = "Cambiar el título de una tarea")
    @ApiResponse(responseCode = "200", description = "Tarea actualizada")
    @ApiResponse(responseCode = "400", description = "El título está vacío")
    @ApiResponse(responseCode = "404", description = "No existe ninguna tarea con ese id")
    @PutMapping("/{id}")
    public ResponseEntity<TareaResponse> actualizar(@PathVariable long id, @Valid @RequestBody TareaRequest request) {
        return ResponseEntity.of(servicio.actualizar(id, request).map(TareaMapperApi::toResponse));
    }

    @Operation(summary = "Eliminar una tarea")
    @ApiResponse(responseCode = "204", description = "Tarea eliminada")
    @ApiResponse(responseCode = "404", description = "No existe ninguna tarea con ese id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable long id) {
        boolean borrado = servicio.eliminar(id);
        if (borrado) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
