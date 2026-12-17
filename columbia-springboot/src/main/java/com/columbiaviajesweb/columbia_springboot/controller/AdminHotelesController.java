package com.columbiaviajesweb.columbia_springboot.controller;

import com.columbiaviajesweb.columbia_springboot.entity.Hotel;
import com.columbiaviajesweb.columbia_springboot.service.HotelService;
import com.columbiaviajesweb.columbia_springboot.service.ServicioBase;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Alta, baja y modificación de hoteles (solo administradores).
 * Hereda de CrudController.java las páginas de nuevo, editar, guardar y eliminar;
 * acá solo se completan los datos que cambian.
 */
@Controller
@RequestMapping("/admin/hoteles")
public class AdminHotelesController extends CrudController<Hotel> {

    private final HotelService hotelService;

    /**
     * QUÉ HACE: constructor; recibe el servicio de hoteles.
     * CÓMO FUNCIONA: Spring lo llama solo al arrancar y le pasa el servicio ya creado.
     * LLAMA A: ninguna función.
     */
    public AdminHotelesController(HotelService hotelService) { this.hotelService = hotelService; }

    /**
     * QUÉ HACE: le dice a CrudController qué servicio usar para buscar, guardar y eliminar.
     * CÓMO FUNCIONA: devuelve el HotelService.
     * LLAMA A: ninguna función.
     */
    @Override protected ServicioBase<Hotel> servicio() { return hotelService; }

    /**
     * QUÉ HACE: crea un hotel vacío para el formulario de alta.
     * CÓMO FUNCIONA: hace new Hotel().
     * LLAMA A:
     *   - Hotel()  (constructor de Hotel.java)
     */
    @Override protected Hotel nueva() { return new Hotel(); }

    /**
     * QUÉ HACE: devuelve "Hotel" para armar títulos y mensajes ("Hotel guardado correctamente").
     * CÓMO FUNCIONA: devuelve un texto fijo.
     * LLAMA A: ninguna función.
     */
    @Override protected String nombre() { return "Hotel"; }

    /**
     * QUÉ HACE: indica qué página HTML es el formulario (templates/admin/hotel-form.html).
     * CÓMO FUNCIONA: devuelve el nombre de la plantilla.
     * LLAMA A: ninguna función.
     */
    @Override protected String vistaFormulario() { return "admin/hotel-form"; }

    /**
     * QUÉ HACE: indica a qué página volver después de guardar o eliminar (el listado del catálogo).
     * CÓMO FUNCIONA: devuelve la ruta.
     * LLAMA A: ninguna función.
     */
    @Override protected String urlListado() { return "/hoteles"; }
}
