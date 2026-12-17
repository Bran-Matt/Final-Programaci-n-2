package com.columbiaviajesweb.columbia_springboot.controller;

import com.columbiaviajesweb.columbia_springboot.dto.ReservaForm;
import com.columbiaviajesweb.columbia_springboot.dto.UsuarioForm;
import com.columbiaviajesweb.columbia_springboot.entity.*;
import com.columbiaviajesweb.columbia_springboot.exception.ReglaNegocioException;
import com.columbiaviajesweb.columbia_springboot.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Gestión de clientes y reservas (vendedores y administradores).
 */
@Controller
@RequestMapping("/gestion")
public class GestionController {

    private final UsuarioService usuarioService;
    private final ReservaService reservaService;
    private final SucursalService sucursalService;
    private final VueloService vueloService;
    private final HotelService hotelService;

    /**
     * QUÉ HACE: constructor; recibe todos los servicios que usa la gestión.
     * CÓMO FUNCIONA: Spring lo llama solo al arrancar y le pasa cada servicio ya creado.
     * LLAMA A: ninguna función.
     */
    public GestionController(UsuarioService usuarioService, ReservaService reservaService,
                             SucursalService sucursalService, VueloService vueloService, HotelService hotelService) {
        this.usuarioService = usuarioService;
        this.reservaService = reservaService;
        this.sucursalService = sucursalService;
        this.vueloService = vueloService;
        this.hotelService = hotelService;
    }

    // ==================== CLIENTES ====================

    /**
     * QUÉ HACE: muestra la lista de clientes (GET /gestion/clientes).
     * CÓMO FUNCIONA: carga los clientes en la página y devuelve gestion/clientes.html.
     * LLAMA A:
     *   - listarClientes()   (UsuarioService.java)
     *   - addAttribute(...)  (de Spring, pasa datos a la página)
     */
    @GetMapping("/clientes")
    public String clientes(Model model) {
        model.addAttribute("clientes", usuarioService.listarClientes());
        return "gestion/clientes";
    }

    /**
     * QUÉ HACE: muestra el formulario vacío para un cliente nuevo (GET /gestion/clientes/nuevo).
     * CÓMO FUNCIONA: arma un UsuarioForm vacío y se lo pasa a formularioCliente().
     * LLAMA A:
     *   - UsuarioForm()           (constructor de UsuarioForm.java)
     *   - formularioCliente(...)  (este archivo)
     */
    @GetMapping("/clientes/nuevo")
    public String nuevoCliente(Model model) {
        return formularioCliente(new UsuarioForm(), "Nuevo cliente", model);
    }

    /**
     * QUÉ HACE: muestra el formulario lleno para editar un cliente (GET /gestion/clientes/{id}/editar).
     * CÓMO FUNCIONA: busca el cliente, lo convierte en formulario y se lo pasa a formularioCliente().
     * LLAMA A:
     *   - buscarCliente(...)      (UsuarioService.java)
     *   - desde(...)              (UsuarioForm.java)
     *   - formularioCliente(...)  (este archivo)
     */
    @GetMapping("/clientes/{id}/editar")
    public String editarCliente(@PathVariable Long id, Model model) {
        return formularioCliente(UsuarioForm.desde(usuarioService.buscarCliente(id)), "Editar cliente", model);
    }

