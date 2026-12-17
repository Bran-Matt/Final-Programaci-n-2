package com.columbiaviajesweb.columbia_springboot.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Dueño de la cadena: consulta el listado de vendedores ordenado por facturación.
 */
@Entity
@Table(name = "duenios")
public class Duenio extends Usuario {

    /**
     * QUÉ HACE: dice que este usuario es el dueño.
     * CÓMO FUNCIONA: redefine el método abstracto de Usuario y devuelve siempre Rol.DUENIO.
     * LLAMA A: ninguna función.
     */
    @Override public Rol getRol() { return Rol.DUENIO; }

    /**
     * QUÉ HACE: indica a qué página va el dueño cuando inicia sesión.
     * CÓMO FUNCIONA: devuelve la ruta "/duenio/ranking".
     * LLAMA A: ninguna función.
     */
    @Override public String getPaginaInicio() { return "/duenio/ranking"; }

    /**
     * QUÉ HACE: permite que el dueño vea el ranking de vendedores.
     * CÓMO FUNCIONA: pisa el "false" que viene de Usuario y devuelve true.
     * LLAMA A: ninguna función.
     */
    @Override public boolean puedeVerRanking() { return true; }
}
