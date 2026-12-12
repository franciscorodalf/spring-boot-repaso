# Repaso ORM con relación · Artistas y discos

Completa una API REST con Spring Boot y JPA (Hibernate) sobre dos tablas SQLite relacionadas: cada disco pertenece a un artista y un artista puede tener varios discos. Implementa nueve operaciones sobre los discos: listado, consulta por ID, alta, actualización, borrado y cuatro búsquedas. Los artistas solo se leen; no hay que crearlos, cambiarlos ni borrarlos.

## 1. Arranca el proyecto

No hay `application.properties`. Escríbelo tú en `src/main/resources/`. La base de datos es `data/discos.sqlite3`. Las tablas `artistas` y `discos` ya existen: Hibernate no debe crearlas ni cambiarlas.

```bash
mvn clean spring-boot:run
```

La ruta base es `http://localhost:8080/api/v1/discos`. Swagger UI está en `http://localhost:8080/swagger-ui/index.html`.

Para volver a los datos iniciales, detén la aplicación y copia el respaldo:

```bash
cp data/discos-backup.sqlite3 data/discos.sqlite3
```

También puedes reconstruir las tablas con `sqlite3 data/discos.sqlite3 < data/discos-inicial.sql`.

### Qué está hecho y qué falta

| Hecho | Pendiente |
|---|---|
| `pom.xml`, `DiscosApplication`, la base de datos | `application.properties` |
| `DiscoResponse`, `ResumenArtistaResponse`, `DatosDisco` y `ResumenArtista` | Validaciones de `DiscoRequest` |
| Los atributos de `Artista`, `Disco`, `ArtistaEntity` y `DiscoEntity` | Anotaciones, constructores, getters y setters de esas cuatro clases |
| Las interfaces `IDiscoService` e `IDiscoRepository` | `IArtistaJpaRepository`, `IDiscoJpaRepository`, `DiscoOrmRepository`, `DiscoService`, `DiscoOrmController` y los tres mappers |

## 2. Tablas y nombres en cada capa

La columna `artista_id` de `discos` apunta al `id` de `artistas`. En `DiscoEntity` y en `Disco`, el atributo `artista` es el artista entero, no su ID. No cambies los nombres ni los tipos de los atributos.

### Tabla `artistas`

| Columna | `ArtistaEntity` | `Artista` |
|---|---|---|
| `id` | `idArtista` | `identificador` |
| `nombre` | `nombreArtista` | `nombre` |
| `pais` | `paisArtista` | `pais` |
| `anio_inicio` | `anioInicioArtista` | `anioInicio` |

### Tabla `discos`

| Columna | `DiscoEntity` | `Disco` | `DatosDisco` | API |
|---|---|---|---|---|
| `id` | `idDisco` | `identificador` | — | `id` |
| `titulo` | `tituloDisco` | `nombre` | `tituloSolicitado` | `titulo` |
| `genero` | `generoDisco` | `estilo` | `generoSolicitado` | `genero` |
| `anio_publicacion` | `anioDisco` | `anio` | `anioSolicitado` | `anioPublicacion` |
| `precio_centimos` | `precioDisco` | `coste` | `precioSolicitado` | `precioCentimos` |
| `num_canciones` | `cancionesDisco` | `pistas` | `cancionesSolicitadas` | `numCanciones` |
| `artista_id` | `artista` (`ArtistaEntity`) | `artista` (`Artista`) | `artistaSolicitado` (su ID) | `artistaId` y, en la respuesta, también `artistaNombre` |

## 3. Contrato HTTP

Las rutas son relativas a `/api/v1/discos`. Usa un entero positivo para `id`.

| Operación | Resultado esperado |
|---|---|
| `GET` en la ruta base | `200` con los discos ordenados por ID ascendente. Si no hay ninguno, `[]`. |
| `GET /{id}` | `200` con el disco. `400` si el ID es inválido. `404` si no existe. |
| `POST` en la ruta base | `201` con el disco guardado, su ID generado y la cabecera `Location`. `400` si el cuerpo es inválido. `404` si el artista no existe. |
| `PUT /{id}` | `200` con el disco actualizado, con el mismo ID. `400` si el ID o el cuerpo son inválidos. `404` si el disco o el artista no existen. |
| `DELETE /{id}` | `204` sin cuerpo. `400` si el ID es inválido. `404` si no existe. |
| `GET /busquedas/por-artista` | `200` con los discos que coinciden o `[]`. `400` si el filtro falta o es inválido. |
| `GET /busquedas/por-pais-y-genero` | `200` con los discos que coinciden o `[]`. `400` si falta un filtro o es inválido. |
| `GET /busquedas/mas-barato-de-artista` | `200` con el disco elegido. `400` si el filtro falta o es inválido. `404` si ningún disco cumple el filtro. |
| `GET /busquedas/resumen-artistas` | `200` con el resumen o `[]`. `400` si el filtro falta o es inválido. |

Los `404` se devuelven con `ProblemDetail`. Si el artista no existe, no se guarda ni se cambia nada.

### Cuerpo del alta y la actualización

Los seis campos son obligatorios.

