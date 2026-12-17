package com.columbiaviajesweb.columbia_springboot.repository;

import com.columbiaviajesweb.columbia_springboot.entity.Vuelo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio de vuelos: es la puerta a la tabla de la base de datos.
 * CÓMO FUNCIONA: es una interfaz sin código. Al extender JpaRepository, Spring Data le regala
 * métodos como save(), findById(), findAll(), count(), deleteById() y delete().
 * Los métodos que están escritos acá abajo también los implementa Spring solo,
 * leyendo el nombre (findBy..., existsBy..., OrderBy...).
 */
public interface VueloRepository extends JpaRepository<Vuelo, Long> {
    /**
     * QUÉ HACE: dice si ya hay OTRO vuelo con ese número (sin importar mayúsculas),
     *           dejando afuera al que tiene el id indicado (el que se está editando).
     * CÓMO FUNCIONA: no tiene código: Spring Data arma la consulta SQL solo, leyendo el nombre del método
     *                (existsBy + Numero IgnoreCase + And Id Not).
     * LLAMA A: ninguna función propia. (Lo usa validar() en VueloService.java)
     */
    boolean existsByNumeroIgnoreCaseAndIdNot(String numero, Long id);

    /**
     * QUÉ HACE: trae todos los vuelos ordenados por fecha y hora (el más cercano primero).
     * CÓMO FUNCIONA: no tiene código: Spring Data arma la consulta SQL solo, leyendo el nombre del método.
     * LLAMA A: ninguna función propia. (Lo usa listar() en VueloService.java)
     */
    List<Vuelo> findAllByOrderByFechaHoraAsc();

    /**
     * QUÉ HACE: trae los 5 próximos vuelos que salen después de la fecha "desde".
     * CÓMO FUNCIONA: no tiene código: Spring Data arma la consulta SQL solo, leyendo el nombre del método
     *                (findTop5 + FechaHora After + OrderBy FechaHora Asc).
     * LLAMA A: ninguna función propia. (Lo usa proximos() en VueloService.java)
     */
    List<Vuelo> findTop5ByFechaHoraAfterOrderByFechaHoraAsc(LocalDateTime desde);
}
