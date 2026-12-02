package ies.ejemplo.libros.controller.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LibroRequest(
        @NotBlank @Size(max = 120) String titulo,
        @NotBlank @Size(max = 60) String autor,
        @NotNull @Min(1) @Max(5000) Integer paginas) {
}