| Campo JSON | Valores válidos |
|---|---|
| `titulo` | Cadena de hasta 120 caracteres con al menos un carácter que no sea espacio. |
| `genero` | Cadena de hasta 40 caracteres con al menos un carácter que no sea espacio. |
| `anioPublicacion` | Entero de 1900 a 2100. |
| `precioCentimos` | Entero de 0 a 1 000 000. |
| `numCanciones` | Entero de 1 a 100. |
| `artistaId` | Entero positivo. Tiene que ser el ID de un artista que exista. |

```json
{
  "titulo": "Luces del Sur",
  "genero": "Pop",
  "anioPublicacion": 2023,
  "precioCentimos": 1699,
  "numCanciones": 11,
  "artistaId": 5
}
```

Cada disco se devuelve así:

```json
{
  "id": 4,
  "titulo": "Viento Azul",
  "genero": "Jazz",
  "anioPublicacion": 1962,
  "precioCentimos": 2199,
  "numCanciones": 7,
  "artistaId": 3,
  "artistaNombre": "Marea Baja"
}
```

### Discos de los artistas cuyo nombre contiene un texto

`GET /busquedas/por-artista?texto=...` · `texto`: hasta 80 caracteres, no vacío.

Discos cuyo artista tiene el texto en cualquier posición del nombre, sin distinguir mayúsculas de minúsculas. Ordena por año ascendente y, si empatan, por ID ascendente.

### Discos de un género de artistas de un país

`GET /busquedas/por-pais-y-genero?pais=...&genero=...` · `pais`: hasta 60 caracteres, no vacío · `genero`: hasta 40 caracteres, no vacío.

Discos del género exacto cuyo artista es del país exacto. Los dos filtros distinguen mayúsculas. Ordena por precio ascendente y, si empatan, por ID ascendente.

### Disco más barato de un artista

`GET /busquedas/mas-barato-de-artista?artistaId=...` · `artistaId`: entero positivo.

Entre los discos del artista, devuelve el de menor precio. Si empatan, el de menor ID. La consulta debe traer como máximo una fila. `404` si el artista no existe o no tiene discos.

### Resumen de artistas con un mínimo de discos

`GET /busquedas/resumen-artistas?minimo=...` · `minimo`: de 1 a 100.

Para cada artista con `minimo` discos o más, devuelve su nombre y cuántos discos tiene:

```json
[
  { "artista": "Los Cometas", "totalDiscos": 3 }
]
```

Ordena por número de discos descendente y, si empatan, por nombre ascendente.

## 4. Implementación

- **Configuración.** Escribe `application.properties` para conectar con `data/discos.sqlite3`. Hibernate no debe crear, borrar ni cambiar tablas.
- **Entidades.** `ArtistaEntity` se enlaza con `artistas` y `DiscoEntity` con `discos`. Enlaza cada atributo con su columna. Los ID los genera SQLite. El atributo `artista` de `DiscoEntity` es una relación muchos a uno enlazada con la columna `artista_id`. Añade lo que JPA necesita para crear las entidades y leer y escribir sus atributos.
- **Repositorios JPA.** `IArtistaJpaRepository` e `IDiscoJpaRepository` heredan de `JpaRepository` con su entidad y el tipo de su ID.
- **Repositorio ORM.** `DiscoOrmRepository` implementa `IDiscoRepository` usando los dos repositorios JPA y los mappers. Al crear y al actualizar, busca el artista por su ID. Si no existe, devuelve un `Optional` vacío sin guardar nada.
- **Consultas.** El listado y las tres primeras búsquedas se hacen con métodos derivados del nombre (`findBy...`). Las búsquedas por artista y por país filtran por atributos del artista desde el disco. El resumen se hace con `@Query` en JPQL, con `JOIN`, `GROUP BY` y `HAVING`, y crea los `ResumenArtista` en la propia consulta. El filtrado, el orden, los desempates y la fila única los resuelve la base de datos, no Java.
- **Componentes e inyección.** Registra el servicio con `@Service` y el repositorio con `@Repository`. Inyecta las dependencias por constructor.
- **Contratos de retorno.** `List<Disco>` para el listado y las búsquedas de varios discos. `Optional<Disco>` para la consulta por ID, el alta, la actualización y el más barato. `List<ResumenArtista>` para el resumen. El borrado devuelve `true` si se eliminó el disco.
- **Conversiones.** Completa `ArtistaEntityMapper`, `DiscoEntityMapper` y `DiscoApiMapper`. Al pasar un `DiscoEntity` a `Disco`, convierte también su artista. Añade a `Artista` y a `Disco` los atributos `final`, el constructor completo y los getters.
- **Controlador.** Completa `DiscoOrmController`. Valida el ID, los parámetros de búsqueda y el cuerpo.
- **Documentación.** Documenta cada ruta en Swagger/OpenAPI, y `IDiscoService` e `IDiscoRepository` con Javadoc.

## 5. Casos de comprobación

Ejecuta las búsquedas sobre los datos iniciales. Para el alta, la actualización y el borrado, usa el ID que devuelva el alta. El artista 5 (**Sol de Invierno**) empieza sin discos.

