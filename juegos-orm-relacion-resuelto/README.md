# Juegos de mesa con ORM y relación (resuelto)

API REST de juegos de mesa hecha con **Spring Data JPA (Hibernate)** sobre **SQLite**.
Cada juego pertenece a una categoría: la tabla `juegos` tiene la columna `categoria_id`, que apunta a `categorias(id)`.
En Java eso es un `@ManyToOne` de `JuegoEntity` a `CategoriaEntity`.

Es la misma API que `juegos-jdbc-crud-fran`, pero hecha con ORM y con la categoría en su propia tabla.
Está entera y probada, para leerla y repasar.

## Cómo arrancarla

```bash
mvn spring-boot:run
```

- API: `http://localhost:8080/api/v1/juegos`
- Swagger: `http://localhost:8080/swagger-ui.html`
- Para volver a los datos iniciales: `cp data/juegos-backup.sqlite3 data/juegos.sqlite3`

En la consola sale el SQL que genera Hibernate para cada método (`spring.jpa.show-sql=true`).
Es la mejor forma de ver qué hace por dentro cada método derivado.

## Las tablas

```text
categorias                      juegos
-----------                     ------
id           <──────────────    categoria_id
nombre                          id
descripcion                     nombre
                                precio_centimos
                                min_jugadores
                                max_jugadores
                                duracion_minutos
```

| id | Categoría | Juegos |
|---|---|---|
| 1 | Estrategia | 1, 2, 8, 10 |
| 2 | Cooperativo | 3, 4 |
| 3 | Familiar | 5, 6, 9 |
| 4 | Deducción | 7 |
| 5 | Party | ninguno |

El SQL completo está en `data/juegos-inicial.sql`.

## Recorrido de una petición

```text
JSON ─> JuegoRequest ─> DatosJuego ─> JuegoEntity ─> tabla
                                                       │
JSON <─ JuegoResponse <─ Juego <─────── JuegoEntity <──┘
```

| Capa | Paquete | Qué hace |
|---|---|---|
| Controlador | `controller` | Recibe la petición, valida, llama al servicio y elige el código HTTP |
| Servicio | `service` | Llama al repositorio. Aquí no hay reglas extra |
| Repositorio "adaptador" | `repository/JuegoOrmRepository` | Usa los repositorios JPA y pasa de entidad a dominio con los mappers |
| Repositorio JPA | `repository/IJuegoJpaRepository` | Interfaz: Spring escribe el SQL a partir del nombre o de `@Query` |
| Entidad | `entity` | Clase con las anotaciones que la unen a la tabla |

## Los nombres cambian en cada capa

Como en el examen, cada capa llama distinto al mismo dato. Los mappers los pasan de una a otra.

| JSON (`api`) | `DatosJuego` | `Juego` (dominio) | `JuegoEntity` | Columna |
|---|---|---|---|---|
| `id` | | `identificador` | `idFila` | `id` |
| `nombre` | `nombreSolicitado` | `titulo` | `nombreFila` | `nombre` |
| `precioCentimos` | `precioSolicitado` | `costeEnCentimos` | `precioFila` | `precio_centimos` |
| `minJugadores` | `minJugadoresSolicitado` | `jugadoresMinimos` | `minJugadoresFila` | `min_jugadores` |
| `maxJugadores` | `maxJugadoresSolicitado` | `jugadoresMaximos` | `maxJugadoresFila` | `max_jugadores` |
| `duracionMinutos` | `duracionSolicitada` | `minutosDePartida` | `duracionFila` | `duracion_minutos` |
| `categoriaId` (entrada) | `categoriaSolicitada` | `categoria` (objeto `Categoria`) | `categoriaFila` (objeto `CategoriaEntity`) | `categoria_id` |
| `categoriaId` + `categoria` (salida) | | `categoria.getIdentificador()` + `categoria.getNombre()` | | |

