package com.columbiaviajesweb.columbia_springboot.service;

import com.columbiaviajesweb.columbia_springboot.entity.Hotel;
import com.columbiaviajesweb.columbia_springboot.exception.ReglaNegocioException;
import com.columbiaviajesweb.columbia_springboot.repository.HotelRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de hoteles. Hereda listar, buscar, guardar, eliminar y contar de ServicioBase.java.
 */
@Service
@Transactional
public class HotelService extends ServicioBase<Hotel> {

    private final HotelRepository repo;

    /**
     * QUÉ HACE: constructor; recibe el repositorio de hoteles.
     * CÓMO FUNCIONA: Spring lo llama solo al arrancar y le pasa el repositorio ya creado.
     * LLAMA A: ninguna función.
     */
    public HotelService(HotelRepository repo) { this.repo = repo; }

    /**
     * QUÉ HACE: le dice a ServicioBase qué repositorio usar.
     * CÓMO FUNCIONA: devuelve el HotelRepository.
     * LLAMA A: ninguna función.
     */
    @Override protected JpaRepository<Hotel, Long> repositorio() { return repo; }

    /**
     * QUÉ HACE: devuelve "el hotel" para los mensajes de error de ServicioBase.
     * CÓMO FUNCIONA: devuelve un texto fijo.
     * LLAMA A: ninguna función.
     */
    @Override protected String nombreEntidad() { return "el hotel"; }

    /**
     * QUÉ HACE: antes de guardar, controla que no haya otro hotel con el mismo código.
     * CÓMO FUNCIONA: le pregunta a la base si existe ese código en otro hotel; si existe,
     *                lanza un error y no se guarda.
     * LLAMA A:
     *   - existsByCodigoIgnoreCaseAndIdNot(...)  (HotelRepository.java)
     *   - getCodigo(), getId()                   (Hotel.java, los genera Lombok)
     *   - idONinguno(...)                        (ServicioBase.java)
     *   - ReglaNegocioException(...)             (ReglaNegocioException.java)
     */
    @Override
    protected void validar(Hotel h) {
        if (repo.existsByCodigoIgnoreCaseAndIdNot(h.getCodigo(), idONinguno(h.getId()))) {
            throw new ReglaNegocioException("Ya existe un hotel con el código " + h.getCodigo());
        }
    }

    /**
     * QUÉ HACE: devuelve todos los hoteles ordenados por ciudad y nombre.
     * CÓMO FUNCIONA: pisa el listar() de ServicioBase para traerlos ordenados.
     * LLAMA A:
     *   - findAllByOrderByCiudadAscNombreAsc()  (HotelRepository.java)
     */
    @Override
    public List<Hotel> listar() { return repo.findAllByOrderByCiudadAscNombreAsc(); }
}
