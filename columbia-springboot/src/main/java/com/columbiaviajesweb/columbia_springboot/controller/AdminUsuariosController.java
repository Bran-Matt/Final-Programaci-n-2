package com.columbiaviajesweb.columbia_springboot.controller;

import com.columbiaviajesweb.columbia_springboot.dto.UsuarioForm;
import com.columbiaviajesweb.columbia_springboot.entity.Rol;
import com.columbiaviajesweb.columbia_springboot.entity.Usuario;
import com.columbiaviajesweb.columbia_springboot.exception.ReglaNegocioException;
import com.columbiaviajesweb.columbia_springboot.service.SucursalService;
import com.columbiaviajesweb.columbia_springboot.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Administración de usuarios de todos los roles (solo administradores).
 */
@Controller
@RequestMapping("/admin/usuarios")
public class AdminUsuariosController {

    private final UsuarioService usuarioService;
    private final SucursalService sucursalService;

    /**
     * QUÉ HACE: constructor; recibe los servicios de usuarios y de sucursales.
     * CÓMO FUNCIONA: Spring lo llama solo al arrancar y le pasa cada servicio ya creado.
     * LLAMA A: ninguna función.
     */
    public AdminUsuariosController(UsuarioService usuarioService, SucursalService sucursalService) {
        this.usuarioService = usuarioService;
        this.sucursalService = sucursalService;
    }

    /**
     * QUÉ HACE: muestra la lista de todos los usuarios (GET /admin/usuarios).
     * CÓMO FUNCIONA: carga la lista en la página y devuelve la plantilla admin/usuarios.html.
     * LLAMA A:
     *   - listar()           (UsuarioService.java)
     *   - addAttribute(...)  (de Spring, pasa datos a la página)
     */
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        return "admin/usuarios";
    }

    /**
     * QUÉ HACE: muestra el formulario vacío para crear un usuario (GET /admin/usuarios/nuevo).
     * CÓMO FUNCIONA: arma un UsuarioForm vacío y se lo pasa a formulario().
     * LLAMA A:
     *   - UsuarioForm()     (constructor de UsuarioForm.java)
     *   - formulario(...)   (este archivo)
     */
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        return formulario(new UsuarioForm(), "Nuevo usuario", model);
    }

    /**
     * QUÉ HACE: muestra el formulario lleno para editar un usuario (GET /admin/usuarios/{id}/editar).
     * CÓMO FUNCIONA: busca el usuario, lo convierte en formulario y se lo pasa a formulario().
     * LLAMA A:
     *   - buscar(...)       (UsuarioService.java, heredado de ServicioBase.java)
     *   - desde(...)        (UsuarioForm.java)
     *   - formulario(...)   (este archivo)
     */
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        return formulario(UsuarioForm.desde(usuarioService.buscar(id)), "Editar usuario", model);
    }

    /**
     * QUÉ HACE: recibe el formulario enviado (POST /admin/usuarios/guardar) y guarda el usuario.
     * CÓMO FUNCIONA: Spring valida el formulario (@Valid). Si está bien, le pide al servicio
     *                que lo guarde (pasándole quién edita, para que nadie se cambie su propio rol)
     *                y vuelve a la lista con mensaje de éxito. Si hay error, vuelve a mostrar el
     *                formulario con el mensaje. "usuarioActual" lo dejó SesionInterceptor.java.
     * LLAMA A:
     *   - hasErrors()              (de Spring, dice si la validación falló)
     *   - guardar(form, actual)    (UsuarioService.java)
     *   - addFlashAttribute(...)   (de Spring, mensaje que sobrevive a la redirección)
     *   - getMessage()             (de Java, texto del ReglaNegocioException)
     *   - getId()                  (UsuarioForm.java, lo genera Lombok)
     *   - formulario(...)          (este archivo)
     */
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("form") UsuarioForm form, BindingResult errores,
                          @RequestAttribute("usuarioActual") Usuario actual,
                          Model model, RedirectAttributes flash) {
        if (!errores.hasErrors()) {
            try {
                usuarioService.guardar(form, actual);
                flash.addFlashAttribute("exito", "Usuario guardado correctamente");
                return "redirect:/admin/usuarios";
            } catch (ReglaNegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return formulario(form, form.getId() == null ? "Nuevo usuario" : "Editar usuario", model);
    }

    /**
     * QUÉ HACE: elimina un usuario (POST /admin/usuarios/{id}/eliminar).
     * CÓMO FUNCIONA: le pide al servicio que lo borre (no deja borrarse a uno mismo).
     *                Deja un mensaje de éxito o de error y vuelve a la lista.
     * LLAMA A:
     *   - eliminar(id, actual)     (UsuarioService.java)
     *   - addFlashAttribute(...)   (de Spring)
     *   - getMessage()             (de Java, texto del ReglaNegocioException)
     */
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, @RequestAttribute("usuarioActual") Usuario actual,
                           RedirectAttributes flash) {
        try {
            usuarioService.eliminar(id, actual);
            flash.addFlashAttribute("exito", "Usuario eliminado");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    /**
     * QUÉ HACE: prepara la página del formulario de usuario (usuario-form.html).
     * CÓMO FUNCIONA: carga en la página el formulario, el título, la lista de roles (y que el
     *                rol se puede cambiar), a dónde se envía, a dónde se vuelve y las sucursales.
     * LLAMA A:
     *   - Rol.values()       (de Java, todos los valores del enum Rol.java)
     *   - listar()           (SucursalService.java)
     *   - addAttribute(...)  (de Spring, pasa datos a la página)
     */
    private String formulario(UsuarioForm form, String titulo, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("titulo", titulo);
        model.addAttribute("roles", Rol.values());
        model.addAttribute("rolEditable", true);
        model.addAttribute("accion", "/admin/usuarios/guardar");
        model.addAttribute("volver", "/admin/usuarios");
        model.addAttribute("sucursales", sucursalService.listar());
        return "usuario-form";
    }
}
