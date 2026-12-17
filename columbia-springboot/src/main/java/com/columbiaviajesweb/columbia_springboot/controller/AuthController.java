package com.columbiaviajesweb.columbia_springboot.controller;

import com.columbiaviajesweb.columbia_springboot.config.SesionInterceptor;
import com.columbiaviajesweb.columbia_springboot.entity.Usuario;
import com.columbiaviajesweb.columbia_springboot.repository.UsuarioRepository;
import com.columbiaviajesweb.columbia_springboot.service.UsuarioService;
import com.columbiaviajesweb.columbia_springboot.service.VueloService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * Inicio y cierre de sesión.
 */
@Controller
public class AuthController {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;
    private final VueloService vueloService;

    /**
     * QUÉ HACE: constructor; recibe los servicios y el repositorio que necesita.
     * CÓMO FUNCIONA: Spring lo llama solo al arrancar y le pasa cada objeto ya creado.
     * LLAMA A: ninguna función.
     */
    public AuthController(UsuarioService usuarioService, UsuarioRepository usuarioRepository,
                          VueloService vueloService) {
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
        this.vueloService = vueloService;
    }

    /**
     * El tablero de la portada muestra los próximos vuelos reales de la base.
     *
     * QUÉ HACE: deja en las páginas de este controlador la variable "salidas"
     *           (los próximos 5 vuelos) para el tablero de salidas del login.
     * CÓMO FUNCIONA: Spring lo ejecuta solo antes de cada página de este controlador (@ModelAttribute).
     * LLAMA A:
     *   - proximos()  (VueloService.java)
     */
    @ModelAttribute("salidas")
    public java.util.List<com.columbiaviajesweb.columbia_springboot.entity.Vuelo> salidas() {
        return vueloService.proximos();
    }

    /**
     * QUÉ HACE: muestra la portada con el login (GET "/").
     * CÓMO FUNCIONA: si ya hay alguien logueado en la sesión, lo manda directo a su página de
     *                inicio. Si no, muestra index.html (el login).
     * LLAMA A:
     *   - getAttribute(...)     (de Spring/Servlet, lee el id guardado en la sesión)
     *   - findById(...)         (UsuarioRepository.java, viene de JpaRepository)
     *   - getPaginaInicio()     (Cliente.java / Vendedor.java / Administrador.java / Duenio.java)
     */
    @GetMapping("/")
    public String inicio(HttpSession session) {
        Long id = (Long) session.getAttribute(SesionInterceptor.ATRIBUTO_SESION);
        if (id != null) {
            Optional<Usuario> u = usuarioRepository.findById(id);
            if (u.isPresent()) return "redirect:" + u.get().getPaginaInicio();
        }
        return "index";
    }

    /**
     * QUÉ HACE: procesa el login cuando se aprieta "Ingresar" (POST /login).
     * CÓMO FUNCIONA: revisa código y clave. Si están mal, vuelve a mostrar el login con
     *                "Código o clave incorrectos" (y deja escrito el código). Si están bien,
     *                guarda el id del usuario en la sesión y lo manda a su página de inicio,
     *                que depende del tipo de usuario (polimorfismo).
     * LLAMA A:
     *   - autenticar(...)       (UsuarioService.java)
     *   - addAttribute(...)     (de Spring, pasa datos a la página)
     *   - setAttribute(...)     (de Spring/Servlet, guarda el id en la sesión)
     *   - getId()               (Usuario.java, lo genera Lombok)
     *   - getPaginaInicio()     (Cliente.java / Vendedor.java / Administrador.java / Duenio.java)
     */
    @PostMapping("/login")
    public String login(@RequestParam String codigo, @RequestParam String clave,
                        HttpSession session, Model model) {
        Optional<Usuario> usuario = usuarioService.autenticar(codigo, clave);
        if (usuario.isEmpty()) {
            model.addAttribute("error", "Código o clave incorrectos");
            model.addAttribute("codigo", codigo);
            return "index";
        }
        session.setAttribute(SesionInterceptor.ATRIBUTO_SESION, usuario.get().getId());
        // Polimorfismo: cada tipo de usuario sabe cuál es su página de inicio
        return "redirect:" + usuario.get().getPaginaInicio();
    }

    /**
     * QUÉ HACE: cierra la sesión (GET /logout) y vuelve a la portada.
     * CÓMO FUNCIONA: invalida (borra) la sesión, así se pierde el id del usuario logueado.
     * LLAMA A:
     *   - invalidate()  (de Spring/Servlet, borra la sesión)
     */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    /**
     * QUÉ HACE: muestra la página "Acceso denegado" (GET /acceso-denegado).
     * CÓMO FUNCIONA: devuelve la plantilla acceso-denegado.html. A esta ruta manda
     *                SesionInterceptor.java cuando el usuario no tiene permiso.
     * LLAMA A: ninguna función.
     */
    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "acceso-denegado";
    }
}
