package com.columbiaviajesweb.columbia_springboot.service;

import com.columbiaviajesweb.columbia_springboot.entity.Sucursal;
import com.columbiaviajesweb.columbia_springboot.exception.ReglaNegocioException;
import com.columbiaviajesweb.columbia_springboot.repository.SucursalRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de sucursales. Hereda listar, buscar, guardar, eliminar y contar de ServicioBase.java.
 */
@Service
@Transactional
public class SucursalService extends ServicioBase<Sucursal> {

    private final SucursalRepository repo;

    /**
     * QUÉ HACE: constructor; recibe el repositorio de sucursales.
     * CÓMO FUNCIONA: Spring lo llama solo al arrancar y le pasa el repositorio ya creado.
     * LLAMA A: ninguna función.
     */
    public SucursalService(SucursalRepository repo) { this.repo = repo; }

    /**
     * QUÉ HACE: le dice a ServicioBase qué repositorio usar.
     * CÓMO FUNCIONA: devuelve el SucursalRepository.
     * LLAMA A: ninguna función.
     */
    @Override protected JpaRepository<Sucursal, Long> repositorio() { return repo; }

    /**
     * QUÉ HACE: devuelve "la sucursal" para los mensajes de error de ServicioBase.
     * CÓMO FUNCIONA: devuelve un texto fijo.
     * LLAMA A: ninguna función.
     */
    @Override protected String nombreEntidad() { return "la sucursal"; }

    /**
     * QUÉ HACE: antes de guardar, controla que no haya otra sucursal con el mismo código.
     * CÓMO FUNCIONA: le pregunta a la base si existe ese código en otra sucursal; si existe,
     *                lanza un error y no se guarda.
     * LLAMA A:
     *   - existsByCodigoIgnoreCaseAndIdNot(...)  (SucursalRepository.java)
     *   - getCodigo(), getId()                   (Sucursal.java, los genera Lombok)
     *   - idONinguno(...)                        (ServicioBase.java)
     *   - ReglaNegocioException(...)             (ReglaNegocioException.java)
     */
    @Override
    protected void validar(Sucursal s) {
        if (repo.existsByCodigoIgnoreCaseAndIdNot(s.getCodigo(), idONinguno(s.getId()))) {
            throw new ReglaNegocioException("Ya existe una sucursal con el código " + s.getCodigo());
        }
    }

    /**
     * QUÉ HACE: devuelve todas las sucursales ordenadas por código.
     * CÓMO FUNCIONA: pisa el listar() de ServicioBase para traerlas ordenadas.
     * LLAMA A:
     *   - findAllByOrderByCodigoAsc()  (SucursalRepository.java)
     */
    @Override
    public List<Sucursal> listar() { return repo.findAllByOrderByCodigoAsc(); }
}
