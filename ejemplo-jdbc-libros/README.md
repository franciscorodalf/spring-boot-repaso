# Ejemplo JDBC · API REST de libros

Proyecto de ejemplo para repasar JDBC con Spring Boot y SQLite. Tiene las mismas capas que `juegos-jdbc-alumno`, pero con una tabla de libros.

## Arrancar

Desde esta carpeta (la del `pom.xml`):

```bash
mvn clean spring-boot:run
```

Swagger: http://localhost:8080/swagger-ui/index.html

Para volver a la base de datos inicial:

```bash
rm data/libros.sqlite3
sqlite3 data/libros.sqlite3 < data/libros-inicial.sql
```

## Capas

| Paquete | Clases |
|---|---|
| `controller` | `LibroController` |
| `controller.api` | `LibroRequest`, `LibroResponse`, `ResumenAutorResponse` |
| `service` | `ILibroService`, `LibroService` |
| `repository` | `LibroRepository`, `LibroJdbcRepository` |
| `repository.entity` | `LibroEntity` |
| `model` | `Libro`, `NuevoLibro`, `DatosLibro`, `ResumenAutor` |
| `mapper` | `LibroRowMapper`, `ResumenAutorRowMapper`, `LibroEntityMapper`, `LibroDominioMapper`, `LibroApiMapper` |

## Rutas (base `/api/v1/libros`)

| HTTP | Ruta | Respuesta |
|---|---|---|
| GET | `/` | 200 con la lista ordenada por id |
| GET | `/{id}` | 200 o 404 |
| POST | `/` | 201 con `Location`, o 400 |
| PUT | `/{id}` | 200, 400 o 404 |
| DELETE | `/{id}` | 204 o 404 |
| GET | `/busquedas/por-titulo?texto=mar` | 200 con lista (`LIKE`) |
| GET | `/busquedas/por-paginas?desde=150&hasta=300` | 200 con lista (`BETWEEN`); 400 si `desde > hasta` |
| GET | `/busquedas/mas-largo?autor=Ana Ruiz` | 200 o 404 (`ORDER BY ... LIMIT 1`) |
| GET | `/busquedas/resumen-autores?minimo=2` | 200 con lista (`GROUP BY` + `HAVING`) |
