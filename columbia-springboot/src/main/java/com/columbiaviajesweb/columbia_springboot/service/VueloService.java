package com.columbiaviajesweb.columbia_springboot.service;

import com.columbiaviajesweb.columbia_springboot.entity.Vuelo;
import com.columbiaviajesweb.columbia_springboot.exception.ReglaNegocioException;
import com.columbiaviajesweb.columbia_springboot.repository.VueloRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio de vuelos. Hereda listar, buscar, guardar, eliminar y contar de ServicioBase.java.
 */
@Service
@Transactional
public class VueloService extends ServicioBase<Vuelo> {

    private final VueloRepository repo;

    /**
     * QUÉ HACE: constructor; recibe el repositorio de vuelos.
     * CÓMO FUNCIONA: Spring lo llama solo al arrancar y le pasa el repositorio ya creado.
     * LLAMA A: ninguna función.
     */
    public VueloService(VueloRepository repo) { this.repo = repo; }

    /**
     * QUÉ HACE: le dice a ServicioBase qué repositorio usar.
     * CÓMO FUNCIONA: devuelve el VueloRepository.
     * LLAMA A: ninguna función.
     */
    @Override protected JpaRepository<Vuelo, Long> repositorio() { return repo; }

    /**
     * QUÉ HACE: devuelve "el vuelo" para los mensajes de error de ServicioBase.
     * CÓMO FUNCIONA: devuelve un texto fijo.
     * LLAMA A: ninguna función.
     */
    @Override protected String nombreEntidad() { return "el vuelo"; }

    /**
     * QUÉ HACE: antes de guardar, controla que no haya otro vuelo con el mismo número.
     * CÓMO FUNCIONA: le pregunta a la base si existe ese número en otro vuelo; si existe,
     *                lanza un error y no se guarda.
     * LLAMA A:
     *   - existsByNumeroIgnoreCaseAndIdNot(...)  (VueloRepository.java)
     *   - getNumero(), getId()                   (Vuelo.java, los genera Lombok)
     *   - idONinguno(...)                        (ServicioBase.java)
     *   - ReglaNegocioException(...)             (ReglaNegocioException.java)
     */
    @Override
    protected void validar(Vuelo v) {
        if (repo.existsByNumeroIgnoreCaseAndIdNot(v.getNumero(), idONinguno(v.getId()))) {
            throw new ReglaNegocioException("Ya existe un vuelo con el número " + v.getNumero());
        }
    }

    /**
     * QUÉ HACE: devuelve todos los vuelos ordenados por fecha y hora.
     * CÓMO FUNCIONA: pisa el listar() de ServicioBase para traerlos ordenados.
     * LLAMA A:
     *   - findAllByOrderByFechaHoraAsc()  (VueloRepository.java)
     */
    @Override
    public List<Vuelo> listar() { return repo.findAllByOrderByFechaHoraAsc(); }

    /**
     * QUÉ HACE: devuelve los 5 próximos vuelos que todavía no salieron
     *           (para el tablero de la portada y el panel).
     * CÓMO FUNCIONA: le pasa al repositorio la fecha y hora de ahora.
     * LLAMA A:
     *   - findTop5ByFechaHoraAfterOrderByFechaHoraAsc(...)  (VueloRepository.java)
     *   - LocalDateTime.now()                               (de Java, fecha y hora actual)
     */
    public List<Vuelo> proximos() {
        return repo.findTop5ByFechaHoraAfterOrderByFechaHoraAsc(LocalDateTime.now());
    }
}
