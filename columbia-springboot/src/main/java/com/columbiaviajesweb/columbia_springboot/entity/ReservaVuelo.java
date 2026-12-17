package com.columbiaviajesweb.columbia_springboot.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.format.DateTimeFormatter;

/**
 * Reserva de un pasaje en un vuelo, en clase turista o primera.
 * Los getters y setters (getVuelo(), setClase(), etc.) los genera Lombok.
 */
@Entity
@DiscriminatorValue("VUELO")
@Getter
@Setter
public class ReservaVuelo extends Reserva {

    @ManyToOne
    @JoinColumn(name = "vuelo_id")
    private Vuelo vuelo;

    @Enumerated(EnumType.STRING)
    @Column(name = "clase", length = 10)
    private ClaseVuelo clase;

    /**
     * QUÉ HACE: calcula el precio del pasaje.
     * CÓMO FUNCIONA: le pide al vuelo el precio de la clase elegida (turista o primera).
     *                Redefine el método abstracto de Reserva (polimorfismo).
     * LLAMA A:
     *   - getPrecio(clase)  (Vuelo.java)
     */
    @Override
    public double calcularImporte() {
        return vuelo.getPrecio(clase);
    }

    /**
     * QUÉ HACE: devuelve el texto "Vuelo" para mostrar el tipo de reserva.
     * CÓMO FUNCIONA: redefine el método abstracto de Reserva.
     * LLAMA A: ninguna función.
     */
    @Override public String getTipo() { return "Vuelo"; }

    /**
     * QUÉ HACE: devuelve el ícono de Bootstrap de un avión.
     * CÓMO FUNCIONA: redefine el método abstracto de Reserva.
     * LLAMA A: ninguna función.
     */
    @Override public String getIcono() { return "bi-airplane"; }

    /**
     * QUÉ HACE: arma una descripción corta, por ejemplo "Vuelo CV101 · Buenos Aires → Bariloche".
     * CÓMO FUNCIONA: junta el número del vuelo y su ruta.
     * LLAMA A:
     *   - getNumero()  (Vuelo.java, lo genera Lombok)
     *   - getRuta()    (Vuelo.java)
     */
    @Override
    public String getDescripcion() {
        return "Vuelo " + vuelo.getNumero() + " · " + vuelo.getRuta();
    }

    /**
     * QUÉ HACE: arma el detalle, por ejemplo "Clase Turista · 27/12/2026 08:30".
     * CÓMO FUNCIONA: junta la clase y la fecha/hora del vuelo con formato dd/MM/yyyy HH:mm.
     * LLAMA A:
     *   - getEtiqueta()                     (ClaseVuelo.java)
     *   - getFechaHora()                    (Vuelo.java, lo genera Lombok)
     *   - DateTimeFormatter.ofPattern(...)  (de Java, define el formato de fecha)
     *   - format(...)                       (de Java, pasa la fecha a texto)
     */
    @Override
    public String getDetalle() {
        return "Clase " + clase.getEtiqueta() + " · "
                + vuelo.getFechaHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}