En los métodos derivados y en JPQL se usan los nombres de la **entidad** (`nombreFila`, `categoriaFila`), nunca los de la columna.

## Qué mirar en cada archivo

### `application.properties`

| Línea | Para qué |
|---|---|
| `spring.datasource.url=jdbc:sqlite:data/juegos.sqlite3` | Dónde está la base de datos |
| `spring.datasource.driver-class-name=org.sqlite.JDBC` | El driver de SQLite |
| `spring.datasource.hikari.maximum-pool-size=1` | SQLite trabaja mejor con una sola conexión |
| `spring.datasource.hikari.connection-init-sql=PRAGMA foreign_keys=ON` | SQLite no comprueba las claves foráneas si no se activan |
| `spring.jpa.database-platform=org.hibernate.community.dialect.SQLiteDialect` | Cómo tiene que escribir Hibernate el SQL para SQLite |
| `spring.jpa.hibernate.ddl-auto=none` | Hibernate no crea ni cambia tablas: ya existen |
| `spring.jpa.show-sql=true` | Enseña en la consola el SQL de cada consulta |
| `spring.mvc.problemdetails.enabled=true` | Los errores 400 salen con el mismo formato que `ProblemDetail` |

### Entidades (`entity`)

- `@Entity` + `@Table(name = "juegos")`: esta clase es la tabla `juegos`.
- `@Id` + `@GeneratedValue(strategy = GenerationType.IDENTITY)`: el id lo pone la base de datos.
- `@Column(name = "precio_centimos")`: en cada atributo cuyo nombre no coincide con la columna.
- La relación:

  ```java
  @ManyToOne
  @JoinColumn(name = "categoria_id")
  private CategoriaEntity categoriaFila;
  ```

  - `@ManyToOne`: muchos juegos tienen una misma categoría.
  - `@JoinColumn`: la columna de `juegos` que guarda el id de la categoría.
  - El atributo es un `CategoriaEntity` entero, no un `Long`. Al leer un juego, Hibernate trae también su categoría.
- El constructor vacío es obligatorio: Hibernate lo usa para crear el objeto antes de rellenarlo. Puede ser `protected`.
- Los atributos no son `final`, porque Hibernate los rellena después de crear el objeto.
- El id es `Long`, no `long`. Si vale `null`, `save` hace un INSERT. Si tiene valor, hace un UPDATE.

### Mappers (`mapper`)

- `JuegoEntityMapper.toEntity(datos, categoria)`: para crear. Pone `null` en el id.
- `JuegoEntityMapper.toEntity(id, datos, categoria)`: para actualizar. Pone el id del juego que se cambia.
- Los dos reciben la `CategoriaEntity` ya buscada, porque `DatosJuego` solo trae su id.
- `JuegoEntityMapper.toDomain` llama a `CategoriaEntityMapper.toDomain` para pasar también la categoría.
- No hay `JuegoDominioMapper`. En JDBC hacía falta para montar el `Juego` con el id generado. Aquí `save` ya devuelve la entidad con su id.

### Repositorio JPA (`IJuegoJpaRepository`)

`JpaRepository<JuegoEntity, Long>`: el segundo tipo es el tipo del id de la entidad.
Ya trae hechos `findById`, `existsById`, `save` y `deleteById`.

