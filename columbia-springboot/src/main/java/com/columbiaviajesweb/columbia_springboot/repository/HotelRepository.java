package com.columbiaviajesweb.columbia_springboot.repository;

import com.columbiaviajesweb.columbia_springboot.entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositorio de hoteles: es la puerta a la tabla de la base de datos.
 * CÓMO FUNCIONA: es una interfaz sin código. Al extender JpaRepository, Spring Data le regala
 * métodos como save(), findById(), findAll(), count(), deleteById() y delete().
 * Los métodos que están escritos acá abajo también los implementa Spring solo,
 * leyendo el nombre (findBy..., existsBy..., OrderBy...).
 */
public interface HotelRepository extends JpaRepository<Hotel, Long> {
    /**
     * QUÉ HACE: dice si ya hay OTRO hotel con ese código (sin importar mayúsculas),
     *           dejando afuera al que tiene el id indicado (el que se está editando).
     * CÓMO FUNCIONA: no tiene código: Spring Data arma la consulta SQL solo, leyendo el nombre del método
     *                (existsBy + Codigo IgnoreCase + And Id Not).
     * LLAMA A: ninguna función propia. (Lo usa validar() en HotelService.java)
     */
    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);

    /**
     * QUÉ HACE: trae todos los hoteles ordenados por ciudad y después por nombre.
     * CÓMO FUNCIONA: no tiene código: Spring Data arma la consulta SQL solo, leyendo el nombre del método.
     * LLAMA A: ninguna función propia. (Lo usa listar() en HotelService.java)
     */
    List<Hotel> findAllByOrderByCiudadAscNombreAsc();
}
