package com.columbiaviajesweb.columbia_springboot.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Turista que contrata los servicios de la cadena. Solo puede consultar su información.
 */
@Entity
@Table(name = "clientes")
@Getter
@Setter
public class Cliente extends Usuario {

    /** Sucursal que contrató el turista. */
    @ManyToOne
    @JoinColumn(name = "sucursal_id")
    private Sucursal sucursal;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.REMOVE)
    @OrderBy("fechaReserva DESC")
    private List<Reserva> reservas = new ArrayList<>();

    /**
     * QUÉ HACE: dice que este usuario es un cliente.
     * CÓMO FUNCIONA: redefine el método abstracto de Usuario y devuelve siempre Rol.CLIENTE.
     * LLAMA A: ninguna función.
     */
    @Override public Rol getRol() { return Rol.CLIENTE; }

    /**
     * QUÉ HACE: indica a qué página va el cliente cuando inicia sesión.
     * CÓMO FUNCIONA: devuelve la ruta "/cliente/mis-reservas".
     * LLAMA A: ninguna función.
     */
    @Override public String getPaginaInicio() { return "/cliente/mis-reservas"; }

    /**
     * QUÉ HACE: permite que el cliente vea sus propias reservas (solo mirar, no cambiar).
     * CÓMO FUNCIONA: pisa el "false" que viene de Usuario y devuelve true.
     * LLAMA A: ninguna función.
     */
    @Override public boolean puedeVerMisReservas() { return true; }

    /**
     * QUÉ HACE: calcula cuánta plata gastó el turista sumando todas sus reservas.
     * CÓMO FUNCIONA: recorre la lista de reservas con un stream, toma el importe de cada una
     *                y los suma.
     * LLAMA A:
     *   - getImporte()  (Reserva.java, lo genera Lombok con @Getter)
     */
    public double getTotalGastado() {
        return reservas.stream().mapToDouble(Reserva::getImporte).sum();
    }
}
