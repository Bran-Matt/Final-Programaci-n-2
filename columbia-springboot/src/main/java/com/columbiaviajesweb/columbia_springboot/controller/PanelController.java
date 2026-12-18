package com.columbiaviajesweb.columbia_springboot.controller;

import com.columbiaviajesweb.columbia_springboot.dto.RankingVendedor;
import com.columbiaviajesweb.columbia_springboot.entity.Reserva;
import com.columbiaviajesweb.columbia_springboot.entity.Usuario;
import com.columbiaviajesweb.columbia_springboot.entity.Vendedor;
import com.columbiaviajesweb.columbia_springboot.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;

import java.util.List;

/**
 * Panel principal. Hay dos: el del vendedor (sus propios datos y ventas)
 * y el del administrador (los números de toda la agencia).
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
     * QUÉ HACE: muestra el panel que le toca a quien entró (GET /panel).
     * CÓMO FUNCIONA: si el usuario es un Vendedor, arma su panel personal;
     *                si no (administrador), arma el panel general de la agencia.
     * LLAMA A:
     *   - panelVendedor(...)  (este archivo)
     *   - panelAdmin(...)     (este archivo)
     */
    @GetMapping("/panel")
    public String panel(@RequestAttribute("usuarioActual") Usuario actual, Model model) {
        if (actual instanceof Vendedor v) {
            return panelVendedor(v, model);
        }
        return panelAdmin(model);
    }

    /**
     * QUÉ HACE: arma el panel personal del vendedor: sus datos, su sucursal, cuántas
     *           reservas vendió, a cuántos clientes atendió, cuánto facturó y su puesto
     *           en el ranking de vendedores.
     * CÓMO FUNCIONA: trae sus reservas, cuenta los clientes distintos, suma los importes,
     *                busca su posición en el ranking y lo carga todo en panel-vendedor.html.
     * LLAMA A:
     *   - delVendedor(...)        (ReservaService.java)
     *   - rankingVendedores()     (UsuarioService.java)
     *   - getImporte(), getCliente()  (Reserva.java, los genera Lombok)
     *   - proximos()              (VueloService.java)
     *   - addAttribute(...)       (de Spring, pasa datos a la página)
     */
    private String panelVendedor(Vendedor v, Model model) {
        List<Reserva> misReservas = reservaService.delVendedor(v);
        List<RankingVendedor> ranking = usuarioService.rankingVendedores();
        int puesto = ranking.stream()
                .filter(r -> r.vendedor().getId().equals(v.getId()))
                .mapToInt(RankingVendedor::posicion)
                .findFirst().orElse(0);
        model.addAttribute("vendedor", v);
        model.addAttribute("misReservas", misReservas);
        model.addAttribute("misClientes", misReservas.stream().map(r -> r.getCliente().getId()).distinct().count());
        model.addAttribute("miFacturacion", misReservas.stream().mapToDouble(Reserva::getImporte).sum());
        model.addAttribute("puesto", puesto);
        model.addAttribute("totalVendedores", ranking.size());
        model.addAttribute("proximosVuelos", vueloService.proximos());
        return "panel-vendedor";
    }

    /**
     * QUÉ HACE: arma el panel del administrador con los números de toda la agencia.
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
    private String panelAdmin(Model model) {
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