| Método | Tipo | SQL que genera (más o menos) |
|---|---|---|
| `findAllByOrderByIdFilaAsc()` | derivado | `ORDER BY id` |
| `findByNombreFilaContainingOrderByIdFilaAsc(texto)` | derivado | `WHERE nombre LIKE '%texto%' ORDER BY id` |
| `findByCategoriaFilaNombreCategoriaOrderByIdFilaAsc(nombre)` | derivado que cruza la relación | `JOIN categorias ... WHERE categorias.nombre = ?` |
| `findByPrecioFilaBetweenAndDuracionFilaLessThanEqualOrderByPrecioFilaAscIdFilaAsc(min, max, dur)` | derivado | `WHERE precio BETWEEN ? AND ? AND duracion <= ? ORDER BY precio, id` |
| `findFirstByCategoriaFilaIdCategoriaOrderByDuracionFilaAscIdFilaAsc(id)` | derivado, devuelve `Optional` | `WHERE categoria_id = ? ORDER BY duracion, id LIMIT 1` |
| `countByCategoriaFilaIdCategoria(id)` | derivado, devuelve `long` | `SELECT count(*) ... WHERE categoria_id = ?` |
| `buscarParaGrupo(jugadores)` | `@Query` JPQL | `WHERE min_jugadores <= ? AND max_jugadores >= ?` |
| `resumirCategorias(minimo)` | `@Query` JPQL con `JOIN`, `GROUP BY`, `HAVING` | devuelve `List<ResumenCategoria>` |

Cómo se lee `findByCategoriaFilaNombreCategoria`: `CategoriaFila` es el atributo de la relación en `JuegoEntity`, y `NombreCategoria` es un atributo de `CategoriaEntity`. Spring hace el `JOIN` solo.

`buscarParaGrupo` se podría hacer con un nombre derivado:
`findByMinJugadoresFilaLessThanEqualAndMaxJugadoresFilaGreaterThanEqualOrderByIdFilaAsc(jugadores, jugadores)`.
Habría que pasar el mismo número dos veces, porque cada condición lleva su propio parámetro. Con `@Query` el parámetro `:jugadores` se usa dos veces y el nombre queda corto.

El resumen usa un `SELECT new`:

```java
@Query("SELECT new ies.puesto.juegos.model.ResumenCategoria(c.nombreCategoria, COUNT(j)) "
        + "FROM JuegoEntity j JOIN j.categoriaFila c "
        + "GROUP BY c.idCategoria, c.nombreCategoria "
        + "HAVING COUNT(j) >= :minimo "
        + "ORDER BY COUNT(j) DESC, c.nombreCategoria ASC")
List<ResumenCategoria> resumirCategorias(@Param("minimo") long minimo);
```

- Después de `new` va el nombre completo del record, con su paquete.
- `COUNT(j)` devuelve un `long`. Por eso el campo del record es `long numeroJuegos`.
- `JOIN j.categoriaFila c` une por el atributo de la relación, no por la columna `categoria_id`.

### Repositorio adaptador (`JuegoOrmRepository`)

- `crear`:
  1. Busca la categoría con `categoriaJpa.findById`.
  2. Si no existe, devuelve `Optional.empty()` y el controlador responde 404.
  3. Si existe, monta la entidad con `toEntity(datos, categoria)`, la guarda con `save` y pasa a dominio lo que devuelve `save`.
- `actualizar`:
  1. Si el juego no existe (`existsById`), devuelve `Optional.empty()`.
  2. Si la categoría no existe, devuelve `Optional.empty()`.
  3. Si los dos existen, `save` con el id: hace un UPDATE y no crea una fila nueva.
- `eliminar`: si no existe devuelve `false`; si existe, `deleteById` y `true`.
- Las búsquedas que devuelven varios juegos pasan cada entidad a dominio con un bucle `for`.
- `resumirCategorias` devuelve lo que da JPA tal cual, porque ya es un record del dominio.

### Controladores (`controller`)

| Ruta | Devuelve | Por qué |
|---|---|---|
| Listados y búsquedas | `List<JuegoResponse>` | Siempre 200, aunque la lista esté vacía |
| `GET /{id}`, `PUT /{id}`, `POST`, `mas-corto` | `ResponseEntity<?>` | Unas veces el cuerpo es un `JuegoResponse` y otras un `ProblemDetail` (404) |
| `DELETE /{id}` | `ResponseEntity<?>` | 204 sin cuerpo o 404 con `ProblemDetail` |
| `contar` | `long` | Solo un número |

