package com.columbiaviajesweb.columbia_springboot.controller;

import com.columbiaviajesweb.columbia_springboot.exception.ReglaNegocioException;
import com.columbiaviajesweb.columbia_springboot.service.ServicioBase;
import jakarta.validation.Valid;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador genérico de alta, modificación y baja (abstracción + herencia).
 * Los controladores de sucursales, hoteles y vuelos heredan de acá
 * y solo indican su servicio, sus nombres y cómo crear una entidad vacía.
 *
 * @param <T> tipo de entidad que administra
 */
public abstract class CrudController<T> {

    /**
     * QUÉ HACE: devuelve el servicio que se usa para buscar, guardar y eliminar.
     * CÓMO FUNCIONA: es abstracto; cada hijo devuelve el suyo.
     * LLAMA A: lo implementa servicio() en AdminHotelesController.java,
     *          AdminSucursalesController.java y AdminVuelosController.java.
     */
    protected abstract ServicioBase<T> servicio();

    /**
     * Crea una entidad vacía para el formulario de alta.
     *
     * QUÉ HACE / CÓMO FUNCIONA: es abstracto; cada hijo hace su "new" (new Hotel(), new Vuelo()...).
     * LLAMA A: lo implementa nueva() en cada controlador hijo.
     */
    protected abstract T nueva();

    /**
     * Nombre de la entidad para títulos y mensajes ("Hotel").
     *
     * QUÉ HACE / CÓMO FUNCIONA: es abstracto; cada hijo devuelve su texto.
     * LLAMA A: lo implementa nombre() en cada controlador hijo.
     */
    protected abstract String nombre();

    /**
     * Plantilla del formulario ("admin/hotel-form").
     *
     * QUÉ HACE / CÓMO FUNCIONA: es abstracto; cada hijo devuelve el nombre de su página HTML.
     * LLAMA A: lo implementa vistaFormulario() en cada controlador hijo.
     */
    protected abstract String vistaFormulario();

    /**
     * URL del listado al que se vuelve después de guardar ("/hoteles").
     *
     * QUÉ HACE / CÓMO FUNCIONA: es abstracto; cada hijo devuelve su ruta.
     * LLAMA A: lo implementa urlListado() en cada controlador hijo.
     */
    protected abstract String urlListado();

    /**
     * Indica si el nombre es femenino, para concordar los mensajes ("guardada"/"guardado").
     *
     * QUÉ HACE: por defecto dice que NO es femenino.
     * CÓMO FUNCIONA: devuelve false. AdminSucursalesController.java lo pisa con true.
     * LLAMA A: ninguna función.
     */
    protected boolean femenino() { return false; }

    /**
     * QUÉ HACE: devuelve la letra final para concordar las palabras: "a" o "o"
     *           ("Nueva"/"Nuevo", "guardada"/"guardado").
     * CÓMO FUNCIONA: si femenino() es true devuelve "a"; si no, "o".
     * LLAMA A:
     *   - femenino()  (este archivo o el del hijo)
     */
    private String o() { return femenino() ? "a" : "o"; }

    /**
     * Datos extra que necesite el formulario (listas para selects, etc.).
     *
     * QUÉ HACE: lugar para que un hijo agregue datos extra a la página del formulario.
     * CÓMO FUNCIONA: acá está vacío; hoy ningún hijo lo usa.
     * LLAMA A: ninguna función.
     */
    protected void completarFormulario(Model model) { }

    /**
     * QUÉ HACE: muestra el formulario vacío para dar de alta (ruta .../nuevo, por GET).
     * CÓMO FUNCIONA: carga en la página una entidad vacía y el título ("Nuevo hotel"),
     *                y devuelve el nombre de la página del formulario.
     * LLAMA A:
     *   - nueva()               (lo resuelve cada hijo)
     *   - o()                   (este archivo)
     *   - nombre()              (lo resuelve cada hijo)
     *   - completarFormulario() (este archivo)
     *   - vistaFormulario()     (lo resuelve cada hijo)
     *   - addAttribute(...)     (de Spring, pasa datos a la página)
     */
    @GetMapping("/nuevo")
    public String formularioNuevo(Model model) {
        model.addAttribute("entidad", nueva());
        model.addAttribute("titulo", "Nuev" + o() + " " + nombre().toLowerCase());
        completarFormulario(model);
        return vistaFormulario();
    }

    /**
     * QUÉ HACE: muestra el formulario lleno para editar (ruta .../{id}/editar, por GET).
     * CÓMO FUNCIONA: busca la entidad por el id que viene en la URL y la carga en la página
     *                junto con el título ("Editar hotel").
     * LLAMA A:
     *   - servicio()            (lo resuelve cada hijo)
     *   - buscar(...)           (ServicioBase.java)
     *   - nombre()              (lo resuelve cada hijo)
     *   - completarFormulario() (este archivo)
     *   - vistaFormulario()     (lo resuelve cada hijo)
     */
    @GetMapping("/{id}/editar")
    public String formularioEditar(@PathVariable Long id, Model model) {
        model.addAttribute("entidad", servicio().buscar(id));
        model.addAttribute("titulo", "Editar " + nombre().toLowerCase());
        completarFormulario(model);
        return vistaFormulario();
    }

    /**
     * QUÉ HACE: recibe el formulario enviado (ruta .../guardar, por POST) y lo guarda.
     * CÓMO FUNCIONA: Spring arma la entidad con los datos del formulario y la valida (@Valid,
     *                usando las anotaciones como @NotBlank). Si no hay errores, la guarda y vuelve
     *                al listado con un mensaje de éxito. Si hay errores de validación o de negocio,
     *                vuelve a mostrar el formulario con el error.
     * LLAMA A:
     *   - hasErrors()           (de Spring, dice si la validación falló)
     *   - servicio()            (lo resuelve cada hijo)
     *   - guardar(...)          (ServicioBase.java, que llama a validar() del servicio hijo)
     *   - addFlashAttribute(...) (de Spring, mensaje que sobrevive a la redirección)
     *   - nombre(), o()         (lo resuelve cada hijo / este archivo)
     *   - urlListado()          (lo resuelve cada hijo)
     *   - getMessage()          (de Java, texto del ReglaNegocioException)
     *   - completarFormulario() (este archivo)
     *   - vistaFormulario()     (lo resuelve cada hijo)
     */
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("entidad") T entidad, BindingResult errores,
                          Model model, RedirectAttributes flash) {
        if (!errores.hasErrors()) {
            try {
                servicio().guardar(entidad);
                flash.addFlashAttribute("exito", nombre() + " guardad" + o() + " correctamente");
                return "redirect:" + urlListado();
            } catch (ReglaNegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        model.addAttribute("titulo", nombre());
        completarFormulario(model);
        return vistaFormulario();
    }

    /**
     * QUÉ HACE: elimina una entidad (ruta .../{id}/eliminar, por POST).
     * CÓMO FUNCIONA: le pide al servicio que la borre. Si sale bien, deja un mensaje de éxito;
     *                si no se puede (por ejemplo, tiene reservas), deja el mensaje de error.
     *                En los dos casos vuelve al listado.
     * LLAMA A:
     *   - servicio()             (lo resuelve cada hijo)
     *   - eliminar(...)          (ServicioBase.java)
     *   - addFlashAttribute(...) (de Spring)
     *   - nombre(), o()          (lo resuelve cada hijo / este archivo)
     *   - urlListado()           (lo resuelve cada hijo)
     */
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            servicio().eliminar(id);
            flash.addFlashAttribute("exito", nombre() + " eliminad" + o());
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + urlListado();
    }
}
