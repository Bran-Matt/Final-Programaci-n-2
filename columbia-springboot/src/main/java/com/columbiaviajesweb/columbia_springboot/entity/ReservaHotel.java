package com.columbiaviajesweb.columbia_springboot.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Reserva de hospedaje en un hotel, con régimen y fechas de llegada y partida.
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

    public Integer getPersonas() {
        return personas == null || personas < 1 ? 1 : personas;
    }

    public long getNoches() {
        return ChronoUnit.DAYS.between(fechaLlegada, fechaPartida);
    }

    @Override
    public double calcularImporte() {
        // noches x precio por persona por noche x personas x recargo del régimen
        return getNoches() * hotel.getPrecioNoche() * getPersonas() * regimen.getFactorPrecio();
    }

    @Override public String getTipo() { return "Hotel"; }
    @Override public String getIcono() { return "bi-building"; }

    @Override
    public String getDescripcion() {
        return hotel.getNombre() + " · " + hotel.getCiudad();
    }

    @Override
    public String getDetalle() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return getPersonas() + (getPersonas() == 1 ? " persona · " : " personas · ")
                + regimen.getEtiqueta() + " · " + fechaLlegada.format(f) + " al " + fechaPartida.format(f)
                + " (" + getNoches() + " noches)";
    }
}
