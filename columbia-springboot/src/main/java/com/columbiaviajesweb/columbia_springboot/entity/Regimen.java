package com.columbiaviajesweb.columbia_springboot.entity;

/**
 * Régimen de hospedaje. Cada régimen aplica un factor sobre el precio por noche del hotel.
 */
public enum Regimen {
    MEDIA_PENSION("Media pensión", 1.0),
    PENSION_COMPLETA("Pensión completa", 1.35);

    private final String etiqueta;
    private final double factorPrecio;

    /**
     * QUÉ HACE: constructor del enum; guarda el texto y el recargo de cada régimen.
     * CÓMO FUNCIONA: Java lo ejecuta una vez por cada valor (MEDIA_PENSION y PENSION_COMPLETA)
     *                con los datos que están entre paréntesis arriba.
     * LLAMA A: ninguna función.
     */
    Regimen(String etiqueta, double factorPrecio) {
        this.etiqueta = etiqueta;
        this.factorPrecio = factorPrecio;
    }

    /**
     * QUÉ HACE: devuelve el nombre para mostrar ("Media pensión" o "Pensión completa").
     * CÓMO FUNCIONA: devuelve el atributo etiqueta.
     * LLAMA A: ninguna función.
     */
    public String getEtiqueta() { return etiqueta; }

    /**
     * QUÉ HACE: devuelve por cuánto se multiplica el precio (1.0 = sin recargo, 1.35 = 35% más).
     * CÓMO FUNCIONA: devuelve el atributo factorPrecio.
     * LLAMA A: ninguna función. (Lo usa calcularImporte() en ReservaHotel.java)
     */
    public double getFactorPrecio() { return factorPrecio; }
}
