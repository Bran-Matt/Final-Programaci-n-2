package com.columbiaviajesweb.columbia_springboot.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Reserva de hospedaje en un hotel, con régimen y fechas de llegada y partida.
 * Los getters y setters que no están escritos (getHotel(), setRegimen(), etc.) los genera Lombok.
 */
@Entity
@DiscriminatorValue("HOTEL")
@Getter
@Setter
public class ReservaHotel extends Reserva {

    @ManyToOne
    @JoinColumn(name = "hotel_id")
    private Hotel hotel;

    @Enumerated(EnumType.STRING)
    @Column(name = "regimen", length = 20)
    private Regimen regimen;

    @Column(name = "fecha_llegada")
    private LocalDate fechaLlegada;

    @Column(name = "fecha_partida")
    private LocalDate fechaPartida;

    /**
     * Cantidad de personas de la reserva. Cada persona ocupa una plaza del hotel.
     * La columna admite null para no romper reservas viejas: en ese caso se toma 1 persona.
     */
    @Column(name = "personas")
    private Integer personas = 1;

    /**
     * QUÉ HACE: devuelve cuántas personas tiene la reserva.
     * CÓMO FUNCIONA: si el dato está vacío (null) o es menor a 1, devuelve 1; si no, devuelve
     *                el valor guardado. Así las reservas viejas sin este dato cuentan como 1 persona.
     *                (Este getter está escrito a mano y reemplaza al que generaría Lombok.)
     * LLAMA A: ninguna función.
     */
    public Integer getPersonas() {
        return personas == null || personas < 1 ? 1 : personas;
    }

    /**
     * QUÉ HACE: calcula cuántas noches dura la estadía.
     * CÓMO FUNCIONA: cuenta los días entre la fecha de llegada y la de partida.
     * LLAMA A:
     *   - ChronoUnit.DAYS.between(...)  (de Java, cuenta días entre dos fechas)
     */
    public long getNoches() {
        return ChronoUnit.DAYS.between(fechaLlegada, fechaPartida);
    }

    /**
     * QUÉ HACE: calcula el precio de la reserva de hotel.
     * CÓMO FUNCIONA: noches x precio por noche del hotel x personas x recargo del régimen.
     *                Redefine el método abstracto de Reserva (polimorfismo).
     * LLAMA A:
     *   - getNoches()         (este archivo)
     *   - getPrecioNoche()    (Hotel.java, lo genera Lombok)
     *   - getPersonas()       (este archivo)
     *   - getFactorPrecio()   (Regimen.java)
     */
    @Override
    public double calcularImporte() {
        // noches x precio por persona por noche x personas x recargo del régimen
        return getNoches() * hotel.getPrecioNoche() * getPersonas() * regimen.getFactorPrecio();
    }

    /**
     * QUÉ HACE: devuelve el texto "Hotel" para mostrar el tipo de reserva.
     * CÓMO FUNCIONA: redefine el método abstracto de Reserva.
     * LLAMA A: ninguna función.
     */
    @Override public String getTipo() { return "Hotel"; }

    /**
     * QUÉ HACE: devuelve el ícono de Bootstrap de un edificio.
     * CÓMO FUNCIONA: redefine el método abstracto de Reserva.
     * LLAMA A: ninguna función.
     */
    @Override public String getIcono() { return "bi-building"; }

    /**
     * QUÉ HACE: arma una descripción corta, por ejemplo "Llao Llao Resort · Bariloche".
     * CÓMO FUNCIONA: junta el nombre y la ciudad del hotel.
     * LLAMA A:
     *   - getNombre()  (Hotel.java, lo genera Lombok)
     *   - getCiudad()  (Hotel.java, lo genera Lombok)
     */
    @Override
    public String getDescripcion() {
        return hotel.getNombre() + " · " + hotel.getCiudad();
    }

    /**
     * QUÉ HACE: arma el detalle, por ejemplo "2 personas · Media pensión · 01/01/2027 al 04/01/2027 (3 noches)".
     * CÓMO FUNCIONA: crea un formato de fecha dd/MM/yyyy y va pegando los textos.
     *                Usa "persona" o "personas" según si es 1 o más.
     * LLAMA A:
     *   - DateTimeFormatter.ofPattern(...)  (de Java, define el formato de fecha)
     *   - getPersonas()                     (este archivo)
     *   - getEtiqueta()                     (Regimen.java)
     *   - format(...)                       (de Java, LocalDate pasa la fecha a texto)
     *   - getNoches()                       (este archivo)
     */
    @Override
    public String getDetalle() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return getPersonas() + (getPersonas() == 1 ? " persona · " : " personas · ")
                + regimen.getEtiqueta() + " · " + fechaLlegada.format(f) + " al " + fechaPartida.format(f)
                + " (" + getNoches() + " noches)";
    }
}
