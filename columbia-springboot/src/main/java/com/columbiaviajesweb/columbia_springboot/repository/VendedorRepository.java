package com.columbiaviajesweb.columbia_springboot.repository;

import com.columbiaviajesweb.columbia_springboot.entity.Vendedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositorio de vendedores: es la puerta a la tabla de la base de datos.
 * CÓMO FUNCIONA: es una interfaz sin código. Al extender JpaRepository, Spring Data le regala
 * métodos como save(), findById(), findAll(), count(), deleteById() y delete().
 * Los métodos que están escritos acá abajo también los implementa Spring solo,
 * leyendo el nombre (findBy..., existsBy..., OrderBy...).
 */
public interface VendedorRepository extends JpaRepository<Vendedor, Long> {
    /**
     * QUÉ HACE: trae todos los vendedores ordenados por apellido y después por nombre (A a Z).
     * CÓMO FUNCIONA: no tiene código: Spring Data arma la consulta SQL solo, leyendo el nombre del método
     *                (findAll + OrderBy Apellidos Asc + Nombre Asc).
     * LLAMA A: ninguna función propia. (Lo usa listarVendedores() en UsuarioService.java)
     */
    List<Vendedor> findAllByOrderByApellidosAscNombreAsc();
}
