package com.columbiaviajesweb.columbia_springboot.config;

import com.columbiaviajesweb.columbia_springboot.entity.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import com.columbiaviajesweb.columbia_springboot.exception.ReglaNegocioException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Pone al usuario logueado a disposición de todas las vistas.
 */
@ControllerAdvice
public class ModeloGlobal {

    /**
     * QUÉ HACE: deja disponible en TODAS las páginas la variable "usuarioActual"
     *           (el usuario que inició sesión), para mostrar su nombre, su menú, etc.
     * CÓMO FUNCIONA: Spring lo ejecuta solo antes de cada página (por @ModelAttribute dentro
     *                de un @ControllerAdvice). Toma el usuario que dejó guardado el interceptor
     *                en la petición.
     * LLAMA A:
     *   - getAttribute(...)  (de Spring/Servlet, lee un dato guardado en la petición)
     *   - usa la constante ATRIBUTO_USUARIO  (SesionInterceptor.java)
     */
    @ModelAttribute("usuarioActual")
    public Usuario usuarioActual(HttpServletRequest request) {
        return (Usuario) request.getAttribute(SesionInterceptor.ATRIBUTO_USUARIO);
    }

    /**
     * QUÉ HACE: deja disponible en todas las páginas la variable "rutaActual"
     *           (por ejemplo "/gestion/reservas"), para marcar en el menú dónde estás.
     * CÓMO FUNCIONA: Spring lo ejecuta solo antes de cada página y devuelve la URL pedida.
     * LLAMA A:
     *   - getRequestURI()  (de Spring/Servlet, devuelve la ruta de la petición)
     */
    @ModelAttribute("rutaActual")
    public String rutaActual(HttpServletRequest request) {
        return request.getRequestURI();
    }

    /**
     * Muestra una página amable cuando una regla de negocio falla fuera de un formulario.
     *
     * QUÉ HACE: atrapa cualquier ReglaNegocioException que no se haya atrapado en un controlador
     *           y muestra la página "acceso-denegado" con el mensaje del error.
     * CÓMO FUNCIONA: gracias a @ExceptionHandler, Spring lo llama solo cuando salta ese error.
     *                Carga en la página el usuario, la ruta y el mensaje, y devuelve la vista.
     * LLAMA A:
     *   - usuarioActual(...)   (este archivo)
     *   - rutaActual(...)      (este archivo)
     *   - getMessage()         (de Java, texto del error; lo arma ReglaNegocioException.java)
     *   - addAttribute(...)    (de Spring, pasa datos a la página)
     */
    @ExceptionHandler(ReglaNegocioException.class)
    public String reglaNegocio(ReglaNegocioException e, HttpServletRequest request, Model model) {
        model.addAttribute("usuarioActual", usuarioActual(request));
        model.addAttribute("rutaActual", rutaActual(request));
        model.addAttribute("mensaje", e.getMessage());
        return "acceso-denegado";
    }
}