| Petición relativa | Resultado esperado |
|---|---|
| `GET` en la ruta base | `200` con los diez discos, ordenados por ID del 1 al 10, cada uno con `artistaId` y `artistaNombre`. |
| `GET /4` | `200` con **Viento Azul**, del artista 3, **Marea Baja**. |
| `GET /9999` | `404`. |
| `POST` con el cuerpo del ejemplo | `201` con el disco, su ID y `artistaNombre` **Sol de Invierno**. Al consultar ese ID salen los mismos datos. |
| `GET /busquedas/mas-barato-de-artista?artistaId=5` después del alta | `200` con el disco creado. |
| `PUT /{id}` sobre el disco creado, con `artistaId` 1 | `200`, mismo ID y `artistaNombre` **Aurora Vega**. En la tabla, `artista_id` vale 1. |
| `PUT /{id}` sobre el disco creado, con `artistaId` 99 | `404`. El disco no cambia. |
| `POST` con `artistaId` 99 | `404`. No se guarda nada. |
| `POST` sin `artistaId` | `400`. |
| `PUT /9999` con cuerpo válido | `404`. |
| `DELETE /{id}` sobre el disco creado | `204` sin cuerpo. Al consultarlo o borrarlo otra vez, `404`. |
| `GET /0`, `PUT /0` con cuerpo válido y `DELETE /0` | `400` en cada caso. |
| `GET /busquedas/por-artista?texto=cometas` | `200` con **3, 2, 5**. |
| `GET /busquedas/por-artista?texto=Vega` | `200` con **1, 6**. |
| `GET /busquedas/por-artista?texto=Invierno` | `200` con `[]`. El artista existe, pero no tiene discos. |
| `GET /busquedas/por-artista?texto=%20` | `400`. |
| `GET /busquedas/por-pais-y-genero?pais=Argentina&genero=Rock` | `200` con **3, 5, 8, 9, 2**, de dos artistas distintos. El 3 y el 5 empatan en precio. |
| `GET /busquedas/por-pais-y-genero?pais=argentina&genero=Rock` | `200` con `[]`. |
| `GET /busquedas/por-pais-y-genero?pais=Chile` | `400`. Falta el género. |
| `GET /busquedas/mas-barato-de-artista?artistaId=2` | `200` con el ID **3**, que empata en precio con el **5**. |
| `GET /busquedas/mas-barato-de-artista?artistaId=5` | `404` con los datos iniciales. |
| `GET /busquedas/mas-barato-de-artista?artistaId=99` | `404`. |
| `GET /busquedas/mas-barato-de-artista?artistaId=0` | `400`. |
| `GET /busquedas/resumen-artistas?minimo=2` | `200` con **Los Cometas** 3, **Marea Baja** 3, **Aurora Vega** 2 y **Voltio** 2, en ese orden. |
| `GET /busquedas/resumen-artistas?minimo=3` | `200` con **Los Cometas** 3 y **Marea Baja** 3. |
| `GET /busquedas/resumen-artistas?minimo=4` | `200` con `[]`. |
| `GET /busquedas/resumen-artistas?minimo=0` | `400`. |

## 6. Rúbrica

### Funcionamiento · 8,50 puntos

| Parte | Criterios | Puntos |
|---|---|---:|
| Entidades y relación | Entidades enlazadas con sus tablas y columnas (0,50), relación muchos a uno con `artista_id` (0,50), ID generado y Hibernate no cambia las tablas (0,25). | 1,25 |
| Listado | Datos con el artista y `200` (0,25), orden por ID en la consulta (0,25). | 0,50 |
| Consulta por ID | Disco correcto con su artista y `200` (0,25), casos `400` y `404` (0,25). | 0,50 |
| Alta | Disco guardado con su artista (0,50), `201` con el disco, su ID y el artista (0,25), casos `400` y `404` (0,25). | 1,00 |
| Actualización | Cambios guardados con el mismo ID, también el artista, y `200` (0,75), casos `400` y `404` (0,25). | 1,00 |
| Borrado | Disco eliminado y `204` sin cuerpo (0,25), casos `400` y `404` (0,25). | 0,50 |
| Búsqueda por artista | Método derivado que filtra por el nombre del artista (0,50), orden y casos `400` y lista vacía (0,25). | 0,75 |
| Búsqueda por país y género | Método derivado con un filtro del artista y otro del disco (0,50), orden y casos `400` y lista vacía (0,25). | 0,75 |
| Más barato de un artista | Método derivado por el ID del artista que trae una sola fila (0,50), precio y desempate (0,25), casos `400` y `404` (0,25). | 1,00 |
| Resumen de artistas | `@Query` en JPQL con `JOIN`, `GROUP BY` y `HAVING` y un parámetro (0,75), orden y desempate (0,25), casos `400` y lista vacía (0,25). | 1,25 |
| **Total** | | **8,50** |

### Documentación · 1,50 puntos

Se comprueban tres elementos por operación: Swagger/OpenAPI, Javadoc en `IDiscoService` y Javadoc en `IDiscoRepository`. La nota es 1,50 multiplicado por los elementos correctos y dividido entre 27.
