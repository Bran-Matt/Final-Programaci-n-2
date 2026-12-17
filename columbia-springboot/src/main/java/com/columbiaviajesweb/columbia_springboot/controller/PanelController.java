package com.columbiaviajesweb.columbia_springboot.controller;

import com.columbiaviajesweb.columbia_springboot.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Panel principal con indicadores, para vendedores y administradores.
 */
@Controller
public class PanelController {

    private final ReservaService reservaService;
    private final UsuarioService usuarioService;
    private final VueloService vueloService;
    private final HotelService hotelService;

    /**
     * QUÉ HACE: constructor; recibe los servicios que necesita el panel.
     * CÓMO FUNCIONA: Spring lo llama solo al arrancar y le pasa cada servicio ya creado.
     * LLAMA A: ninguna función.
     */
    public PanelController(ReservaService reservaService, UsuarioService usuarioService,
                           VueloService vueloService, HotelService hotelService) {
        this.reservaService = reservaService;
        this.usuarioService = usuarioService;
        this.vueloService = vueloService;
        this.hotelService = hotelService;
    }

    /**
     * QUÉ HACE: muestra el panel con los números del negocio (GET /panel).
     * CÓMO FUNCIONA: junta los totales (reservas, clientes, vuelos, hoteles, facturación),
     *                las últimas 5 reservas, los próximos 5 vuelos y los hoteles (con sus plazas
     *                libres de hoy), los carga en la página y devuelve panel.html.
     * LLAMA A:
     *   - contar()               (ServicioBase.java, desde ReservaService/VueloService/HotelService)
     *   - listarClientes()       (UsuarioService.java)
     *   - facturacionTotal()     (ReservaService.java)
     *   - ultimas()              (ReservaService.java)
     *   - proximos()             (VueloService.java)
     *   - listar()               (HotelService.java)
     *   - addAttribute(...)      (de Spring, pasa datos a la página)
     */
    @GetMapping("/panel")
    public String panel(Model model) {
        model.addAttribute("totalReservas", reservaService.contar());
        model.addAttribute("totalClientes", usuarioService.listarClientes().size());
        model.addAttribute("totalVuelos", vueloService.contar());
        model.addAttribute("totalHoteles", hotelService.contar());
        model.addAttribute("facturacion", reservaService.facturacionTotal());
        model.addAttribute("ultimasReservas", reservaService.ultimas());
        model.addAttribute("proximosVuelos", vueloService.proximos());
        model.addAttribute("hoteles", hotelService.listar());
        return "panel";
    }
}
