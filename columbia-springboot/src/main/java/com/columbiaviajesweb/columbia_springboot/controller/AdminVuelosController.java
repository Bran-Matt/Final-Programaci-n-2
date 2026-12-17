package com.columbiaviajesweb.columbia_springboot.controller;

import com.columbiaviajesweb.columbia_springboot.entity.Vuelo;
import com.columbiaviajesweb.columbia_springboot.service.VueloService;
import com.columbiaviajesweb.columbia_springboot.service.ServicioBase;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Alta, baja y modificación de vuelos (solo administradores).
 * Hereda de CrudController.java las páginas de nuevo, editar, guardar y eliminar;
 * acá solo se completan los datos que cambian.
 */
@Controller
@RequestMapping("/admin/vuelos")
public class AdminVuelosController extends CrudController<Vuelo> {

    private final VueloService vueloService;

    /**
     * QUÉ HACE: constructor; recibe el servicio de vuelos.
     * CÓMO FUNCIONA: Spring lo llama solo al arrancar y le pasa el servicio ya creado.
     * LLAMA A: ninguna función.
     */
    public AdminVuelosController(VueloService vueloService) { this.vueloService = vueloService; }

    /**
     * QUÉ HACE: le dice a CrudController qué servicio usar para buscar, guardar y eliminar.
     * CÓMO FUNCIONA: devuelve el VueloService.
     * LLAMA A: ninguna función.
     */
    @Override protected ServicioBase<Vuelo> servicio() { return vueloService; }

    /**
     * QUÉ HACE: crea un vuelo vacío para el formulario de alta.
     * CÓMO FUNCIONA: hace new Vuelo().
     * LLAMA A:
     *   - Vuelo()  (constructor de Vuelo.java)
     */
    @Override protected Vuelo nueva() { return new Vuelo(); }

    /**
     * QUÉ HACE: devuelve "Vuelo" para armar títulos y mensajes ("Vuelo guardado correctamente").
     * CÓMO FUNCIONA: devuelve un texto fijo.
     * LLAMA A: ninguna función.
     */
    @Override protected String nombre() { return "Vuelo"; }

    /**
     * QUÉ HACE: indica qué página HTML es el formulario (templates/admin/vuelo-form.html).
     * CÓMO FUNCIONA: devuelve el nombre de la plantilla.
     * LLAMA A: ninguna función.
     */
    @Override protected String vistaFormulario() { return "admin/vuelo-form"; }

    /**
     * QUÉ HACE: indica a qué página volver después de guardar o eliminar (el listado del catálogo).
     * CÓMO FUNCIONA: devuelve la ruta.
     * LLAMA A: ninguna función.
     */
    @Override protected String urlListado() { return "/vuelos"; }
}
