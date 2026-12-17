package com.columbiaviajesweb.columbia_springboot.config;

import com.columbiaviajesweb.columbia_springboot.entity.Usuario;
import com.columbiaviajesweb.columbia_springboot.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.function.Predicate;

/**
 * Controla el acceso: exige sesión iniciada y verifica, según la sección,
 * el permiso correspondiente del usuario (que cada subclase resuelve polimórficamente).
 */
@Component
public class SesionInterceptor implements HandlerInterceptor {

    public static final String ATRIBUTO_SESION = "usuarioId";
    public static final String ATRIBUTO_USUARIO = "usuarioActual";

    private final UsuarioRepository usuarioRepository;

    /**
     * QUÉ HACE: constructor; recibe el repositorio de usuarios.
     * CÓMO FUNCIONA: Spring lo llama solo al arrancar y le pasa el repositorio ya creado.
     * LLAMA A: ninguna función.
     */
    public SesionInterceptor(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * QUÉ HACE: es el "portero" de la app. Se ejecuta ANTES de cada página protegida y decide
     *           si el usuario puede pasar.
     * CÓMO FUNCIONA:
     *   1) Busca en la sesión el id del usuario logueado. Si no hay sesión o el usuario no existe,
     *      lo manda a la portada ("/") para que inicie sesión y corta (return false).
     *   2) Guarda el usuario en la petición para que lo usen los controladores y las páginas.
     *   3) Según la ruta (/cliente, /gestion, /admin, /duenio) pregunta si tiene el permiso.
     *      Si no lo tiene, lo manda a "/acceso-denegado" y corta.
     *   4) Si todo está bien devuelve true y la página se muestra.
     * LLAMA A:
     *   - getSession(false)      (de Spring/Servlet, trae la sesión sin crear una nueva)
     *   - getAttribute(...)      (de Spring/Servlet, lee el id guardado en la sesión)
     *   - findById(...)          (UsuarioRepository.java, viene de JpaRepository de Spring Data)
     *   - sendRedirect(...)      (de Spring/Servlet, manda al navegador a otra página)
     *   - setAttribute(...)      (de Spring/Servlet, guarda el usuario en la petición)
     *   - permisoPara(...)       (este archivo)
     *   - test(usuario)          (de Java; ejecuta el permiso que devolvió permisoPara, por ejemplo
     *                             puedeAdministrar() de Usuario.java o de la subclase)
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        Long id = session == null ? null : (Long) session.getAttribute(ATRIBUTO_SESION);
        Usuario usuario = id == null ? null : usuarioRepository.findById(id).orElse(null);
        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return false;
        }
        request.setAttribute(ATRIBUTO_USUARIO, usuario);

        if (!permisoPara(request.getRequestURI().substring(request.getContextPath().length())).test(usuario)) {
            response.sendRedirect(request.getContextPath() + "/acceso-denegado");
            return false;
        }
        return true;
    }

    /**
     * QUÉ HACE: según la ruta, devuelve QUÉ permiso hay que revisar.
     * CÓMO FUNCIONA: mira con qué empieza la ruta y devuelve una referencia al método de Usuario
     *                que hay que preguntar (no lo ejecuta todavía, lo ejecuta preHandle con test()).
     *                Ej.: "/admin/hoteles" -> Usuario::puedeAdministrar.
     *                Si la ruta no es de ninguna sección especial, deja pasar a todos (u -> true).
     * LLAMA A (por referencia, se ejecutan después en preHandle):
     *   - puedeVerMisReservas()     (Usuario.java, lo redefine Cliente.java)
     *   - puedeGestionarReservas()  (Usuario.java, lo redefinen Vendedor.java y Administrador.java)
     *   - puedeAdministrar()        (Usuario.java, lo redefine Administrador.java)
     *   - puedeVerRanking()         (Usuario.java, lo redefinen Duenio.java y Administrador.java)
     */
    private Predicate<Usuario> permisoPara(String ruta) {
        if (ruta.startsWith("/cliente")) return Usuario::puedeVerMisReservas;
        if (ruta.startsWith("/gestion") || ruta.startsWith("/panel")) return Usuario::puedeGestionarReservas;
        if (ruta.startsWith("/admin")) return Usuario::puedeAdministrar;
        if (ruta.startsWith("/duenio")) return Usuario::puedeVerRanking;
        return u -> true;
    }
}
