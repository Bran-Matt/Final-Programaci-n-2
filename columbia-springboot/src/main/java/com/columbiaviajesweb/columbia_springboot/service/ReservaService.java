package com.columbiaviajesweb.columbia_springboot.service;

import com.columbiaviajesweb.columbia_springboot.dto.ReservaForm;
import com.columbiaviajesweb.columbia_springboot.entity.*;
import com.columbiaviajesweb.columbia_springboot.exception.ReglaNegocioException;
import com.columbiaviajesweb.columbia_springboot.repository.ReservaRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Gestión de reservas de vuelos y hoteles, con control de plazas disponibles.
 * Hereda listar, buscar, guardar, eliminar y contar de ServicioBase.java.
 */
@Service
@Transactional
public class ReservaService extends ServicioBase<Reserva> {

    private final ReservaRepository repo;
    private final UsuarioService usuarioService;
    private final VueloService vueloService;
    private final HotelService hotelService;

    /**
     * QUÉ HACE: constructor; recibe el repositorio de reservas y los servicios que necesita.
     * CÓMO FUNCIONA: Spring lo llama solo al arrancar y le pasa cada objeto ya creado.
     * LLAMA A: ninguna función.
     */
    public ReservaService(ReservaRepository repo, UsuarioService usuarioService,
                          VueloService vueloService, HotelService hotelService) {
        this.repo = repo;
        this.usuarioService = usuarioService;
        this.vueloService = vueloService;
        this.hotelService = hotelService;
    }

    /**
     * QUÉ HACE: le dice a ServicioBase qué repositorio usar.
     * CÓMO FUNCIONA: devuelve el ReservaRepository.
     * LLAMA A: ninguna función.
     */
    @Override protected JpaRepository<Reserva, Long> repositorio() { return repo; }

    /**
     * QUÉ HACE: devuelve "la reserva" para los mensajes de error de ServicioBase.
     * CÓMO FUNCIONA: devuelve un texto fijo.
     * LLAMA A: ninguna función.
     */
    @Override protected String nombreEntidad() { return "la reserva"; }

    /**
     * QUÉ HACE: devuelve todas las reservas, de la más nueva a la más vieja.
     * CÓMO FUNCIONA: pisa el listar() de ServicioBase para traerlas ordenadas.
     * LLAMA A:
     *   - findAllByOrderByFechaReservaDesc()  (ReservaRepository.java)
     */
    @Override
    public List<Reserva> listar() { return repo.findAllByOrderByFechaReservaDesc(); }

    /**
     * QUÉ HACE: devuelve las 5 reservas más nuevas (para el panel).
     * CÓMO FUNCIONA: se lo pide al repositorio.
     * LLAMA A:
     *   - findTop5ByOrderByFechaReservaDesc()  (ReservaRepository.java)
     */
    public List<Reserva> ultimas() { return repo.findTop5ByOrderByFechaReservaDesc(); }

    /**
     * QUÉ HACE: devuelve las reservas que vendió un vendedor (para su panel).
     * CÓMO FUNCIONA: se lo pide al repositorio, ordenadas de la más nueva a la más vieja.
     * LLAMA A:
     *   - findByVendedorOrderByFechaReservaDesc(...)  (ReservaRepository.java)
     */
    @Transactional(readOnly = true)
    public List<Reserva> delVendedor(Vendedor vendedor) {
        return repo.findByVendedorOrderByFechaReservaDesc(vendedor);
    }

    /**
     * QUÉ HACE: devuelve la plata total facturada (suma de todas las reservas).
     * CÓMO FUNCIONA: se lo pide al repositorio, que hace un SUM en la base.
     * LLAMA A:
     *   - sumarImportes()  (ReservaRepository.java)
     */
    public double facturacionTotal() { return repo.sumarImportes(); }

