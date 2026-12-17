package com.columbiaviajesweb.columbia_springboot.controller;

import com.columbiaviajesweb.columbia_springboot.dto.RankingVendedor;
import com.columbiaviajesweb.columbia_springboot.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * Sección del dueño: listado de vendedores ordenado por facturación.
 */
@Controller
@RequestMapping("/duenio")
public class DuenioController {

    private final UsuarioService usuarioService;

    /**
     * QUÉ HACE: constructor; recibe el servicio de usuarios.
     * CÓMO FUNCIONA: Spring lo llama solo al arrancar y le pasa el servicio ya creado.
     * LLAMA A: ninguna función.
     */
    public DuenioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
     * QUÉ HACE: muestra el ranking de vendedores (GET /duenio/ranking).
     * CÓMO FUNCIONA: pide el ranking ya ordenado, y además calcula el total facturado y el total
     *                de reservas sumando las filas. Carga todo en la página duenio/ranking.html.
     * LLAMA A:
     *   - rankingVendedores()       (UsuarioService.java)
     *   - facturado(), reservas()   (RankingVendedor.java, los genera Java por ser record)
     *   - addAttribute(...)         (de Spring, pasa datos a la página)
     */
    @GetMapping("/ranking")
    public String ranking(Model model) {
        List<RankingVendedor> ranking = usuarioService.rankingVendedores();
        model.addAttribute("ranking", ranking);
        model.addAttribute("total", ranking.stream().mapToDouble(RankingVendedor::facturado).sum());
        model.addAttribute("reservas", ranking.stream().mapToInt(RankingVendedor::reservas).sum());
        return "duenio/ranking";
    }
}
