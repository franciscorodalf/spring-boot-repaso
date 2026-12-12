# Repaso ORM · Catálogo de discos

Completa una API REST con Spring Boot y JPA (Hibernate) sobre un catálogo SQLite. Implementa nueve operaciones: listado, consulta por ID, alta, actualización, borrado y cuatro búsquedas. No se escribe SQL: la tabla se maneja con una entidad y un repositorio de Spring Data JPA.

## 1. Arranca el proyecto

No hay `application.properties`. Escríbelo tú en `src/main/resources/`. La base de datos es `data/discos.sqlite3` y la tabla `discos` ya existe con diez discos: Hibernate no debe crearla ni cambiarla.

```bash
mvn clean spring-boot:run
```

La ruta base es `http://localhost:8080/api/v1/discos`. Swagger UI está en `http://localhost:8080/swagger-ui/index.html`.

Para volver a los datos iniciales, detén la aplicación y copia el respaldo:

```bash
cp data/discos-backup.sqlite3 data/discos.sqlite3
```

También puedes reconstruir la tabla con `sqlite3 data/discos.sqlite3 < data/discos-inicial.sql`.

### Qué está hecho y qué falta

| Hecho | Pendiente |
|---|---|
| `pom.xml`, `DiscosApplication`, la base de datos | `application.properties` |
| `DiscoResponse` y `DatosDisco` | Validaciones de `DiscoRequest` |
| Los atributos de `Disco` y `DiscoEntity` | Anotaciones, constructores, getters y setters de `Disco` y `DiscoEntity` |
| Las interfaces `IDiscoService` e `IDiscoRepository` | `IDiscoJpaRepository`, `DiscoOrmRepository`, `DiscoService`, `DiscoOrmController` y los tres mappers |

## 2. Nombres en cada capa

Los nombres cambian en cada capa. No cambies los nombres ni los tipos de los atributos.

| Columna | `DiscoEntity` | `Disco` | `DatosDisco` | API |
|---|---|---|---|---|
| `id` | `idDisco` | `identificador` | — | `id` |
| `titulo` | `tituloDisco` | `nombre` | `tituloSolicitado` | `titulo` |
| `artista` | `artistaDisco` | `autor` | `artistaSolicitado` | `artista` |
| `genero` | `generoDisco` | `estilo` | `generoSolicitado` | `genero` |
| `anio_publicacion` | `anioDisco` | `anio` | `anioSolicitado` | `anioPublicacion` |
| `precio_centimos` | `precioDisco` | `coste` | `precioSolicitado` | `precioCentimos` |
| `num_canciones` | `cancionesDisco` | `pistas` | `cancionesSolicitadas` | `numCanciones` |

## 3. Contrato HTTP

Las rutas son relativas a `/api/v1/discos`. Usa un entero positivo para `id`.

| Operación | Resultado esperado |
|---|---|
| `GET` en la ruta base | `200` con los discos ordenados por ID ascendente. Si no hay ninguno, `[]`. |
| `GET /{id}` | `200` con el disco. `400` si el ID es inválido. `404` si no existe. |
| `POST` en la ruta base | `201` con el disco guardado, su ID generado y la cabecera `Location`. `400` si el cuerpo es inválido. |
| `PUT /{id}` | `200` con el disco actualizado, con el mismo ID. `400` si el ID o el cuerpo son inválidos. `404` si no existe. |
| `DELETE /{id}` | `204` sin cuerpo. `400` si el ID es inválido. `404` si no existe. |
| `GET /busquedas/titulo` | `200` con los discos que coinciden o `[]`. `400` si el filtro falta o es inválido. |
| `GET /busquedas/genero-y-anios` | `200` con los discos que coinciden o `[]`. `400` si falta un filtro o es inválido. |
| `GET /busquedas/mas-barato-de-artista` | `200` con el disco elegido. `400` si el filtro falta o es inválido. `404` si ningún disco cumple el filtro. |
| `GET /busquedas/minimo-canciones` | `200` con los discos que coinciden o `[]`. `400` si el filtro falta o es inválido. |

Los `404` se devuelven con `ProblemDetail`.

### Cuerpo del alta y la actualización

Los seis campos son obligatorios.

