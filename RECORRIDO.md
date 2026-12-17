# Recorrido del código para la presentación

Guía para mostrarle al profe cómo funciona Columbia Viajes por dentro, siguiendo el camino que hace un pedido desde que tocás un botón hasta que queda guardado en la base.

Todas las rutas de archivos empiezan en `columbia-springboot/src/main/`. Para no repetir, `.../` quiere decir `java/com/columbiaviajesweb/columbia_springboot/`.

---

## 1. Cómo está armado (en 1 minuto)

La app está en capas. Cada pedido pasa por todas, siempre en el mismo orden:

```
Navegador ──> SesionInterceptor ──> Controller ──> Service ──> Repository ──> Base de datos
 (HTML)        (¿puede entrar?)     (recibe el     (reglas de    (consultas     (MySQL / H2)
                                     formulario)    negocio)      con JPA)
                                          │
                                          └──> Template Thymeleaf (arma la página de respuesta)
```

| Capa | Carpeta | Qué hace | Ejemplo |
|---|---|---|---|
| Entidades | `.../entity/` | Las clases del dominio. JPA las convierte en tablas. | `Hotel`, `Reserva`, `ReservaHotel`, `Usuario`, `Cliente` |
| Repositorios | `.../repository/` | Hablan con la base. Spring Data arma las consultas solo. | `ReservaRepository.contarOcupacion(...)` |
| Servicios | `.../service/` | Las reglas de negocio (no sobrevender, fechas válidas, etc). | `ReservaService.validarHotel(...)` |
| Controladores | `.../controller/` | Reciben cada URL y deciden qué página mostrar. | `GestionController.guardarReservaHotel(...)` |
| Vistas | `resources/templates/` | El HTML con Thymeleaf. | `gestion/reserva-hotel-form.html`, `panel.html` |
| Configuración | `.../config/` | Control de acceso y datos de ejemplo. | `SesionInterceptor`, `DatosIniciales` |

Los dos frameworks: **Spring Boot** (web + JPA/Hibernate para la base) y **Thymeleaf** (las vistas). Bootstrap le da el estilo.

---

## 2. Datos de ejemplo

Los carga `.../config/DatosIniciales.java` al arrancar la app:

- **Con la base vacía** carga todo: 3 sucursales, 5 hoteles, 4 vuelos, los usuarios y 7 reservas.
- **Después**, si todavía no existe el usuario `cliente5`, suma **4 clientes nuevos (cliente5 a cliente8) y 11 reservas más**. Esto funciona también en una base que ya existía (por ejemplo `columbia_final` en la compu BDD): no hace falta borrarla, solo reiniciar la app. Se cargan una sola vez.

Todos los usuarios tienen la clave **1234**: `admin`, `duenio`, `vendedor1`..`vendedor3`, `cliente1`..`cliente8`.

Las reservas nuevas están pensadas para la demo de plazas: **hoy** en el **Hotel Patios de San Telmo (25 plazas)** hay 3 reservas de 4 + 3 + 3 = **10 personas**, así que quedan **15 plazas libres**. En el Llao Llao hay 2 personas alojadas hoy (38 libres de 40).

---

## 3. Mostrar cuántas plazas le quedan a un hotel

### Dónde se ve

- **Panel** (`/panel`, lo ven el vendedor y el admin): tarjeta **"Plazas de los hoteles hoy"** con una barra por hotel: *"15 libres de 25 (10 ocupadas)"*.
- **Hoteles** (`/hoteles`, menú): cada tarjeta dice *"15 / 25 plazas libres hoy"*.
- **Formulario de reserva de hotel**: al lado de cada hotel aparece cuántas plazas libres tiene hoy.

### La cuenta

Cada reserva de hotel tiene un campo **personas**. Cada persona ocupa una plaza.

```
plazas libres = plazas del hotel − suma de personas de las reservas que se cruzan con esas fechas
     15       =        25        −                    10
```

### En el código

1. `.../service/ReservaService.java` → `plazasLibresHoy(hotel)` hace `hotel.getPlazasDisponibles() - plazasOcupadasHoy(hotel)`.
2. `plazasOcupadasHoy(hotel)` le pide a la base las personas alojadas esta noche.
3. `.../repository/ReservaRepository.java` → `contarOcupacion(...)` es la consulta:
   ```sql
   select coalesce(sum(coalesce(r.personas, 1)), 0) from ReservaHotel r
   where r.hotel = :hotel and r.fechaLlegada < :partida and r.fechaPartida > :llegada
   ```
   Suma las personas de las reservas de ese hotel cuyas fechas **se superponen** con las pedidas. (`coalesce(r.personas, 1)`: si una reserva vieja no tiene el dato, cuenta como 1 persona.)
4. `resources/templates/panel.html` muestra el número llamando a `@reservaService.plazasOcupadasHoy(h)`.

