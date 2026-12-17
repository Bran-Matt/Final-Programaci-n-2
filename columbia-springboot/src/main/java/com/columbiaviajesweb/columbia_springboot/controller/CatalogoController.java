package com.columbiaviajesweb.columbia_springboot.controller;

import com.columbiaviajesweb.columbia_springboot.service.HotelService;
import com.columbiaviajesweb.columbia_springboot.service.SucursalService;
import com.columbiaviajesweb.columbia_springboot.service.VueloService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Consulta de vuelos, hoteles y sucursales (disponible para todos los usuarios).
 */
@Controller
public class CatalogoController {

    private final VueloService vueloService;
    private final HotelService hotelService;
    private final SucursalService sucursalService;

    /**
     * QUÉ HACE: constructor; recibe los servicios de vuelos, hoteles y sucursales.
     * CÓMO FUNCIONA: Spring lo llama solo al arrancar y le pasa cada servicio ya creado.
     * LLAMA A: ninguna función.
     */
    public CatalogoController(VueloService vueloService, HotelService hotelService, SucursalService sucursalService) {
        this.vueloService = vueloService;
        this.hotelService = hotelService;
        this.sucursalService = sucursalService;
    }

    /**
     * QUÉ HACE: muestra la lista de vuelos (GET /vuelos).
     * CÓMO FUNCIONA: carga los vuelos en la página y devuelve catalogo/vuelos.html.
     * LLAMA A:
     *   - listar()           (VueloService.java)
     *   - addAttribute(...)  (de Spring, pasa datos a la página)
     */
    @GetMapping("/vuelos")
    public String vuelos(Model model) {
        model.addAttribute("vuelos", vueloService.listar());
        return "catalogo/vuelos";
    }

    /**
     * QUÉ HACE: muestra la lista de hoteles (GET /hoteles).
     * CÓMO FUNCIONA: carga los hoteles en la página y devuelve catalogo/hoteles.html.
     * LLAMA A:
     *   - listar()           (HotelService.java)
     *   - addAttribute(...)  (de Spring, pasa datos a la página)
     */
    @GetMapping("/hoteles")
    public String hoteles(Model model) {
        model.addAttribute("hoteles", hotelService.listar());
        return "catalogo/hoteles";
    }

    /**
     * QUÉ HACE: muestra la lista de sucursales (GET /sucursales).
     * CÓMO FUNCIONA: carga las sucursales en la página y devuelve catalogo/sucursales.html.
     * LLAMA A:
     *   - listar()           (SucursalService.java)
     *   - addAttribute(...)  (de Spring, pasa datos a la página)
     */
    @GetMapping("/sucursales")
    public String sucursales(Model model) {
        model.addAttribute("sucursales", sucursalService.listar());
        return "catalogo/sucursales";
    }
}
