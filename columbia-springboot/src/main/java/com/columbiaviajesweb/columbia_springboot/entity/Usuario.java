package com.columbiaviajesweb.columbia_springboot.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Clase abstracta base de todos los usuarios del sistema (abstracción + herencia).
 * Cada subclase define polimórficamente su rol, su página de inicio y sus permisos.
 * Se persiste con la estrategia JOINED: una tabla "usuarios" y una tabla por subclase.
 * Los getters y setters (getNombre(), setClave(), etc.) los genera Lombok con @Getter y @Setter.
 */
@Entity
@Table(name = "usuarios")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
public abstract class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Código con el que el usuario inicia sesión (para un turista, su código de turista). */
    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    /** Clave guardada como hash BCrypt, nunca en texto plano. */
    @Column(nullable = false, length = 100)
    private String clave;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(nullable = false, length = 80)
    private String apellidos;

    @Column(length = 150)
    private String direccion;

    @Column(length = 100)
    private String email;

    @Column(length = 30)
    private String telefono;

    /**
     * QUÉ HACE: devuelve el rol del usuario (cliente, vendedor, administrador o dueño).
     * CÓMO FUNCIONA: es abstracto; cada hija devuelve el suyo.
     * LLAMA A: lo implementan getRol() en Cliente.java, Vendedor.java, Administrador.java y Duenio.java.
     */
    public abstract Rol getRol();

    /**
     * QUÉ HACE: devuelve la página a la que se lo manda al iniciar sesión.
     * CÓMO FUNCIONA: es abstracto; cada hija devuelve su ruta.
     * LLAMA A: lo implementan getPaginaInicio() en Cliente.java, Vendedor.java,
     *          Administrador.java y Duenio.java. (Lo usa login() en AuthController.java)
     */
    public abstract String getPaginaInicio();

    /**
     * QUÉ HACE: dice si puede ver sus propias reservas (solo consulta).
     * CÓMO FUNCIONA: por defecto devuelve false; Cliente.java lo pisa con true.
     * LLAMA A: ninguna función. (Lo usa permisoPara() en SesionInterceptor.java)
     */
    public boolean puedeVerMisReservas() { return false; }

    /**
     * QUÉ HACE: dice si puede administrar clientes y reservas.
     * CÓMO FUNCIONA: por defecto devuelve false; Vendedor.java y Administrador.java lo pisan con true.
     * LLAMA A: ninguna función. (Lo usa permisoPara() en SesionInterceptor.java)
     */
    public boolean puedeGestionarReservas() { return false; }

    /**
     * QUÉ HACE: dice si puede administrar sucursales, hoteles, vuelos y usuarios.
     * CÓMO FUNCIONA: por defecto devuelve false; Administrador.java lo pisa con true.
     * LLAMA A: ninguna función. (Lo usa permisoPara() en SesionInterceptor.java)
     */
    public boolean puedeAdministrar() { return false; }

    /**
     * QUÉ HACE: dice si puede ver el ranking de vendedores por facturación.
     * CÓMO FUNCIONA: por defecto devuelve false; Duenio.java y Administrador.java lo pisan con true.
     * LLAMA A: ninguna función. (Lo usa permisoPara() en SesionInterceptor.java)
     */
    public boolean puedeVerRanking() { return false; }

    /**
     * QUÉ HACE: devuelve nombre y apellidos juntos, por ejemplo "Juan Pérez".
     * CÓMO FUNCIONA: concatena nombre + espacio + apellidos.
     * LLAMA A: ninguna función.
     */
    public String getNombreCompleto() {
        return nombre + " " + apellidos;
    }

    /**
     * QUÉ HACE: devuelve las iniciales en mayúscula, por ejemplo "JP" (para el avatar redondo).
     * CÓMO FUNCIONA: toma la primera letra del nombre y la primera del apellido
     *                (si alguno está vacío usa ""), las junta y las pasa a mayúscula.
     * LLAMA A:
     *   - substring(...)    (de Java, corta un pedazo del texto)
     *   - toUpperCase()     (de Java, pasa a mayúsculas)
     */
    public String getIniciales() {
        String a = nombre == null || nombre.isEmpty() ? "" : nombre.substring(0, 1);
        String b = apellidos == null || apellidos.isEmpty() ? "" : apellidos.substring(0, 1);
        return (a + b).toUpperCase();
    }
}
