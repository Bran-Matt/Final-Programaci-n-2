package com.columbiaviajesweb.columbia_springboot.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * Vuelo regular contratado en exclusiva por la cadena.
 * Las plazas de primera clase son las plazas totales menos las de clase turista.
 * Los getters y setters (getNumero(), setOrigen(), etc.) los genera Lombok con @Getter y @Setter.
 */
@Entity
@Table(name = "vuelos")
@Getter
@Setter
public class Vuelo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El número de vuelo es obligatorio")
    @Size(max = 10)
    @Column(nullable = false, unique = true, length = 10)
    private String numero;

    @NotNull(message = "Indicá fecha y hora")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @Column(nullable = false)
    private LocalDateTime fechaHora;

    @NotBlank(message = "El origen es obligatorio")
    @Column(nullable = false, length = 80)
    private String origen;

    @NotBlank(message = "El destino es obligatorio")
    @Column(nullable = false, length = 80)
    private String destino;

    @NotNull(message = "Indicá las plazas totales")
    @Min(value = 1, message = "Debe tener al menos 1 plaza")
    @Column(nullable = false)
    private Integer plazasTotales;

    @NotNull(message = "Indicá las plazas de clase turista")
    @PositiveOrZero
    @Column(nullable = false)
    private Integer plazasTurista;

    @NotNull(message = "Indicá el precio")
    @PositiveOrZero
    @Column(nullable = false)
    private Double precioTurista;

    @NotNull(message = "Indicá el precio")
    @PositiveOrZero
    @Column(nullable = false)
    private Double precioPrimera;

    /**
     * QUÉ HACE: crea un vuelo vacío.
     * CÓMO FUNCIONA: no hace nada adentro. Lo necesita JPA para leer vuelos de la base
     *                y Spring para llenar el formulario de alta.
     * LLAMA A: ninguna función.
     */
    public Vuelo() { }

    /**
     * QUÉ HACE: crea un vuelo con todos sus datos de una sola vez.
     * CÓMO FUNCIONA: copia cada parámetro en su atributo.
     * LLAMA A: ninguna función. (Lo usa la carga de datos de ejemplo en DatosIniciales.java)
     */
    public Vuelo(String numero, LocalDateTime fechaHora, String origen, String destino,
                 int plazasTotales, int plazasTurista, double precioTurista, double precioPrimera) {
        this.numero = numero;
        this.fechaHora = fechaHora;
        this.origen = origen;
        this.destino = destino;
        this.plazasTotales = plazasTotales;
        this.plazasTurista = plazasTurista;
        this.precioTurista = precioTurista;
        this.precioPrimera = precioPrimera;
    }

    /**
     * QUÉ HACE: calcula cuántas plazas de primera clase tiene el vuelo.
     * CÓMO FUNCIONA: plazas totales - plazas de turista. Si falta algún dato devuelve 0.
     * LLAMA A: ninguna función.
     */
    public int getPlazasPrimera() {
        if (plazasTotales == null || plazasTurista == null) return 0;
        return plazasTotales - plazasTurista;
    }

    /**
     * QUÉ HACE: devuelve cuántas plazas tiene el vuelo en la clase pedida.
     * CÓMO FUNCIONA: si la clase es TURISTA devuelve plazasTurista; si no, las de primera.
     * LLAMA A:
     *   - getPlazasPrimera()  (este archivo)
     */
    public int getPlazas(ClaseVuelo clase) {
        return clase == ClaseVuelo.TURISTA ? plazasTurista : getPlazasPrimera();
    }

    /**
     * QUÉ HACE: devuelve el precio del pasaje en la clase pedida.
     * CÓMO FUNCIONA: si la clase es TURISTA devuelve precioTurista; si no, precioPrimera.
     * LLAMA A: ninguna función. (Lo usa calcularImporte() en ReservaVuelo.java)
     */
    public double getPrecio(ClaseVuelo clase) {
        return clase == ClaseVuelo.TURISTA ? precioTurista : precioPrimera;
    }

    /**
     * QUÉ HACE: controla que las plazas de turista no sean más que las plazas totales.
     * CÓMO FUNCIONA: gracias a @AssertTrue, Spring lo revisa solo cuando se valida el formulario
     *                (@Valid). Si devuelve false, muestra el mensaje de error de arriba.
     *                Si falta algún dato devuelve true (de eso se encargan los @NotNull).
     * LLAMA A: ninguna función.
     */
    @AssertTrue(message = "Las plazas de clase turista no pueden superar las plazas totales")
    public boolean isPlazasValidas() {
        return plazasTotales == null || plazasTurista == null || plazasTurista <= plazasTotales;
    }

    /**
     * QUÉ HACE: devuelve la ruta del vuelo, por ejemplo "Buenos Aires → Bariloche".
     * CÓMO FUNCIONA: junta origen, una flecha y destino.
     * LLAMA A: ninguna función.
     */
    public String getRuta() {
        return origen + " → " + destino;
    }
}
