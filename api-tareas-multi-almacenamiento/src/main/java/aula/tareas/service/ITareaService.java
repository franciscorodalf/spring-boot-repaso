package aula.tareas.service;

import aula.tareas.api.TareaRequest;
import aula.tareas.modelo.Tarea;
import java.util.List;
import java.util.Optional;

/**
 * Operaciones que el controlador pide sobre las tareas.
 * Convierte las peticiones HTTP en tareas y se las pasa al repositorio.
 */
public interface ITareaService {

    /**
     * Devuelve todas las tareas guardadas.
     *
     * @return la lista de tareas, vacía si no hay ninguna
     */
    List<Tarea> listar();

    /**
     * Busca una tarea por su identificador.
     *
     * @param id identificador de la tarea
     * @return la tarea encontrada, u {@code Optional.empty()} si no existe ninguna con ese id
     */
    Optional<Tarea> buscar(long id);

    /**
     * Crea una tarea nueva. La tarea se construye con el identificador a nulo
     * y el almacenamiento le asigna uno.
     *
     * @param request datos de la petición, con el título de la tarea
     * @return la tarea creada, ya con su identificador
     */
    Tarea crear(TareaRequest request);

    /**
     * Cambia el título de una tarea. Usa el identificador de la URL,
     * no el que venga en el cuerpo de la petición.
     *
     * @param id      identificador de la tarea que se quiere cambiar
     * @param request datos de la petición, con el título nuevo
     * @return la tarea actualizada, u {@code Optional.empty()} si no existe ninguna con ese id
     */
    Optional<Tarea> actualizar(long id, TareaRequest request);

    /**
     * Elimina una tarea.
     *
     * @param id identificador de la tarea que se quiere eliminar
     * @return {@code true} si se ha eliminado, {@code false} si no existe ninguna con ese id
     */
    boolean eliminar(long id);
}
