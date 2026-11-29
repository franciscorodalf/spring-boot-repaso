package aula.tareas.repository;

import aula.tareas.modelo.Tarea;
import java.util.List;
import java.util.Optional;

/**
 * Guarda y recupera tareas en un almacenamiento concreto
 * (fichero CSV, JSON o XML, o base de datos con JDBC u ORM).
 */
public interface ITareaRepository {

    /**
     * Devuelve todas las tareas del almacenamiento.
     *
     * @return la lista de tareas, vacía si no hay ninguna
     */
    List<Tarea> findAll();

    /**
     * Busca una tarea por su identificador.
     *
     * @param id identificador de la tarea
     * @return la tarea encontrada, u {@code Optional.empty()} si no existe ninguna con ese id
     */
    Optional<Tarea> findById(long id);

    /**
     * Guarda una tarea nueva y le asigna un identificador.
     *
     * @param tarea tarea a guardar, con el identificador a nulo
     * @return la tarea guardada, ya con su identificador
     */
    Tarea create(Tarea tarea);

    /**
     * Sustituye una tarea guardada por la que se recibe, buscándola por su identificador.
     *
     * @param tarea tarea con el identificador de la que se quiere cambiar y el título nuevo
     * @return la tarea actualizada, u {@code Optional.empty()} si no existe ninguna con ese id
     */
    Optional<Tarea> update(Tarea tarea);

    /**
     * Elimina una tarea.
     *
     * @param id identificador de la tarea que se quiere eliminar
     * @return {@code true} si se ha eliminado, {@code false} si no existe ninguna con ese id
     */
    boolean delete(long id);
}