| Campo JSON | Valores válidos |
|---|---|
| `titulo` | Cadena de hasta 120 caracteres con al menos un carácter que no sea espacio. |
| `artista` | Cadena de hasta 80 caracteres con al menos un carácter que no sea espacio. |
| `genero` | Cadena de hasta 40 caracteres con al menos un carácter que no sea espacio. |
| `anioPublicacion` | Entero de 1900 a 2100. |
| `precioCentimos` | Entero de 0 a 1 000 000. |
| `numCanciones` | Entero de 1 a 100. |

```json
{
  "titulo": "Luces del Sur",
  "artista": "Aurora Vega",
  "genero": "Pop",
  "anioPublicacion": 2023,
  "precioCentimos": 1699,
  "numCanciones": 11
}
```

### Discos cuyo título contiene un texto

`GET /busquedas/titulo?texto=...` · `texto`: hasta 120 caracteres, no vacío.

Busca el texto en cualquier posición del título, sin distinguir mayúsculas de minúsculas. Los caracteres `%` y `_` se tratan como texto. Ordena por ID ascendente.

### Discos de un género entre dos años

`GET /busquedas/genero-y-anios?genero=...&desde=...&hasta=...` · `genero`: hasta 40 caracteres, no vacío · `desde` y `hasta`: de 1900 a 2100.

Discos del género exacto (distingue mayúsculas) publicados entre `desde` y `hasta`, los dos incluidos. Si `desde` es mayor que `hasta`, `400`. Ordena por año ascendente y, si empatan, por ID ascendente.

### Disco más barato de un artista

`GET /busquedas/mas-barato-de-artista?artista=...` · `artista`: hasta 80 caracteres, no vacío.

Entre los discos del artista exacto, devuelve el de menor precio. Si empatan, el de menor ID. La consulta debe traer como máximo una fila.

### Discos con un mínimo de canciones

`GET /busquedas/minimo-canciones?minimo=...` · `minimo`: de 1 a 100.

Discos con `minimo` canciones o más. Ordena por número de canciones descendente y, si empatan, por ID ascendente.

## 4. Implementación

- **Configuración.** Escribe `application.properties` para conectar con `data/discos.sqlite3` usando el dialecto de SQLite. Hibernate no debe crear, borrar ni cambiar tablas.
- **Entidad.** Convierte `DiscoEntity` en una entidad JPA enlazada con la tabla `discos`. Enlaza cada atributo con su columna. El ID lo genera SQLite. Añade lo que JPA necesita para crear la entidad y leer y escribir sus atributos.
- **Repositorio JPA.** `IDiscoJpaRepository` hereda de `JpaRepository` con la entidad y el tipo de su ID. Spring crea su implementación.
- **Repositorio ORM.** `DiscoOrmRepository` implementa `IDiscoRepository` usando `IDiscoJpaRepository` y los mappers. No usa `JdbcTemplate` ni `RowMapper`.
- **Consultas.** El listado y las tres primeras búsquedas se hacen con métodos derivados del nombre (`findBy...`). La búsqueda de canciones se hace con `@Query` en JPQL. El filtrado, el orden, los desempates y la fila única los resuelve la base de datos, no Java.
- **Componentes e inyección.** Registra el servicio con `@Service` y el repositorio con `@Repository`. Inyecta las dependencias por constructor.
- **Contratos de retorno.** `List<Disco>` para el listado y las búsquedas de varios discos. `Optional<Disco>` para la consulta por ID, la actualización y el más barato. El alta devuelve el disco con su ID generado. El borrado devuelve `true` si se eliminó el disco.
- **Conversiones.** Completa `DiscoApiMapper`, `DiscoDominioMapper` y `DiscoEntityMapper`. Añade a `Disco` los atributos `final`, el constructor completo y los getters.
- **Controlador.** Completa `DiscoOrmController`. Valida el ID, los parámetros de búsqueda y el cuerpo. Comprueba también que `desde` no sea mayor que `hasta`.
- **Documentación.** Documenta cada ruta en Swagger/OpenAPI, y `IDiscoService` e `IDiscoRepository` con Javadoc.

## 5. Casos de comprobación

Ejecuta las búsquedas sobre los datos iniciales. Para el alta, la actualización y el borrado, usa el ID que devuelva el alta.

