package aula.tareas.repository;

import aula.tareas.entity.TareaEntityOrm;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio de Spring Data JPA para la tabla {@code tareas_orm}.
 * Spring crea su implementación al arrancar, así que no hay que escribir SQL.
 * Al heredar de {@link JpaRepository} ya incluye, entre otros:
 * <ul>
 *   <li>{@code findAll()}: devuelve todas las entidades.</li>
 *   <li>{@code findById(id)}: devuelve la entidad, u {@code Optional.empty()} si no existe ese id.</li>
 *   <li>{@code save(entidad)}: inserta si el id es nulo y actualiza si no lo es;
 *       devuelve la entidad guardada con su id generado.</li>
 *   <li>{@code existsById(id)}: devuelve {@code true} si existe ese id.</li>
 *   <li>{@code deleteById(id)}: borra la entidad con ese id.</li>
 * </ul>
 * El primer tipo genérico es la entidad ({@link TareaEntityOrm}) y el segundo, el tipo de su id ({@code Long}).
 */
public interface ITareaRepositoryJpa extends JpaRepository<TareaEntityOrm, Long> {
}
