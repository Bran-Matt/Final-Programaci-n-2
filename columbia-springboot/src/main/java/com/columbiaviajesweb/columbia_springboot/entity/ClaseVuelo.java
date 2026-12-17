package com.columbiaviajesweb.columbia_springboot.entity;

/** Clase en la que viaja el turista. */
public enum ClaseVuelo {
    TURISTA("Turista"),
    PRIMERA("Primera");

    private final String etiqueta;

    /**
     * QUÉ HACE: constructor del enum; guarda el texto lindo de cada clase.
     * CÓMO FUNCIONA: Java lo ejecuta una vez por cada valor (TURISTA y PRIMERA)
     *                con el texto que está entre paréntesis arriba.
     * LLAMA A: ninguna función.
     */
    ClaseVuelo(String etiqueta) { this.etiqueta = etiqueta; }

    /**
     * QUÉ HACE: devuelve el nombre para mostrar en pantalla ("Turista" o "Primera").
     * CÓMO FUNCIONA: devuelve el atributo etiqueta.
     * LLAMA A: ninguna función.
     */
    public String getEtiqueta() { return etiqueta; }
}
