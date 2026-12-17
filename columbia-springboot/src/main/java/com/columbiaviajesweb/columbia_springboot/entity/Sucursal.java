package com.columbiaviajesweb.columbia_springboot.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Sucursal de la cadena de agencias.
 * Los getters y setters (getCodigo(), setEmail(), etc.) los genera Lombok con @Getter y @Setter.
 */
@Entity
@Table(name = "sucursales")
@Getter
@Setter
public class Sucursal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El código es obligatorio")
    @Size(max = 10)
    @Column(nullable = false, unique = true, length = 10)
    private String codigo;

    @NotBlank(message = "La dirección es obligatoria")
    @Column(nullable = false, length = 150)
    private String direccion;

    @Email(message = "E-mail inválido")
    @Column(length = 100)
    private String email;

    @Column(length = 30)
    private String telefono;

    /**
     * QUÉ HACE: crea una sucursal vacía.
     * CÓMO FUNCIONA: no hace nada adentro. Lo necesita JPA para leer sucursales de la base
     *                y Spring para llenar el formulario de alta.
     * LLAMA A: ninguna función.
     */
    public Sucursal() { }

    /**
     * QUÉ HACE: crea una sucursal con todos sus datos de una sola vez.
     * CÓMO FUNCIONA: copia cada parámetro en su atributo.
     * LLAMA A: ninguna función. (Lo usa la carga de datos de ejemplo en DatosIniciales.java)
     */
    public Sucursal(String codigo, String direccion, String email, String telefono) {
        this.codigo = codigo;
        this.direccion = direccion;
        this.email = email;
        this.telefono = telefono;
    }
}
