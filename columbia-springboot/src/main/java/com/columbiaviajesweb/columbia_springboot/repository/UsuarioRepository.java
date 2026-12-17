package com.columbiaviajesweb.columbia_springboot.repository;

import com.columbiaviajesweb.columbia_springboot.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio de usuarios (de todos los roles): es la puerta a la tabla de la base de datos.
 * CÓMO FUNCIONA: es una interfaz sin código. Al extender JpaRepository, Spring Data le regala
 * métodos como save(), findById(), findAll(), count(), deleteById() y delete().
 * Los métodos que están escritos acá abajo también los implementa Spring solo,
 * leyendo el nombre (findBy..., existsBy..., OrderBy...).
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    /**
     * QUÉ HACE: busca un usuario por su código (sin importar mayúsculas). Devuelve un Optional:
     *           una "cajita" que puede venir con el usuario adentro o vacía si no existe.
     * CÓMO FUNCIONA: no tiene código: Spring Data arma la consulta SQL solo, leyendo el nombre del método.
     * LLAMA A: ninguna función propia. (Lo usan autenticar() en UsuarioService.java,
     *          run() y usuario() en DatosIniciales.java)
     */
    Optional<Usuario> findByCodigoIgnoreCase(String codigo);

    /**
     * QUÉ HACE: dice si ya hay OTRO usuario con ese código (sin importar mayúsculas),
     *           dejando afuera al que tiene el id indicado (el que se está editando).
     * CÓMO FUNCIONA: no tiene código: Spring Data arma la consulta SQL solo, leyendo el nombre del método
     *                (existsBy + Codigo IgnoreCase + And Id Not).
     * LLAMA A: ninguna función propia. (Lo usa guardar() en UsuarioService.java)
     */
    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);
}
