package com.columbiaviajesweb.columbia_springboot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal: desde acá arranca toda la aplicación web.
 */
@SpringBootApplication
public class ColumbiaSpringbootApplication {

    /**
     * QUÉ HACE: arranca la aplicación (el servidor web en el puerto 8080).
     * CÓMO FUNCIONA: le pide a Spring Boot que levante todo. Spring busca solo las clases
     *                marcadas (@Controller, @Service, @Component...), las crea, conecta la base
     *                de datos y prende el servidor Tomcat que viene adentro.
     *                Al terminar de arrancar se ejecuta run() de DatosIniciales.java.
     * LLAMA A:
     *   - SpringApplication.run(...)  (de Spring Boot)
     */
    public static void main(String[] args) {
        SpringApplication.run(ColumbiaSpringbootApplication.class, args);
    }
}
