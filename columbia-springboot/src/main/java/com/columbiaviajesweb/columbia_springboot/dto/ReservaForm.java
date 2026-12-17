package com.columbiaviajesweb.columbia_springboot.dto;

import com.columbiaviajesweb.columbia_springboot.entity.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Datos del formulario de reserva. Sirve para los dos tipos (vuelo y hotel).
 * Los getters y setters (getClienteId(), setPersonas(), etc.) los genera Lombok con @Getter y @Setter.
 */
@Getter
@Setter
public class ReservaForm {

    private Long id;
    private Long clienteId;
    private Long vendedorId;

    // Vuelo
    private Long vueloId;
    private ClaseVuelo clase = ClaseVuelo.TURISTA;

    // Hotel
    private Long hotelId;
    private Regimen regimen = Regimen.MEDIA_PENSION;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaLlegada;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaPartida;
    private Integer personas = 1;

    /**
     * QUÉ HACE: arma un formulario ya lleno a partir de una reserva que existe
     *           (se usa para la pantalla "Editar reserva").
     * CÓMO FUNCIONA: copia el id, el cliente y el vendedor (si tiene). Después pregunta de qué
     *                tipo es la reserva con instanceof: si es de vuelo copia vuelo y clase;
     *                si es de hotel copia hotel, régimen, fechas y personas.
     * LLAMA A:
     *   - getId(), getCliente(), getVendedor()           (Reserva.java, los genera Lombok)
     *   - getId()                                        (Cliente.java / Vendedor.java / Vuelo.java / Hotel.java, Lombok)
     *   - getVuelo(), getClase()                         (ReservaVuelo.java, los genera Lombok)
     *   - getHotel(), getRegimen(), getFechaLlegada(), getFechaPartida()  (ReservaHotel.java, Lombok)
     *   - getPersonas()                                  (ReservaHotel.java)
     */
    public static ReservaForm desde(Reserva r) {
        ReservaForm f = new ReservaForm();
        f.id = r.getId();
        f.clienteId = r.getCliente().getId();
        f.vendedorId = r.getVendedor() == null ? null : r.getVendedor().getId();
        if (r instanceof ReservaVuelo rv) {
            f.vueloId = rv.getVuelo().getId();
            f.clase = rv.getClase();
        } else if (r instanceof ReservaHotel rh) {
            f.hotelId = rh.getHotel().getId();
            f.regimen = rh.getRegimen();
            f.fechaLlegada = rh.getFechaLlegada();
            f.fechaPartida = rh.getFechaPartida();
            f.personas = rh.getPersonas();
        }
        return f;
    }
}