| Petición relativa | Resultado esperado |
|---|---|
| `GET` en la ruta base | `200` con los diez discos, ordenados por ID del 1 al 10. |
| `GET /4` | `200` con **Viento Azul**. |
| `GET /9999` | `404`. |
| `POST` con el cuerpo del ejemplo | `201` con el disco y su ID. Al consultar ese ID salen los mismos datos. |
| `PUT /{id}` sobre el disco creado, con precio 1499 | `200`, mismo ID y precio 1499. Al consultarlo sale el disco actualizado. |
| `PUT /9999` con cuerpo válido | `404`. |
| `DELETE /{id}` sobre el disco creado | `204` sin cuerpo. Al consultarlo o borrarlo otra vez, `404`. |
| `GET /0`, `PUT /0` con cuerpo válido y `DELETE /0` | `400` en cada caso. |
| `POST` con `titulo` `" "`, con `anioPublicacion` 1800 o sin `anioPublicacion` | `400`. |
| `GET /busquedas/titulo?texto=Luces` | `200` con **1, 6**. |
| `GET /busquedas/titulo?texto=luces` | `200` con **1, 6**. |
| `GET /busquedas/titulo?texto=%25` | `200` con `[]`. El valor recibido es el carácter `%`. |
| `GET /busquedas/titulo?texto=%20` | `400`. El valor recibido es un espacio. |
| `GET /busquedas/genero-y-anios?genero=Rock&desde=1970&hasta=1979` | `200` con **3, 8, 2, 9**. El 3 y el 8 empatan en 1974. El 9 está justo en el límite. |
| `GET /busquedas/genero-y-anios?genero=rock&desde=1970&hasta=1979` | `200` con `[]`. |
| `GET /busquedas/genero-y-anios?genero=Rock&desde=1980&hasta=1970` | `400`. |
| `GET /busquedas/mas-barato-de-artista?artista=Los%20Cometas` | `200` con el ID **3**, que empata en precio con el **5**. |
| `GET /busquedas/mas-barato-de-artista?artista=voltio` | `404`. |
| `GET /busquedas/minimo-canciones?minimo=12` | `200` con **6, 1, 8**. El 1 y el 8 empatan con 12 canciones. |
| `GET /busquedas/minimo-canciones?minimo=15` | `200` con `[]`. |
| `GET /busquedas/minimo-canciones?minimo=0` | `400`. |

## 6. Rúbrica

### Funcionamiento · 8,50 puntos

| Parte | Criterios | Puntos |
|---|---|---:|
| Entidad y repositorio JPA | Entidad enlazada con la tabla y sus columnas (0,50), ID generado por SQLite (0,25), Hibernate no cambia la tabla (0,25). | 1,00 |
| Listado | Datos y `200` (0,25), orden por ID en la consulta (0,25). | 0,50 |
| Consulta por ID | Disco correcto y `200` (0,25), casos `400` y `404` (0,25). | 0,50 |
| Alta | Disco guardado en SQLite (0,50), `201` con el disco y su ID (0,25), validación (0,25). | 1,00 |
| Actualización | Cambios guardados con el mismo ID y `200` (0,75), casos `400` y `404` (0,25). | 1,00 |
| Borrado | Disco eliminado y `204` sin cuerpo (0,50), casos `400` y `404` (0,25). | 0,75 |
| Búsqueda por título | Método derivado que busca el texto literal (0,50), orden y casos `400` y lista vacía (0,25). | 0,75 |
| Búsqueda por género y años | Método derivado con los dos límites incluidos (0,50), orden y desempate (0,25), casos `400` y lista vacía (0,25). | 1,00 |
| Más barato de un artista | Método derivado que trae una sola fila (0,50), precio y desempate (0,25), casos `400` y `404` (0,25). | 1,00 |
| Mínimo de canciones | `@Query` en JPQL con parámetro (0,50), orden y desempate (0,25), casos `400` y lista vacía (0,25). | 1,00 |
| **Total** | | **8,50** |

### Documentación · 1,50 puntos

Se comprueban tres elementos por operación: Swagger/OpenAPI, Javadoc en `IDiscoService` y Javadoc en `IDiscoRepository`. La nota es 1,50 multiplicado por los elementos correctos y dividido entre 27.
