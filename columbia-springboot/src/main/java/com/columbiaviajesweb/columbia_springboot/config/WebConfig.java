package com.columbiaviajesweb.columbia_springboot.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuración web: le dice a Spring que use el SesionInterceptor (el "portero").
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final SesionInterceptor sesionInterceptor;

    /**
     * QUÉ HACE: constructor; recibe el interceptor de sesión.
     * CÓMO FUNCIONA: Spring lo llama solo al arrancar y le pasa el interceptor ya creado.
     * LLAMA A: ninguna función.
     */
    public WebConfig(SesionInterceptor sesionInterceptor) {
        this.sesionInterceptor = sesionInterceptor;
    }

    /**
     * QUÉ HACE: registra el interceptor para que revise TODAS las páginas, menos las públicas
     *           (portada, login, logout, acceso denegado, error, y los archivos css/js/imágenes).
     * CÓMO FUNCIONA: Spring lo llama solo al arrancar. "/**" significa "todas las rutas" y
     *                excludePathPatterns saca de la lista las que no necesitan sesión.
     * LLAMA A:
     *   - addInterceptor(...)        (de Spring, agrega el interceptor)
     *   - addPathPatterns(...)       (de Spring, a qué rutas aplica)
     *   - excludePathPatterns(...)   (de Spring, qué rutas se saltean)
     *   (Después, en cada página, Spring ejecuta preHandle() de SesionInterceptor.java)
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(sesionInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/", "/login", "/logout", "/acceso-denegado", "/error",
                        "/webjars/**", "/css/**", "/js/**", "/img/**", "/favicon.ico");
    }
}