- El 201 lleva la cabecera `Location`: `ResponseEntity.created(uri).body(...)`.
- Los 400 que no salen de una anotación (mínimo mayor que máximo) se lanzan con `throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "...")`.
- El controlador no lleva `@Validated`. Spring Boot 4 valida igual los `@PathVariable` y los `@RequestParam` con anotaciones.

## Rutas y resultados comprobados

Base: `/api/v1/juegos`. Ejemplo de cuerpo para `POST` y `PUT`:

```json
{"nombre":"Torre de Naipes","precioCentimos":1900,"minJugadores":2,"maxJugadores":4,"duracionMinutos":20,"categoriaId":3}
```

### CRUD

| Petición | Resultado |
|---|---|
| `GET /` | 200, los 10 juegos por id, cada uno con `categoriaId` y `categoria` |
| `GET /3` | 200, Misión Lunar, `categoriaId` 2, Cooperativo |
| `GET /99` / `GET /0` | 404 con `ProblemDetail` / 400 |
| `POST` con el ejemplo | 201, id 11, `Location: /api/v1/juegos/11`, categoría Familiar |
| `POST` con `categoriaId` 99 | 404 |
| `POST` sin `categoriaId`, con el nombre en blanco o con mínimo 5 y máximo 2 | 400 |
| `PUT /11` con `categoriaId` 4 | 200, categoría Deducción. En la tabla, la fila 11 tiene `categoria_id` 4 y sigue habiendo 11 filas |
| `PUT /99` / `PUT /11` con `categoriaId` 99 | 404 / 404 |
| `DELETE /11` / otra vez / `DELETE /0` | 204 / 404 / 400 |

### Búsquedas (`/busquedas/...`)

| Petición | Resultado (ids) |
|---|---|
| `nombre?texto=Bruma` | 1, 2, 8 |
| `nombre?texto=bruma` | 1, 2, 8 (el `LIKE` de SQLite no distingue mayúsculas) |
| `nombre?texto=%20` | 400 |
| `categoria?nombre=Familiar` | 5, 6, 9 |
| `categoria?nombre=familiar` | `[]` (el `=` sí distingue mayúsculas) |
| `categoria?nombre=Party` | `[]` (la categoría existe pero no tiene juegos) |
| `precio-y-duracion?minimo=2000&maximo=3500&duracionMaxima=60` | 7, 2, 3, 10, 8 |
| `precio-y-duracion?minimo=4000&maximo=3000&duracionMaxima=60` | 400 |
| `para-grupo?jugadores=6` | 4, 6 |
| `para-grupo?jugadores=1` | 3 |
| `para-grupo?jugadores=7` | `[]` |
| `para-grupo?jugadores=0` | 400 |
| `mas-corto?categoriaId=1` | 2 (empata a 60 minutos con 8 y 10; gana el id menor) |
| `mas-corto?categoriaId=3` | 6 |
| `mas-corto?categoriaId=5` / `99` | 404 / 404 |
| `contar?categoriaId=1` / `5` | `4` / `0` |
| `resumen-categorias?minimo=2` | Estrategia 4, Familiar 3, Cooperativo 2 |
| `resumen-categorias?minimo=1` | las anteriores + Deducción 1 |
| `resumen-categorias?minimo=5` | `[]` |
| `resumen-categorias?minimo=0` | 400 |

### Categorías (`/api/v1/categorias`)

| Petición | Resultado |
|---|---|
| `GET /` | 200, las 5 categorías por id |
| `GET /5` | 200, Party |
| `GET /99` | 404 |

## Lo que verás en la consola

Al listar juegos, Hibernate hace una consulta para los juegos y después una por cada categoría distinta:

```text
select ... from juegos je1_0 order by je1_0.id
select ... from categorias ce1_0 where ce1_0.id=?
select ... from categorias ce1_0 where ce1_0.id=?
```

Es lo normal con `@ManyToOne`: carga la categoría de cada juego. Funciona bien y no hace falta cambiarlo.