    /**
     * Valida las reglas de cada tipo de reserva (polimorfismo con pattern matching).
     *
     * QUÉ HACE: antes de guardar, revisa que la reserva tenga cliente y que cumpla
     *           las reglas de su tipo (vuelo u hotel).
     * CÓMO FUNCIONA: pisa el validar() de ServicioBase. Si no hay cliente, lanza error.
     *                Con instanceof ve si es de vuelo o de hotel y llama a la validación que toca.
     * LLAMA A:
     *   - getCliente()               (Reserva.java, lo genera Lombok)
     *   - validarVuelo(...)          (este archivo)
     *   - validarHotel(...)          (este archivo)
     *   - ReglaNegocioException(...) (ReglaNegocioException.java)
     */
    @Override
    protected void validar(Reserva r) {
        if (r.getCliente() == null) throw new ReglaNegocioException("Elegí un cliente");
        if (r instanceof ReservaVuelo rv) {
            validarVuelo(rv);
        } else if (r instanceof ReservaHotel rh) {
            validarHotel(rh);
        }
    }

    /**
     * QUÉ HACE: revisa una reserva de vuelo: que tenga vuelo y clase, y que queden plazas.
     * CÓMO FUNCIONA: si falta el vuelo o la clase, lanza error. Después calcula las plazas
     *                libres de esa clase; si son 0 o menos, lanza error ("No quedan plazas...").
     * LLAMA A:
     *   - getVuelo(), getClase(), getId()  (ReservaVuelo.java / Reserva.java, los genera Lombok)
     *   - plazasLibres(vuelo, clase, id)   (este archivo)
     *   - getEtiqueta()                    (ClaseVuelo.java)
     *   - getNumero()                      (Vuelo.java, lo genera Lombok)
     *   - ReglaNegocioException(...)       (ReglaNegocioException.java)
     */
    private void validarVuelo(ReservaVuelo rv) {
        if (rv.getVuelo() == null || rv.getClase() == null) {
            throw new ReglaNegocioException("Elegí el vuelo y la clase");
        }
        if (plazasLibres(rv.getVuelo(), rv.getClase(), rv.getId()) <= 0) {
            throw new ReglaNegocioException("No quedan plazas en clase " + rv.getClase().getEtiqueta()
                    + " en el vuelo " + rv.getVuelo().getNumero());
        }
    }

    /**
     * QUÉ HACE: revisa una reserva de hotel: hotel y régimen elegidos, fechas cargadas,
     *           partida después de llegada, y que entren las personas en las plazas libres.
     * CÓMO FUNCIONA: va controlando cada regla y lanza un error apenas una falla.
     *                Para las plazas: cuenta cuántas personas ya están alojadas en esas fechas
     *                (sin contar esta misma reserva si se está editando), se lo resta a las plazas
     *                del hotel y compara con las personas pedidas.
     * LLAMA A:
     *   - getHotel(), getRegimen(), getFechaLlegada(), getFechaPartida()  (ReservaHotel.java, Lombok)
     *   - getPersonas()                    (ReservaHotel.java)
     *   - isAfter(...)                     (de Java, compara dos fechas)
     *   - contarOcupacion(...)             (ReservaRepository.java)
     *   - idONinguno(...)                  (ServicioBase.java)
     *   - getPlazasDisponibles(), getNombre()  (Hotel.java, los genera Lombok)
     *   - Math.max(...)                    (de Java, el mayor de dos números; evita mostrar negativos)
     *   - ReglaNegocioException(...)       (ReglaNegocioException.java)
     */
    private void validarHotel(ReservaHotel rh) {
        if (rh.getHotel() == null || rh.getRegimen() == null) {
            throw new ReglaNegocioException("Elegí el hotel y el régimen");
        }
        if (rh.getFechaLlegada() == null || rh.getFechaPartida() == null) {
            throw new ReglaNegocioException("Indicá la fecha de llegada y de partida");
        }
        if (!rh.getFechaPartida().isAfter(rh.getFechaLlegada())) {
            throw new ReglaNegocioException("La fecha de partida debe ser posterior a la de llegada");
        }
        // Plazas libres = plazas del hotel - personas que ya están alojadas en esas fechas
        long ocupadas = repo.contarOcupacion(rh.getHotel(), rh.getFechaLlegada(), rh.getFechaPartida(),
                idONinguno(rh.getId()));
        long libres = rh.getHotel().getPlazasDisponibles() - ocupadas;
        if (rh.getPersonas() > libres) {
            throw new ReglaNegocioException("El hotel " + rh.getHotel().getNombre() + " tiene "
                    + Math.max(libres, 0) + " plaza(s) libre(s) para esas fechas y pediste " + rh.getPersonas());
        }
    }