    /**
     * QUÉ HACE: recibe el formulario de cliente (POST /gestion/clientes/guardar) y lo guarda.
     * CÓMO FUNCIONA: fuerza el rol CLIENTE (desde acá no se pueden crear otros roles). Si la
     *                validación (@Valid) pasa, lo guarda y vuelve a la lista con mensaje de éxito.
     *                Si hay error, vuelve a mostrar el formulario con el mensaje.
     * LLAMA A:
     *   - setRol(...)              (UsuarioForm.java, lo genera Lombok)
     *   - hasErrors()              (de Spring, dice si la validación falló)
     *   - guardar(form)            (UsuarioService.java)
     *   - addFlashAttribute(...)   (de Spring, mensaje que sobrevive a la redirección)
     *   - getMessage()             (de Java, texto del ReglaNegocioException)
     *   - formularioCliente(...)   (este archivo)
     */
    @PostMapping("/clientes/guardar")
    public String guardarCliente(@Valid @ModelAttribute("form") UsuarioForm form, BindingResult errores,
                                 Model model, RedirectAttributes flash) {
        form.setRol(Rol.CLIENTE); // desde acá solo se administran clientes
        if (!errores.hasErrors()) {
            try {
                usuarioService.guardar(form);
                flash.addFlashAttribute("exito", "Cliente guardado correctamente");
                return "redirect:/gestion/clientes";
            } catch (ReglaNegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return formularioCliente(form, "Cliente", model);
    }

    /**
     * QUÉ HACE: elimina un cliente y, con él, sus reservas (POST /gestion/clientes/{id}/eliminar).
     * CÓMO FUNCIONA: primero comprueba que el id sea de un cliente (si no, error). Después lo
     *                borra; sus reservas se borran solas por el CascadeType.REMOVE de Cliente.java.
     *                Deja un mensaje y vuelve a la lista.
     * LLAMA A:
     *   - buscarCliente(...)       (UsuarioService.java)
     *   - eliminar(id)             (ServicioBase.java, a través de UsuarioService)
     *   - addFlashAttribute(...)   (de Spring)
     *   - getMessage()             (de Java, texto del ReglaNegocioException)
     */
    @PostMapping("/clientes/{id}/eliminar")
    public String eliminarCliente(@PathVariable Long id, RedirectAttributes flash) {
        try {
            usuarioService.buscarCliente(id);
            usuarioService.eliminar(id);
            flash.addFlashAttribute("exito", "Cliente eliminado junto con sus reservas");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/gestion/clientes";
    }

    /**
     * QUÉ HACE: prepara la página del formulario de cliente (usuario-form.html, la misma que
     *           usan los administradores, pero sin poder cambiar el rol).
     * CÓMO FUNCIONA: pone rol CLIENTE y carga en la página el formulario, el título, que el rol
     *                no es editable, a dónde se envía, a dónde se vuelve y las sucursales.
     * LLAMA A:
     *   - setRol(...)        (UsuarioForm.java, lo genera Lombok)
     *   - listar()           (SucursalService.java)
     *   - addAttribute(...)  (de Spring, pasa datos a la página)
     */
    private String formularioCliente(UsuarioForm form, String titulo, Model model) {
        form.setRol(Rol.CLIENTE);
        model.addAttribute("form", form);
        model.addAttribute("titulo", titulo);
        model.addAttribute("rolEditable", false);
        model.addAttribute("accion", "/gestion/clientes/guardar");
        model.addAttribute("volver", "/gestion/clientes");
        model.addAttribute("sucursales", sucursalService.listar());
        return "usuario-form";
    }

    // ==================== RESERVAS ====================

    /**
     * QUÉ HACE: muestra la lista de todas las reservas (GET /gestion/reservas).
     * CÓMO FUNCIONA: carga las reservas en la página y devuelve gestion/reservas.html.
     * LLAMA A:
     *   - listar()           (ReservaService.java)
     *   - addAttribute(...)  (de Spring, pasa datos a la página)
     */
    @GetMapping("/reservas")
    public String reservas(Model model) {
        model.addAttribute("reservas", reservaService.listar());
        return "gestion/reservas";
    }

    /**
     * QUÉ HACE: muestra el formulario para una reserva de vuelo nueva (GET /gestion/reservas/vuelo/nueva).
     * CÓMO FUNCIONA: arma un ReservaForm vacío. Si en la URL viene ?clienteId=..., deja ese
     *                cliente ya elegido. Después se lo pasa a formularioVuelo().
     * LLAMA A:
     *   - ReservaForm()          (constructor de ReservaForm.java)
     *   - setClienteId(...)      (ReservaForm.java, lo genera Lombok)
     *   - formularioVuelo(...)   (este archivo)
     */
    @GetMapping("/reservas/vuelo/nueva")
    public String nuevaReservaVuelo(@RequestParam(required = false) Long clienteId, Model model) {
        ReservaForm f = new ReservaForm();
        f.setClienteId(clienteId);
        return formularioVuelo(f, "Nueva reserva de vuelo", model);
    }

    /**
     * QUÉ HACE: muestra el formulario para una reserva de hotel nueva (GET /gestion/reservas/hotel/nueva).
     * CÓMO FUNCIONA: arma un ReservaForm vacío. Si en la URL viene ?clienteId=..., deja ese
     *                cliente ya elegido. Después se lo pasa a formularioHotel().
     * LLAMA A:
     *   - ReservaForm()          (constructor de ReservaForm.java)
     *   - setClienteId(...)      (ReservaForm.java, lo genera Lombok)
     *   - formularioHotel(...)   (este archivo)
     */
    @GetMapping("/reservas/hotel/nueva")
    public String nuevaReservaHotel(@RequestParam(required = false) Long clienteId, Model model) {
        ReservaForm f = new ReservaForm();
        f.setClienteId(clienteId);
        return formularioHotel(f, "Nueva reserva de hotel", model);
    }

    /**
     * QUÉ HACE: muestra el formulario lleno para editar una reserva (GET /gestion/reservas/{id}/editar).
     * CÓMO FUNCIONA: busca la reserva y la convierte en formulario. Si es de vuelo muestra el
     *                formulario de vuelo; si no, el de hotel. El título lleva el código (R-00007).
     * LLAMA A:
     *   - buscar(...)            (ReservaService.java, heredado de ServicioBase.java)
     *   - desde(...)             (ReservaForm.java)
     *   - getCodigo()            (Reserva.java)
     *   - formularioVuelo(...)   (este archivo)
     *   - formularioHotel(...)   (este archivo)
     */
    @GetMapping("/reservas/{id}/editar")
    public String editarReserva(@PathVariable Long id, Model model) {
        Reserva r = reservaService.buscar(id);
        ReservaForm f = ReservaForm.desde(r);
        return r instanceof ReservaVuelo
                ? formularioVuelo(f, "Editar reserva " + r.getCodigo(), model)
                : formularioHotel(f, "Editar reserva " + r.getCodigo(), model);
    }

    /**
     * QUÉ HACE: recibe el formulario de reserva de vuelo (POST /gestion/reservas/vuelo) y la guarda.
     * CÓMO FUNCIONA: le pasa el formulario y el usuario logueado al servicio. Si sale bien,
     *                vuelve a la lista con "Reserva R-0000X guardada". Si una regla falla
     *                (por ejemplo, no quedan plazas), vuelve a mostrar el formulario con el error.
     * LLAMA A:
     *   - guardarVuelo(...)        (ReservaService.java)
     *   - getCodigo()              (Reserva.java)
     *   - addFlashAttribute(...)   (de Spring, mensaje que sobrevive a la redirección)
     *   - getMessage()             (de Java, texto del ReglaNegocioException)
     *   - formularioVuelo(...)     (este archivo)
     */
    @PostMapping("/reservas/vuelo")
    public String guardarReservaVuelo(@ModelAttribute("form") ReservaForm form,
                                      @RequestAttribute("usuarioActual") Usuario actual,
                                      Model model, RedirectAttributes flash) {
        try {
            Reserva r = reservaService.guardarVuelo(form, actual);
            flash.addFlashAttribute("exito", "Reserva " + r.getCodigo() + " guardada");
            return "redirect:/gestion/reservas";
        } catch (ReglaNegocioException e) {
            model.addAttribute("error", e.getMessage());
            return formularioVuelo(form, "Reserva de vuelo", model);
        }
    }

    /**
     * QUÉ HACE: recibe el formulario de reserva de hotel (POST /gestion/reservas/hotel) y la guarda.
     * CÓMO FUNCIONA: le pasa el formulario y el usuario logueado al servicio. Si sale bien,
     *                vuelve a la lista con "Reserva R-0000X guardada". Si una regla falla
     *                (fechas mal, no hay plazas...), vuelve a mostrar el formulario con el error.
     * LLAMA A:
     *   - guardarHotel(...)        (ReservaService.java)
     *   - getCodigo()              (Reserva.java)
     *   - addFlashAttribute(...)   (de Spring, mensaje que sobrevive a la redirección)
     *   - getMessage()             (de Java, texto del ReglaNegocioException)
     *   - formularioHotel(...)     (este archivo)
     */
    @PostMapping("/reservas/hotel")
    public String guardarReservaHotel(@ModelAttribute("form") ReservaForm form,
                                      @RequestAttribute("usuarioActual") Usuario actual,
                                      Model model, RedirectAttributes flash) {
        try {
            Reserva r = reservaService.guardarHotel(form, actual);
            flash.addFlashAttribute("exito", "Reserva " + r.getCodigo() + " guardada");
            return "redirect:/gestion/reservas";
        } catch (ReglaNegocioException e) {
            model.addAttribute("error", e.getMessage());
            return formularioHotel(form, "Reserva de hotel", model);
        }
    }

    /**
     * QUÉ HACE: elimina una reserva (POST /gestion/reservas/{id}/eliminar) y vuelve a la lista.
     * CÓMO FUNCIONA: le pide al servicio que la borre y deja el mensaje "Reserva eliminada".
     * LLAMA A:
     *   - eliminar(...)            (ServicioBase.java, a través de ReservaService)
     *   - addFlashAttribute(...)   (de Spring)
     */
    @PostMapping("/reservas/{id}/eliminar")
    public String eliminarReserva(@PathVariable Long id, RedirectAttributes flash) {
        reservaService.eliminar(id);
        flash.addFlashAttribute("exito", "Reserva eliminada");
        return "redirect:/gestion/reservas";
    }

    /**
     * QUÉ HACE: carga en la página lo que necesitan los DOS formularios de reserva:
     *           el formulario, el título, la lista de clientes y la de vendedores.
     * CÓMO FUNCIONA: hace los addAttribute. No devuelve nada (lo usan formularioVuelo y formularioHotel).
     * LLAMA A:
     *   - listarClientes()     (UsuarioService.java)
     *   - listarVendedores()   (UsuarioService.java)
     *   - addAttribute(...)    (de Spring, pasa datos a la página)
     */
    private void comunes(ReservaForm form, String titulo, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("titulo", titulo);
        model.addAttribute("clientes", usuarioService.listarClientes());
        model.addAttribute("vendedores", usuarioService.listarVendedores());
    }

    /**
     * QUÉ HACE: prepara la página del formulario de reserva de vuelo.
     * CÓMO FUNCIONA: carga lo común, la lista de vuelos y las clases (Turista/Primera),
     *                y devuelve gestion/reserva-vuelo-form.html.
     * LLAMA A:
     *   - comunes(...)          (este archivo)
     *   - listar()              (VueloService.java)
     *   - ClaseVuelo.values()   (de Java, todos los valores del enum ClaseVuelo.java)
     */
    private String formularioVuelo(ReservaForm form, String titulo, Model model) {
        comunes(form, titulo, model);
        model.addAttribute("vuelos", vueloService.listar());
        model.addAttribute("clases", ClaseVuelo.values());
        return "gestion/reserva-vuelo-form";
    }

    /**
     * QUÉ HACE: prepara la página del formulario de reserva de hotel.
     * CÓMO FUNCIONA: carga lo común, la lista de hoteles y los regímenes, y devuelve
     *                gestion/reserva-hotel-form.html.
     * LLAMA A:
     *   - comunes(...)        (este archivo)
     *   - listar()            (HotelService.java)
     *   - Regimen.values()    (de Java, todos los valores del enum Regimen.java)
     */
    private String formularioHotel(ReservaForm form, String titulo, Model model) {
        comunes(form, titulo, model);
        model.addAttribute("hoteles", hotelService.listar());
        model.addAttribute("regimenes", Regimen.values());
        return "gestion/reserva-hotel-form";
    }
}
