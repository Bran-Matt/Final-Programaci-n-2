package com.columbiaviajesweb.columbia_springboot.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Reserva abstracta que un vendedor hace para un turista.
 * Cada tipo concreto (vuelo u hotel) calcula su importe de forma polimórfica.
 * Se persiste en una sola tabla con una columna "tipo" que distingue la subclase.
 * Los getters y setters (getCliente(), setImporte(), etc.) los genera Lombok con @Getter y @Setter.
 */
@Entity
@Table(name = "reservas")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
@Getter
@Setter
public abstract class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    /** Vendedor que hizo la venta (a quien se le factura). */
    @ManyToOne
    @JoinColumn(name = "vendedor_id")
    private Vendedor vendedor;

    @Column(nullable = false)
    private LocalDateTime fechaReserva;

    /** Importe congelado al momento de guardar la reserva. */
    @Column(nullable = false)
    private double importe;

    /**
     * QUÉ HACE: calcula cuánto cuesta la reserva.
     * CÓMO FUNCIONA: es abstracto (no tiene código acá). Cada hija lo resuelve a su manera:
     *                ReservaVuelo cobra el pasaje y ReservaHotel cobra noches x personas x régimen.
     * LLAMA A: lo implementan calcularImporte() en ReservaVuelo.java y en ReservaHotel.java.
     */
    public abstract double calcularImporte();

    /**
     * QUÉ HACE: devuelve el nombre del tipo de reserva para mostrar ("Vuelo" u "Hotel").
     * CÓMO FUNCIONA: abstracto; cada hija devuelve su texto.
     * LLAMA A: lo implementan getTipo() en ReservaVuelo.java y en ReservaHotel.java.
     */
    public abstract String getTipo();

    /**
     * QUÉ HACE: devuelve el nombre del ícono de Bootstrap que se dibuja al lado de la reserva.
     * CÓMO FUNCIONA: abstracto; cada hija devuelve su ícono (avión o edificio).
     * LLAMA A: lo implementan getIcono() en ReservaVuelo.java y en ReservaHotel.java.
     */
    public abstract String getIcono();

    /**
     * QUÉ HACE: devuelve una descripción corta de lo reservado (qué vuelo o qué hotel).
     * CÓMO FUNCIONA: abstracto; cada hija arma su texto.
     * LLAMA A: lo implementan getDescripcion() en ReservaVuelo.java y en ReservaHotel.java.
     */
    public abstract String getDescripcion();

    /**
     * QUÉ HACE: devuelve el detalle extra (clase y fecha del vuelo, o régimen y fechas del hotel).
     * CÓMO FUNCIONA: abstracto; cada hija arma su texto.
     * LLAMA A: lo implementan getDetalle() en ReservaVuelo.java y en ReservaHotel.java.
     */
    public abstract String getDetalle();

    /**
     * QUÉ HACE: completa la fecha y el importe justo antes de guardar la reserva en la base.
     * CÓMO FUNCIONA: JPA lo ejecuta solo, gracias a @PrePersist (antes de insertar) y
     *                @PreUpdate (antes de modificar). Si no hay fecha, pone la de ahora.
     *                Después guarda en "importe" el resultado de calcularImporte(); como es
     *                polimórfico, se ejecuta el cálculo de vuelo o el de hotel según el objeto.
     * LLAMA A:
     *   - LocalDateTime.now()  (de Java, da la fecha y hora actual)
     *   - calcularImporte()    (ReservaVuelo.java o ReservaHotel.java, según el tipo)
     */
    @PrePersist
    @PreUpdate
    void antesDeGuardar() {
        if (fechaReserva == null) {
            fechaReserva = LocalDateTime.now();
        }
        importe = calcularImporte();
    }

    /**
     * QUÉ HACE: arma el código visible de la reserva, por ejemplo "R-00007".
     * CÓMO FUNCIONA: toma el id (o 0 si todavía no se guardó) y lo rellena con ceros
     *                hasta 5 dígitos usando String.format.
     * LLAMA A:
     *   - String.format(...)  (de Java)
     */
    public String getCodigo() {
        return String.format("R-%05d", id == null ? 0 : id);
    }
}