### Demo en vivo (2 minutos)

1. Entrá como `vendedor1` → en el panel, Patios de San Telmo dice **15 libres de 25**.
2. **Reservar hotel** → Patios de San Telmo, **3 personas**, llegada hoy, partida mañana → Guardar.
3. Volvé al panel: ahora dice **12 libres de 25 (13 ocupadas)**.
4. Probá reservar **13 personas** para hoy: sale el error *"El hotel Hotel Patios de San Telmo tiene 12 plaza(s) libre(s) para esas fechas y pediste 13"*. Eso es la regla que impide sobrevender.
5. Eliminá la reserva que hiciste (Reservas → tacho) y el panel vuelve a 15.

### Verlo en la base (phpMyAdmin o consola H2)

```sql
-- Personas alojadas HOY en cada hotel
SELECT h.nombre, h.plazas_disponibles,
       COALESCE(SUM(COALESCE(r.personas, 1)), 0) AS ocupadas,
       h.plazas_disponibles - COALESCE(SUM(COALESCE(r.personas, 1)), 0) AS libres
FROM hoteles h
LEFT JOIN reservas r ON r.hotel_id = h.id AND r.tipo = 'HOTEL'
     AND r.fecha_llegada <= CURRENT_DATE AND r.fecha_partida > CURRENT_DATE
GROUP BY h.id, h.nombre, h.plazas_disponibles;
```

---

## 4. Ciclo completo: reservar un hotel

Es el recorrido más completo, porque pasa por todas las capas y usa herencia y polimorfismo.

| # | Qué pasa | Dónde |
|---|---|---|
| 1 | El vendedor toca **Reservar hotel**. El navegador pide `GET /gestion/reservas/hotel/nueva`. | botón en `panel.html` |
| 2 | Antes de llegar al controlador, el **interceptor** revisa que haya sesión y que el usuario tenga permiso para `/gestion` (`puedeGestionarReservas()`). Si es un cliente, lo manda a "acceso denegado". | `.../config/SesionInterceptor.java` → `preHandle` y `permisoPara` |
| 3 | El controlador crea un `ReservaForm` vacío y carga en el modelo los clientes, hoteles y regímenes. | `.../controller/GestionController.java` → `nuevaReservaHotel` y `formularioHotel` |
| 4 | Thymeleaf arma la página con el formulario: turista, hotel, personas, fechas y régimen. El importe estimado se calcula en el navegador con JavaScript. | `templates/gestion/reserva-hotel-form.html` |
| 5 | Al tocar **Guardar**, el navegador manda `POST /gestion/reservas/hotel`. Spring llena el `ReservaForm` con los datos del formulario. | `GestionController.guardarReservaHotel` |
| 6 | El servicio crea una `ReservaHotel` nueva, le pone el cliente y el vendedor (si quien reserva es vendedor, la venta queda a su nombre), el hotel, las fechas y las personas. | `.../service/ReservaService.java` → `guardarHotel` y `completarComunes` |
| 7 | Llama a `guardar(r)`, que está en la clase padre `ServicioBase`: primero **valida** y después guarda. | `.../service/ServicioBase.java` → `guardar` |
| 8 | `validar` está redefinido en `ReservaService` (**polimorfismo**): si la reserva es de hotel llama a `validarHotel`. Ahí revisa hotel y régimen elegidos, fechas (la partida tiene que ser después de la llegada) y **que alcancen las plazas**. Si algo falla tira una `ReglaNegocioException`. | `ReservaService.validar` y `validarHotel` |
| 9 | Si está todo bien, el repositorio hace `save`. Justo antes del INSERT, JPA ejecuta `antesDeGuardar()` (`@PrePersist`), que pone la fecha de la reserva y calcula el importe. | `.../entity/Reserva.java` → `antesDeGuardar` |
| 10 | `calcularImporte()` es **abstracto** en `Reserva` y cada hija lo resuelve a su manera (**polimorfismo**). En `ReservaHotel`: noches × precio por noche × personas × factor del régimen (1 o 1,35). | `.../entity/ReservaHotel.java` → `calcularImporte` |
| 11 | Hibernate hace el `INSERT` en la tabla `reservas` con `tipo = 'HOTEL'` (las dos clases de reserva comparten una tabla: herencia `SINGLE_TABLE`). | `@Inheritance` en `Reserva.java` |
| 12 | El controlador redirige a `/gestion/reservas` con el mensaje *"Reserva R-000XX guardada"*. Si hubo un error, vuelve a mostrar el formulario con el mensaje en rojo. | `GestionController.guardarReservaHotel` |

**Qué cambia después:** la reserva aparece en la lista de reservas, en "Mis viajes" del cliente, en el ranking del dueño (le suma al vendedor) y en las plazas libres del hotel.

---

## 5. Ciclo: dar de baja un usuario

