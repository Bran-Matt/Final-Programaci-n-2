package com.columbiaviajesweb.columbia_springboot.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Vendedor de una sucursal. Administra clientes y reservas, y factura por cada reserva que hace.
 */
@Entity
@Table(name = "vendedores")
@Getter
@Setter
public class Vendedor extends Usuario {

    @ManyToOne
    @JoinColumn(name = "sucursal_id")
    private Sucursal sucursal;

    @OneToMany(mappedBy = "vendedor")
    private List<Reserva> reservas = new ArrayList<>();

    /**
     * QUÉ HACE: dice que este usuario es un vendedor.
     * CÓMO FUNCIONA: redefine el método abstracto de Usuario y devuelve siempre Rol.VENDEDOR.
     * LLAMA A: ninguna función.
     */
    @Override public Rol getRol() { return Rol.VENDEDOR; }

    /**
     * QUÉ HACE: indica a qué página va el vendedor cuando inicia sesión.
     * CÓMO FUNCIONA: devuelve la ruta "/panel" (ahí PanelController.java le muestra su panel personal).
     * LLAMA A: ninguna función.
     */
    @Override public String getPaginaInicio() { return "/panel"; }

    /**
     * QUÉ HACE: permite que el vendedor gestione clientes y reservas.
     * CÓMO FUNCIONA: pisa el "false" que viene de Usuario y devuelve true.
     * LLAMA A: ninguna función.
     */
    @Override public boolean puedeGestionarReservas() { return true; }

    /**
     * QUÉ HACE: calcula cuánto facturó el vendedor (la suma de todo lo que vendió).
     * CÓMO FUNCIONA: recorre sus reservas con un stream, toma el importe de cada una y los suma.
     *                No importa si es de vuelo o de hotel: cada una ya tiene su importe calculado.
     * LLAMA A:
     *   - getImporte()  (Reserva.java, lo genera Lombok)
     */
    public double getTotalFacturado() {
        return reservas.stream().mapToDouble(Reserva::getImporte).sum();
    }

    /**
     * QUÉ HACE: devuelve cuántas reservas vendió.
     * CÓMO FUNCIONA: devuelve el tamaño de la lista de reservas.
     * LLAMA A:
     *   - size()  (de Java, cantidad de elementos de la lista)
     */
    public int getCantidadReservas() {
        return reservas.size();
    }
}