    /**
     * Plazas que quedan libres en un vuelo para una clase.
     *
     * QUÉ HACE: calcula cuántos pasajes quedan en esa clase del vuelo.
     * CÓMO FUNCIONA: plazas de esa clase - pasajes ya vendidos (sin contar la reserva excluirId).
     * LLAMA A:
     *   - getPlazas(clase)     (Vuelo.java)
     *   - contarPasajes(...)   (ReservaRepository.java)
     *   - idONinguno(...)      (ServicioBase.java)
     */
    @Transactional(readOnly = true)
    public long plazasLibres(Vuelo vuelo, ClaseVuelo clase, Long excluirId) {
        return vuelo.getPlazas(clase) - repo.contarPasajes(vuelo, clase, idONinguno(excluirId));
    }

    /**
     * QUÉ HACE: igual que el de arriba, pero recibe la clase como texto ("TURISTA" o "PRIMERA").
     *           Lo usan las páginas HTML (index, panel, catálogo de vuelos y
     *           formulario de reserva de vuelo) para mostrar las plazas libres de cada vuelo.
     * CÓMO FUNCIONA: convierte el texto al enum y llama a la otra versión (sobrecarga),
     *                sin excluir ninguna reserva.
     * LLAMA A:
     *   - ClaseVuelo.valueOf(...)              (de Java, convierte texto en valor del enum ClaseVuelo.java)
     *   - plazasLibres(vuelo, clase, null)     (este archivo)
     */
    @Transactional(readOnly = true)
    public long plazasLibres(Vuelo vuelo, String clase) {
        return plazasLibres(vuelo, ClaseVuelo.valueOf(clase), null);
    }

    /**
     * Plazas del hotel ocupadas la noche de hoy (suma de personas alojadas).
     *
     * QUÉ HACE: cuenta cuántas personas duermen hoy en el hotel (lo usa panel.html).
     * CÓMO FUNCIONA: le pide al repositorio la ocupación entre hoy y mañana (una noche).
     *                Pasa -1 como excluirId porque no hay que dejar afuera ninguna reserva.
     * LLAMA A:
     *   - LocalDate.now()       (de Java, fecha de hoy)
     *   - contarOcupacion(...)  (ReservaRepository.java)
     */
    @Transactional(readOnly = true)
    public long plazasOcupadasHoy(Hotel hotel) {
        LocalDate hoy = LocalDate.now();
        return repo.contarOcupacion(hotel, hoy, hoy.plusDays(1), -1L);
    }

    /**
     * Plazas del hotel libres para la noche de hoy. Ej.: 25 plazas - 10 personas = 15 libres.
     *
     * QUÉ HACE: calcula cuántas plazas le quedan libres hoy al hotel
     *           (se muestra en catalogo/hoteles.html y en el formulario de reserva de hotel).
     * CÓMO FUNCIONA: plazas del hotel - personas alojadas hoy.
     * LLAMA A:
     *   - getPlazasDisponibles()  (Hotel.java, lo genera Lombok)
     *   - plazasOcupadasHoy(...)  (este archivo)
     */
    @Transactional(readOnly = true)
    public long plazasLibresHoy(Hotel hotel) {
        return hotel.getPlazasDisponibles() - plazasOcupadasHoy(hotel);
    }

