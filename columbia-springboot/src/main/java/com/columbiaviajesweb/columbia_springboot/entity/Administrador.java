package com.columbiaviajesweb.columbia_springboot.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Administrador del sistema: administra todo.
 */
@Entity
@Table(name = "administradores")
public class Administrador extends Usuario {

    /**
     * QUÉ HACE: dice que este usuario es un administrador.
     * CÓMO FUNCIONA: redefine el método abstracto de Usuario y devuelve siempre Rol.ADMINISTRADOR.
     * LLAMA A: ninguna función.
     */
    @Override public Rol getRol() { return Rol.ADMINISTRADOR; }

    /**
     * QUÉ HACE: indica a qué página va el administrador cuando inicia sesión.
     * CÓMO FUNCIONA: devuelve la ruta "/panel" (el panel con los números del negocio).
     * LLAMA A: ninguna función.
     */
    @Override public String getPaginaInicio() { return "/panel"; }

    /**
     * QUÉ HACE: permite que el administrador gestione clientes y reservas.
     * CÓMO FUNCIONA: pisa el "false" que viene de Usuario y devuelve true.
     * LLAMA A: ninguna función.
     */
    @Override public boolean puedeGestionarReservas() { return true; }

    /**
     * QUÉ HACE: permite que el administrador entre a la sección /admin
     *           (sucursales, hoteles, vuelos y usuarios).
     * CÓMO FUNCIONA: pisa el "false" que viene de Usuario y devuelve true.
     * LLAMA A: ninguna función.
     */
    @Override public boolean puedeAdministrar() { return true; }

    /**
     * QUÉ HACE: permite que el administrador vea el ranking de vendedores.
     * CÓMO FUNCIONA: pisa el "false" que viene de Usuario y devuelve true.
     * LLAMA A: ninguna función.
     */
    @Override public boolean puedeVerRanking() { return true; }
}
