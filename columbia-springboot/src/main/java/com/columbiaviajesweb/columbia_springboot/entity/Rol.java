package com.columbiaviajesweb.columbia_springboot.entity;

/**
 * Tipos de usuario que pueden acceder al sistema.
 * Cada rol sabe crear una instancia vacía de su clase concreta (patrón fábrica).
 */
public enum Rol {
    CLIENTE("Cliente", "bi-person") {
        /**
         * QUÉ HACE: crea un Cliente vacío.
         * CÓMO FUNCIONA: hace new Cliente().
         * LLAMA A:
         *   - Cliente()  (constructor de Cliente.java)
         */
        @Override public Usuario crearUsuario() { return new Cliente(); }
    },
    VENDEDOR("Vendedor", "bi-briefcase") {
        /**
         * QUÉ HACE: crea un Vendedor vacío.
         * CÓMO FUNCIONA: hace new Vendedor().
         * LLAMA A:
         *   - Vendedor()  (constructor de Vendedor.java)
         */
        @Override public Usuario crearUsuario() { return new Vendedor(); }
    },
    ADMINISTRADOR("Administrador", "bi-shield-lock") {
        /**
         * QUÉ HACE: crea un Administrador vacío.
         * CÓMO FUNCIONA: hace new Administrador().
         * LLAMA A:
         *   - Administrador()  (constructor de Administrador.java)
         */
        @Override public Usuario crearUsuario() { return new Administrador(); }
    },
    DUENIO("Dueño", "bi-gem") {
        /**
         * QUÉ HACE: crea un Duenio vacío.
         * CÓMO FUNCIONA: hace new Duenio().
         * LLAMA A:
         *   - Duenio()  (constructor de Duenio.java)
         */
        @Override public Usuario crearUsuario() { return new Duenio(); }
    };

    private final String etiqueta;
    private final String icono;

    /**
     * QUÉ HACE: constructor del enum; guarda el texto y el ícono de cada rol.
     * CÓMO FUNCIONA: Java lo ejecuta una vez por cada valor (CLIENTE, VENDEDOR, ...)
     *                con los datos que están entre paréntesis arriba.
     * LLAMA A: ninguna función.
     */
    Rol(String etiqueta, String icono) {
        this.etiqueta = etiqueta;
        this.icono = icono;
    }

    /**
     * QUÉ HACE: crea un usuario vacío del tipo correspondiente a este rol (patrón fábrica).
     * CÓMO FUNCIONA: es abstracto; cada valor del enum (arriba) lo implementa con su "new".
     *                Ej.: Rol.VENDEDOR.crearUsuario() devuelve un new Vendedor().
     * LLAMA A: se implementa en cada valor de este mismo archivo.
     *          (Lo usan guardar() y cambiarRol() en UsuarioService.java)
     */
    public abstract Usuario crearUsuario();

    /**
     * QUÉ HACE: devuelve el nombre del rol para mostrar ("Cliente", "Dueño", ...).
     * CÓMO FUNCIONA: devuelve el atributo etiqueta.
     * LLAMA A: ninguna función.
     */
    public String getEtiqueta() { return etiqueta; }

    /**
     * QUÉ HACE: devuelve el ícono de Bootstrap del rol.
     * CÓMO FUNCIONA: devuelve el atributo icono.
     * LLAMA A: ninguna función.
     */
    public String getIcono() { return icono; }
}
