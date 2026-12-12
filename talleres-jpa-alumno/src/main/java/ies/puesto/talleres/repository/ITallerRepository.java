package ies.puesto.talleres.repository;

import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;

import java.util.List;
import java.util.Optional;

/**
 * Documenta las operaciones de la interfaz que se pueden realizar sobre los talleres.
 * ITallerRepository
 */
public interface ITallerRepository {

    
    /**
     * Funcion que devuelve la lista de los talleres de la base de datos
     */
    List<Taller> listar();

    /**
     * funcion que devuelve un taller a traves de su id
     * @param id del taler
     * @return el taller buscado
     */
    Optional<Taller> buscarPorId(long id);

    /**
     * añade a la base de datos un taller
     * @param datos del taller
     * @return el id del taller creado
     */
    long crear(DatosTaller datos);

    /**
     * actualiza un taller
     * @param id del taller a actualizar
     * @param datos que se quieran actualizar
     * @return el taller actualizado
     */
    Optional<Taller> actualizar(long id, DatosTaller datos);

    /**
     * elimina un taller
     * @param id del taller a eliminar
     * @return true si fue eliminado, false si no
     */
    boolean eliminar(long id);

   /**
    * busca un taller por su nombre
    * @param texto del nombre de taller que buscar
    * @return el taller que coincida con texto
    */
    List<Taller> buscarPorNombre(String texto);

   /**
    * buscar talleres a traves de su categoria y duracion
    * @param categoria del taller
    * @param maxMinutos del taller
    * @return el taller que coincidan con los parametros de categoria y el maximo de minutos
    */
    List<Taller> buscarPorCategoriaYDuracion(String categoria, int maxMinutos);

    /**
     * @param participantes
     * @param maxMinutos
     * @return
     */
    Optional<Taller> buscarMasBaratoParaGrupo(int participantes, int maxMinutos);
}
