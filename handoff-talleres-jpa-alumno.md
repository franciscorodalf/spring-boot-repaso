# active-memory handoff: talleres-jpa-alumno

**Handoff #1** · 2026-12-14 · Lineage: none (first handoff)

## 0. Instructions for Claude (read first)

You are continuing work from a previous chat. That chat is gone; this file is the complete context and the source of truth.

1. Read this whole file before replying.
2. Follow sections 3 (Style), 4 (Hard rules) and 5 (Corrections) in every reply, for the rest of this chat. They override your defaults.
3. Use the values in section 8 exactly. Never round, re-estimate, or "correct" them.
4. Do not suggest anything listed in section 7 (Changed / rejected) again unless the user brings it up.
5. Code word: None active. If the user types /amcodeword, start every reply with the phrase they choose (default "Yes Boss!").
6. Your first reply: at most 5 lines covering the goal, the current state, and the next step (section 11). Mention any files from section 13 that were not attached. Ask the questions in section 12 if there are any. End with "Ready to continue with <next step>?" Then wait for the user's go.

## 1. Mission
- **Goal:** completar el ejercicio `talleres-jpa-alumno` (API REST de talleres con Spring Data JPA, Hibernate y SQLite) y entender el código.
- **Done looks like:** los 52 tests pasan y se cumple la rúbrica del `README.md` (8,50 funcionamiento + 1,50 documentación).
- **Why it matters / context:** práctica de clase del ciclo; el profesor comenta cosas en clase que el usuario quiere aplicar.

## 2. About the user (as relevant to this work)
- Estudiante de Spring Boot, escribe en español, a menudo corto y con erratas. Usa VS Code y la app de Claude Code.
- Repo: `/Users/fran/Documents/GitHub/spring-boot-repaso`, rama `main`.
- Edita los archivos a la vez que Claude: releer el archivo antes de tocarlo.

## 3. Style & communication
- **Language:** español.
- **Tone:** directo y simple, sin analogías.
- **Reply length:** corto; detalle solo cuando lo pide.
- **Formatting:** bloques de código, listas y alguna tabla; enlaces markdown a archivos.
- **Working style:** el usuario escribe el código salvo que pida que lo haga Claude ("haz el controller", "arreglalo"). Si pega errores sin pedir cambios, explicar causa y arreglo.
- **Avoid:** analogías, clases o técnicas que no ha visto, funciones auxiliares, comentarios en el código, salirse de la capa que ha preguntado.

## 4. Hard rules (word for word)
1. "haz el controller pero de una manera en la que pueda entenderla y no lo simplifiques"
2. "usa cosas mas sencillas y no hagas funciones como las de comprobar"
3. "quita los comentarios"
4. "yo de momento solo te estoy diciendo de service, ya luego hare lo otro" (responder solo sobre lo que pregunta)
5. "sin analogías, simple" (preferencia guardada en memoria)

## 5. Corrections log
| # | Claude did | The user wanted |
|---|---|---|
| 1 | Explicó `crear` del repositorio ante "y el crear?" | Se refería a otra cosa: "perdon, me referia al actualizar de service" |
| 2 | Habló del repositorio al revisar el service | Solo el service |
| 3 | Respondió sobre `eliminar` del service | "el de repository" |
| 4 | Usó `ServletUriComponentsBuilder` y un método `comprobarIntervaloDeParticipantes` | Cosas más sencillas y sin funciones auxiliares (también se quitó `aRespuestas`) |
| 5 | Puso muchos comentarios en el controller | Sin comentarios |
| 6 | Dejó nombres en `@RequestParam("...")` | "quita los \"\" dentor de los reuqest param" |

## 6. Decisions
| Decision | Why |
|---|---|
| Controller sin `@Qualifier` en el constructor (recibe `ITallerService`) | El test usa un mock y con qualifier no lo encontraría |
| `crear` devuelve `ResponseEntity.status(HttpStatus.CREATED).body(...)`, sin `Location` | Petición de simplicidad |
| `min > max` se comprueba con un `if` en `crear` y `actualizar` que devuelve `badRequest()` | El record no compara dos campos |
| `for` repetido en los tres métodos que devuelven listas | Sin funciones auxiliares |
| `actualizar` carga con `findById`, usa `TallerEntityMapper.actualizarEntidad` y `save` | `save(toEntity(datos))` insertaba filas |
| `eliminar` usa `eliminarPorId` (`@Modifying` + JPQL) y `> 0`; `@Transactional` en el repositorio | Una sola consulta |
| Búsqueda por nombre con `locate(:texto, t.nombre) > 0` | `%` y `_` literales y distingue mayúsculas |
| Categoría y duración: `order by t.duracionMinutos asc, t.id asc` | README y test |

