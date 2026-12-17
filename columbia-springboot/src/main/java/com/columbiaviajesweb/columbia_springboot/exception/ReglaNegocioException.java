package com.columbiaviajesweb.columbia_springboot.exception;

/**
 * Se lanza cuando una operación viola una regla del negocio
 * (por ejemplo, no quedan plazas en un vuelo).
 */
public class ReglaNegocioException extends RuntimeException {

    /**
     * QUÉ HACE: crea el error con el mensaje que se le va a mostrar al usuario.
     * CÓMO FUNCIONA: le pasa el mensaje al constructor de RuntimeException (la clase padre),
     *                que lo guarda para devolverlo después con getMessage().
     * LLAMA A:
     *   - super(mensaje)  (constructor de RuntimeException, de Java)
     */
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