    /**
     * Crea o modifica una reserva de vuelo.
     * @param actual usuario que realiza la operación; si es vendedor, se le asigna la venta
     *
     * QUÉ HACE: pasa los datos del formulario a una ReservaVuelo y la guarda.
     * CÓMO FUNCIONA: si el formulario no tiene id crea una reserva nueva; si tiene, busca la
     *                existente. Completa cliente y vendedor, pone el vuelo y la clase, y la guarda
     *                (guardar() valida primero; si no hay plazas, lanza error).
     * LLAMA A:
     *   - getId(), getVueloId(), getClase()  (ReservaForm.java, los genera Lombok)
     *   - ReservaVuelo()                     (constructor de ReservaVuelo.java)
     *   - buscar(...)                        (ServicioBase.java)
     *   - completarComunes(...)              (este archivo)
     *   - buscar(...)                        (VueloService.java, heredado de ServicioBase.java)
     *   - setVuelo(), setClase()             (ReservaVuelo.java, los genera Lombok)
     *   - guardar(...)                       (ServicioBase.java, que llama a validar() de este archivo)
     */
    public Reserva guardarVuelo(ReservaForm f, Usuario actual) {
        ReservaVuelo r = f.getId() == null ? new ReservaVuelo() : (ReservaVuelo) buscar(f.getId());
        completarComunes(r, f, actual);
        r.setVuelo(f.getVueloId() == null ? null : vueloService.buscar(f.getVueloId()));
        r.setClase(f.getClase());
        return guardar(r);
    }

    /**
     * Crea o modifica una reserva de hotel.
     *
     * QUÉ HACE: pasa los datos del formulario a una ReservaHotel y la guarda.
     * CÓMO FUNCIONA: si el formulario no tiene id crea una reserva nueva; si tiene, busca la
     *                existente. Completa cliente y vendedor, pone hotel, régimen y fechas.
     *                Si las personas son menos de 1 lanza error. Al final la guarda
     *                (guardar() valida fechas y plazas; si algo falla, lanza error).
     * LLAMA A:
     *   - getId(), getHotelId(), getRegimen(), getFechaLlegada(), getFechaPartida(), getPersonas()
     *                                        (ReservaForm.java, los genera Lombok)
     *   - ReservaHotel()                     (constructor de ReservaHotel.java)
     *   - buscar(...)                        (ServicioBase.java)
     *   - completarComunes(...)              (este archivo)
     *   - buscar(...)                        (HotelService.java, heredado de ServicioBase.java)
     *   - setHotel(), setRegimen(), setFechaLlegada(), setFechaPartida(), setPersonas()
     *                                        (ReservaHotel.java, los genera Lombok)
     *   - ReglaNegocioException(...)         (ReglaNegocioException.java)
     *   - guardar(...)                       (ServicioBase.java, que llama a validar() de este archivo)
     */
    public Reserva guardarHotel(ReservaForm f, Usuario actual) {
        ReservaHotel r = f.getId() == null ? new ReservaHotel() : (ReservaHotel) buscar(f.getId());
        completarComunes(r, f, actual);
        r.setHotel(f.getHotelId() == null ? null : hotelService.buscar(f.getHotelId()));
        r.setRegimen(f.getRegimen());
        r.setFechaLlegada(f.getFechaLlegada());
        r.setFechaPartida(f.getFechaPartida());
        if (f.getPersonas() == null || f.getPersonas() < 1) {
            throw new ReglaNegocioException("La reserva tiene que ser para al menos 1 persona");
        }
        r.setPersonas(f.getPersonas());
        return guardar(r);
    }

    /**
     * QUÉ HACE: completa los datos que tienen las dos clases de reserva: cliente y vendedor.
     * CÓMO FUNCIONA: busca el cliente elegido en el formulario. Para el vendedor:
     *                - si quien la carga es un vendedor, la venta queda a su nombre
     *                  (solo si la reserva todavía no tenía vendedor);
     *                - si es un administrador, usa el vendedor elegido en el formulario (o ninguno).
     * LLAMA A:
     *   - getClienteId(), getVendedorId()  (ReservaForm.java, los genera Lombok)
     *   - buscarCliente(...)               (UsuarioService.java)
     *   - buscarVendedor(...)              (UsuarioService.java)
     *   - setCliente(), getVendedor(), setVendedor()  (Reserva.java, los genera Lombok)
     */
    private void completarComunes(Reserva r, ReservaForm f, Usuario actual) {
        r.setCliente(f.getClienteId() == null ? null : usuarioService.buscarCliente(f.getClienteId()));
        if (actual instanceof Vendedor v) {
            if (r.getVendedor() == null) r.setVendedor(v);
        } else {
            r.setVendedor(f.getVendedorId() == null ? null : usuarioService.buscarVendedor(f.getVendedorId()));
        }
    }
}