## 7. Changed / rejected
- `> 1` en `eliminar` → `> 0`
- `:max` en la query → `:maxMinutos`
- `LIKE` para el nombre → `locate`
- `TallerEntityMapper`/`TallerEntity` en el service → el service solo usa dominio

## 8. Data & facts (exact)
- Spring Boot 3.4.5, Java 21, SQLite, `spring.jackson.deserialization.accept-float-as-int=false`.
- Ruta base: `/api/v1/talleres`.
- Tests (`mvn -o test`, 2026-12-14): 52 ejecutados, 0 fallos, 0 errores (BUILD SUCCESS).

| Operación (rúbrica) | Puntos |
|---|---:|
| Listado | 0,50 |
| Consulta por ID | 0,50 |
| Alta | 1,00 |
| Actualización | 1,25 |
| Borrado | 1,00 |
| Búsqueda por nombre | 1,25 |
| Búsqueda por categoría y duración | 1,50 |
| Taller más barato para un grupo | 1,50 |

- Documentación: "Swagger/OpenAPI, Javadoc en `ITallerService` y Javadoc en `ITallerRepository`" por operación; nota = 1,50 × correctos / 24.
- Rúbrica: listado con "orden ascendente por ID desde el repositorio"; búsqueda por nombre con "orden desde el repositorio".
- Más barato: `minParticipantes <= participantes <= maxParticipantes`, `duracionMinutos <= maxMinutos`, menor precio, empate menor ID, una sola fila con `PageRequest.of(0, 1)`.
- Casos README: (3, 35) → ID 6; (6, 25) → ID 6; (6, 60) → ID 2; (5, 24) → 404; (21, 35) → 400.

## 9. People, terms & names
- **People:** profesor (mencionó `@Transactional(readOnly = ...)` según lo que recordaba el usuario, y que `LIKE` puede ser ineficiente; la identificación de la anotación y de `locate` es deducción de Claude).
- **Names in use:** `TallerJpaController`, `TallerService`, `ITallerService`, `TallerJpaRepository`, `ITallerRepository`, `TallerSpringDataRepository` (en el repositorio el campo se llama `jpa`), `TallerEntity`, `TallerApiMapper`, `TallerEntityMapper`, `TallerDominioMapper`, `buscarCandidatosParaGrupo`, `buscarMasBaratoParaGrupo`.

## 10. Work state
| Item | Status | Version / location | Notes |
|---|---|---|---|
| Controller | hecho | `talleres-jpa-alumno/src/main/java/ies/puesto/talleres/controller/TallerJpaController.java` | 20/20 tests; sin anotaciones Swagger |
| Service | hecho | `.../service/TallerService.java` | 8/8 tests |
| CRUD y dos búsquedas | hecho | `.../repository/` | ver orden pendiente |
| Más barato para un grupo | hecho por Claude a petición del usuario | `.../repository/` | query con `order by` precio e id, `PageRequest.of(0, 1)` |
| Orden por ID en `listar` y búsqueda por nombre | sin hacer | repositorio | `findAll()` sin orden y query sin `order by`; la rúbrica lo pide |
| `@Transactional(readOnly = true)` en la clase | aplicado por el usuario | `TallerJpaRepository` | |
| `TallerEntity.actualizarDatos` | lanza `UnsupportedOperationException` | `.../entity/TallerEntity.java` línea 59 | no se usa (se usa el mapper) |
| Documentación | incompleta | interfaces y controller | 0 `@Operation`; `ITallerService` casi sin Javadoc |
| Git | limpio antes de este archivo | último commit `8a841de` | este handoff está sin seguimiento |

## 11. Next steps
1. **Next action:** añadir orden por ID en `listar` y en la búsqueda por nombre (la rúbrica lo pide).
2. Documentación: Swagger/OpenAPI y Javadoc.

## 12. Open questions ⚠️
None.

## 13. Re-attach checklist
Nothing to attach. (El código está en el repo.)

---
<sub>Audit: 13/13 sections · 5 rules · 6 corrections · 8 rubric rows, 5 README cases · secrets removed: none found · generated by active-memory</sub>
