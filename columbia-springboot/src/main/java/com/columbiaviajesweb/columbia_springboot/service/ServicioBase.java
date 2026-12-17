package com.columbiaviajesweb.columbia_springboot.service;

import com.columbiaviajesweb.columbia_springboot.exception.ReglaNegocioException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Servicio genérico con las operaciones CRUD comunes a todas las entidades (abstracción).
 * Cada servicio concreto hereda de esta clase y redefine {@link #validar(Object)}
 * con sus propias reglas (polimorfismo).
 *
 * @param <T> tipo de entidad
 */
public abstract class ServicioBase<T> {

    /**
     * QUÉ HACE: devuelve el repositorio (la conexión a la tabla) que usa cada servicio.
     * CÓMO FUNCIONA: es abstracto; cada hijo devuelve el suyo (HotelRepository, VueloRepository...).
     * LLAMA A: lo implementan repositorio() en HotelService.java, VueloService.java,
     *          SucursalService.java, UsuarioService.java y ReservaService.java.
     */
    protected abstract JpaRepository<T, Long> repositorio();

    /**
     * Nombre de la entidad para mensajes de error ("el hotel", "la sucursal"...).
     *
     * QUÉ HACE: devuelve el nombre para armar los mensajes de error.
     * CÓMO FUNCIONA: es abstracto; cada hijo devuelve su texto.
     * LLAMA A: lo implementa nombreEntidad() en cada servicio hijo.
     */
    protected abstract String nombreEntidad();

    /**
     * Reglas de negocio a validar antes de guardar. Por defecto no hay ninguna.
     *
     * QUÉ HACE: revisa las reglas antes de guardar; si algo está mal lanza ReglaNegocioException.
     * CÓMO FUNCIONA: acá está vacío. Los hijos que necesitan reglas lo redefinen
     *                (por ejemplo, que no se repita el código de un hotel).
     * LLAMA A: ninguna función. (Lo redefinen validar() en HotelService.java, VueloService.java,
     *          SucursalService.java y ReservaService.java)
     */
    protected void validar(T entidad) { }

    /**
     * QUÉ HACE: devuelve todos los registros de la tabla.
     * CÓMO FUNCIONA: le pide al repositorio findAll(). Los hijos lo pisan para traerlos ordenados.
     * LLAMA A:
     *   - repositorio()  (este archivo, lo resuelve cada hijo)
     *   - findAll()      (viene de JpaRepository de Spring Data)
     */
    public List<T> listar() {
        return repositorio().findAll();
    }

    /**
     * QUÉ HACE: busca un registro por su id.
     * CÓMO FUNCIONA: le pide al repositorio findById(). Si no lo encuentra, lanza un
     *                ReglaNegocioException con el mensaje "No se encontró el hotel" (por ejemplo).
     * LLAMA A:
     *   - repositorio()            (este archivo, lo resuelve cada hijo)
     *   - findById(...)            (viene de JpaRepository de Spring Data)
     *   - nombreEntidad()          (este archivo, lo resuelve cada hijo)
     *   - ReglaNegocioException()  (ReglaNegocioException.java)
     */
    public T buscar(Long id) {
        return repositorio().findById(id)
                .orElseThrow(() -> new ReglaNegocioException("No se encontró " + nombreEntidad()));
    }

    /**
     * QUÉ HACE: guarda un registro (lo crea si es nuevo o lo actualiza si ya existía).
     * CÓMO FUNCIONA: primero valida las reglas (si algo falla, se corta con un error)
     *                y después le pide al repositorio que lo guarde.
     * LLAMA A:
     *   - validar(...)   (este archivo o el del servicio hijo, polimorfismo)
     *   - repositorio()  (este archivo, lo resuelve cada hijo)
     *   - save(...)      (viene de JpaRepository de Spring Data)
     */
    public T guardar(T entidad) {
        validar(entidad);
        return repositorio().save(entidad);
    }

    /**
     * QUÉ HACE: borra un registro por su id.
     * CÓMO FUNCIONA: lo borra y hace flush() para que la base lo ejecute en el momento.
     *                Si la base no deja (porque otro dato lo usa, por ejemplo un hotel que tiene
     *                reservas), atrapa ese error y lanza uno con un mensaje entendible.
     * LLAMA A:
     *   - repositorio()            (este archivo, lo resuelve cada hijo)
     *   - deleteById(...)          (viene de JpaRepository de Spring Data)
     *   - flush()                  (viene de JpaRepository de Spring Data)
     *   - nombreEntidad()          (este archivo, lo resuelve cada hijo)
     *   - ReglaNegocioException()  (ReglaNegocioException.java)
     */
    public void eliminar(Long id) {
        try {
            repositorio().deleteById(id);
            repositorio().flush();
        } catch (DataIntegrityViolationException e) {
            throw new ReglaNegocioException("No se puede eliminar " + nombreEntidad()
                    + " porque tiene reservas o usuarios asociados");
        }
    }

    /**
     * QUÉ HACE: cuenta cuántos registros hay en la tabla.
     * CÓMO FUNCIONA: le pide al repositorio count().
     * LLAMA A:
     *   - repositorio()  (este archivo, lo resuelve cada hijo)
     *   - count()        (viene de JpaRepository de Spring Data)
     */
    public long contar() {
        return repositorio().count();
    }

    /**
     * Convierte un id nulo en uno imposible, para las consultas "distinto de este id".
     *
     * QUÉ HACE: si el id es null (registro nuevo) devuelve -1; si no, devuelve el mismo id.
     * CÓMO FUNCIONA: las consultas "...AndIdNot" no funcionan bien con null, así que se usa -1,
     *                que ningún registro tiene.
     * LLAMA A: ninguna función.
     */
    protected static Long idONinguno(Long id) {
        return id == null ? -1L : id;
    }
}