### Baja de un cliente (lo puede hacer el vendedor o el admin)

| # | Qué pasa | Dónde |
|---|---|---|
| 1 | En **Clientes** se toca el tacho. El navegador pide confirmación y manda `POST /gestion/clientes/{id}/eliminar`. | `templates/gestion/clientes.html` |
| 2 | El interceptor revisa el permiso de `/gestion`. | `SesionInterceptor` |
| 3 | El controlador verifica que el id sea de un cliente y llama a `usuarioService.eliminar(id)`. | `GestionController.eliminarCliente` |
| 4 | `eliminar` es el método heredado de `ServicioBase`: hace `deleteById` en el repositorio. | `ServicioBase.eliminar` |
| 5 | Como en `Cliente` la lista de reservas tiene `cascade = CascadeType.REMOVE`, JPA **borra primero sus reservas** y después al cliente (de la tabla `clientes` y de `usuarios`, porque `Usuario` usa herencia `JOINED`). | `.../entity/Cliente.java` |
| 6 | Mensaje: *"Cliente eliminado junto con sus reservas"*. Las plazas que ocupaba en hoteles y vuelos **quedan libres**. | |

**Demo:** dar de baja a `cliente7` (Federico Sosa). En el panel, Patios de San Telmo pasa de 15 a **18 libres** (tenía 3 personas ahí hoy).

### Baja de cualquier usuario (solo admin)

- **Usuarios** → tacho → `POST /admin/usuarios/{id}/eliminar` → `AdminUsuariosController.eliminar` → `UsuarioService.eliminar(id, actual)`.
- Regla: **nadie se puede borrar a sí mismo** (*"No podés eliminar tu propio usuario"*).
- Si es un **vendedor con ventas**, la base no deja borrarlo (sus reservas lo referencian) y aparece *"No se puede eliminar el usuario porque tiene reservas o usuarios asociados"*. Para eso está el cambio de rol: al pasar un vendedor a otro rol, sus reservas siguen existiendo pero quedan sin vendedor (`UsuarioService.cambiarRol`).

---

## 6. Ciclo: iniciar sesión (corto)

1. `POST /login` con código y clave → `AuthController.login`.
2. `UsuarioService.autenticar` busca por código y compara la clave con **BCrypt** (en la base nunca se guarda la clave en texto, solo el hash).
3. Guarda el id en la sesión y redirige a `usuario.getPaginaInicio()`: cada subclase devuelve la suya (cliente → Mis viajes, vendedor/admin → Panel, dueño → Ranking). Eso también es polimorfismo.

---

## 7. Los 5 pilares, dónde mostrarlos

| Pilar | Dónde está |
|---|---|
| **Abstracción** | `Usuario` y `Reserva` son clases abstractas; `ServicioBase<T>` es un servicio genérico abstracto. |
| **Encapsulamiento** | Atributos `private` con getters y setters (Lombok). La clave nunca sale en texto plano. `getPersonas()` protege el dato (nunca devuelve menos de 1). |
| **Herencia** | `Cliente`, `Vendedor`, `Administrador`, `Duenio` heredan de `Usuario`. `ReservaVuelo` y `ReservaHotel` heredan de `Reserva`. Cada servicio hereda de `ServicioBase`. |
| **Polimorfismo** | `calcularImporte()` distinto en vuelo y hotel; permisos `puedeAdministrar()`, `puedeGestionarReservas()`... distintos en cada usuario; `validar()` redefinido en cada servicio; el enum `Rol` con `crearUsuario()`. |
| **Persistencia** | JPA/Hibernate con anotaciones `@Entity`; MySQL (XAMPP) o H2. Herencia `JOINED` para usuarios y `SINGLE_TABLE` para reservas. |

---

## 8. Preguntas que te pueden hacer

- **¿Por qué las reservas de vuelo y hotel están en una sola tabla?** Porque comparten casi todo (cliente, vendedor, fecha, importe). La columna `tipo` dice de qué clase es cada fila (`VUELO` o `HOTEL`).
- **¿Y los usuarios por qué en varias tablas?** Porque cada rol tiene datos distintos (cliente y vendedor tienen sucursal y reservas). Hay una tabla `usuarios` con lo común y una tabla por rol.
- **¿Qué pasa si dos reservas se superponen solo un día?** Cuentan igual: la consulta suma todas las reservas que se cruzan con el rango pedido, así nunca se pasa de las plazas.
- **¿Cómo sabe la app quién puede entrar a cada página?** `SesionInterceptor` mira la URL y le pregunta al usuario si tiene ese permiso; cada subclase responde distinto.
- **¿Dónde se calcula lo que facturó cada vendedor?** `Vendedor.getTotalFacturado()` suma el importe de sus reservas; el ranking del dueño lo ordena de mayor a menor (`UsuarioService.rankingVendedores`).
