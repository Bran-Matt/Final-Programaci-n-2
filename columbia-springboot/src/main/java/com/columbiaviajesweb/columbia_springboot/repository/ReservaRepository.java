package com.columbiaviajesweb.columbia_springboot.repository;

import com.columbiaviajesweb.columbia_springboot.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * Repositorio de reservas (de vuelo y de hotel): es la puerta a la tabla de la base de datos.
 * CÓMO FUNCIONA: es una interfaz sin código. Al extender JpaRepository, Spring Data le regala
 * métodos como save(), findById(), findAll(), count(), deleteById() y delete().
 * Los métodos que están escritos acá abajo también los implementa Spring solo,
 * leyendo el nombre (findBy..., existsBy..., OrderBy...).
 * Los que tienen @Query traen la consulta escrita a mano en JPQL (parecido a SQL, pero con clases).
 */
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    /**
     * QUÉ HACE: trae todas las reservas, de la más nueva a la más vieja.
     * CÓMO FUNCIONA: no tiene código: Spring Data arma la consulta SQL solo, leyendo el nombre del método.
     * LLAMA A: ninguna función propia. (Lo usa listar() en ReservaService.java)
     */
    List<Reserva> findAllByOrderByFechaReservaDesc();

    /**
     * Deja sin vendedor las ventas de un vendedor (sin recalcular importes).
     *
     * QUÉ HACE: a todas las reservas de ese vendedor les pone vendedor = null.
     * CÓMO FUNCIONA: ejecuta el UPDATE escrito en @Query. @Modifying avisa que cambia datos;
     *                flush/clear sincronizan y limpian la memoria de JPA antes y después.
     *                Devuelve cuántas reservas cambió.
     * LLAMA A: ninguna función propia. (Lo usa cambiarRol() en UsuarioService.java)
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Reserva r set r.vendedor = null where r.vendedor = :vendedor")
    int quitarVendedor(@Param("vendedor") Vendedor vendedor);

    /**
     * QUÉ HACE: trae las 5 reservas más nuevas.
     * CÓMO FUNCIONA: no tiene código: Spring Data arma la consulta SQL solo, leyendo el nombre del método.
     * LLAMA A: ninguna función propia. (Lo usa ultimas() en ReservaService.java)
     */
    List<Reserva> findTop5ByOrderByFechaReservaDesc();

    /**
     * QUÉ HACE: trae las reservas que vendió un vendedor, de la más nueva a la más vieja.
     * CÓMO FUNCIONA: no tiene código: Spring Data arma la consulta SQL solo, leyendo el nombre del método.
     * LLAMA A: ninguna función propia. (Lo usa delVendedor() en ReservaService.java)
     */
    List<Reserva> findByVendedorOrderByFechaReservaDesc(Vendedor vendedor);

    /**
     * QUÉ HACE: suma el importe de todas las reservas (la facturación total).
     * CÓMO FUNCIONA: ejecuta la consulta de @Query; coalesce devuelve 0 si no hay reservas.
     * LLAMA A: ninguna función propia. (Lo usa facturacionTotal() en ReservaService.java)
     */
    @Query("select coalesce(sum(r.importe), 0) from Reserva r")
    double sumarImportes();

    /**
     * Pasajes ya vendidos de un vuelo en una clase, sin contar la reserva que se está editando.
     *
     * QUÉ HACE: cuenta cuántos pasajes se vendieron de ese vuelo en esa clase.
     * CÓMO FUNCIONA: ejecuta el COUNT de @Query. Deja afuera la reserva con id "excluirId"
     *                para que, al editar, no se cuente a sí misma.
     * LLAMA A: ninguna función propia. (Lo usa plazasLibres() en ReservaService.java)
     */
    @Query("""
           select count(r) from ReservaVuelo r
           where r.vuelo = :vuelo and r.clase = :clase and r.id <> :excluirId
           """)
    long contarPasajes(@Param("vuelo") Vuelo vuelo, @Param("clase") ClaseVuelo clase,
                       @Param("excluirId") Long excluirId);

    /**
     * Plazas ocupadas en un hotel: suma las personas de las reservas que se superponen
     * con el rango [llegada, partida). Las reservas viejas sin dato cuentan como 1 persona.
     *
     * QUÉ HACE: cuenta cuántas personas hay alojadas en el hotel en esas fechas.
     * CÓMO FUNCIONA: ejecuta el SUM de @Query. Una reserva se "pisa" con las fechas pedidas
     *                si llega antes de la partida pedida y se va después de la llegada pedida.
     *                Deja afuera la reserva "excluirId" (la que se está editando).
     * LLAMA A: ninguna función propia. (Lo usan validarHotel() y plazasOcupadasHoy() en ReservaService.java)
     */
    @Query("""
           select coalesce(sum(coalesce(r.personas, 1)), 0) from ReservaHotel r
           where r.hotel = :hotel and r.fechaLlegada < :partida and r.fechaPartida > :llegada
             and r.id <> :excluirId
           """)
    long contarOcupacion(@Param("hotel") Hotel hotel, @Param("llegada") LocalDate llegada,
                         @Param("partida") LocalDate partida, @Param("excluirId") Long excluirId);
}
