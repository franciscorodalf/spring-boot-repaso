package ies.puesto.discos.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DiscoRequest(
                @NotBlank @Size(max = 120) String titulo,
                @NotBlank @Size(max = 80) String artista,
                @NotBlank @Size(max = 40) String genero,
                @NotNull @Min(1900) @Max(2100) Integer anioPublicacion,
                @NotNull @Min(0) @Max(1000000) Integer precioCentimos,
                @NotNull @Min(1) @Max(100) Integer numCanciones) {
}
