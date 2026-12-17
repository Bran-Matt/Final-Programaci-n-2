package com.columbiaviajesweb.columbia_springboot.config;

import com.columbiaviajesweb.columbia_springboot.dto.ReservaForm;
import com.columbiaviajesweb.columbia_springboot.entity.*;
import com.columbiaviajesweb.columbia_springboot.repository.*;
import com.columbiaviajesweb.columbia_springboot.service.ReservaService;
import com.columbiaviajesweb.columbia_springboot.service.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Carga datos de ejemplo al arrancar la aplicación. Todos los usuarios de prueba tienen la clave 1234.
 * <ul>
 *   <li>Con la base vacía carga sucursales, hoteles, vuelos, usuarios y las primeras reservas.</li>
 *   <li>Después suma reservas de muestra para la presentación (también en una base que ya existía).
 *       Se cargan una sola vez: si ya existe el usuario "cliente5", no se vuelven a cargar.</li>
 * </ul>
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioService usuarios;
    private final ReservaService reservas;
    private final UsuarioRepository usuarioRepo;
    private final SucursalRepository sucursalRepo;
    private final HotelRepository hotelRepo;
    private final VueloRepository vueloRepo;

    public DatosIniciales(UsuarioService usuarios, ReservaService reservas, UsuarioRepository usuarioRepo,
                          SucursalRepository sucursalRepo, HotelRepository hotelRepo, VueloRepository vueloRepo) {
        this.usuarios = usuarios;
        this.reservas = reservas;
        this.usuarioRepo = usuarioRepo;
        this.sucursalRepo = sucursalRepo;
        this.hotelRepo = hotelRepo;
        this.vueloRepo = vueloRepo;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepo.count() == 0) {
            cargarDatosBase();
        }
        if (usuarioRepo.findByCodigoIgnoreCase("cliente5").isEmpty()) {
            cargarReservasDeMuestra();
        }
    }

    private void cargarDatosBase() {
        Sucursal centro = sucursalRepo.save(new Sucursal("SUC01", "Av. Corrientes 1234, CABA", "centro@columbiaviajes.com.ar", "011 4321-0001"));
        Sucursal belgrano = sucursalRepo.save(new Sucursal("SUC02", "Av. Cabildo 2050, CABA", "belgrano@columbiaviajes.com.ar", "011 4321-0002"));
        Sucursal cordoba = sucursalRepo.save(new Sucursal("SUC03", "Bv. San Juan 450, Córdoba", "cordoba@columbiaviajes.com.ar", "0351 422-0003"));

        Hotel h1 = hotelRepo.save(new Hotel("H001", "Llao Llao Resort", "Av. Bustillo km 25", "Bariloche", "0294 444-8530", 40, 180000.0));
        Hotel h2 = hotelRepo.save(new Hotel("H002", "Costa Galana", "Bv. Peralta Ramos 5725", "Mar del Plata", "0223 410-5000", 60, 95000.0));
        Hotel h3 = hotelRepo.save(new Hotel("H003", "Hotel Patios de San Telmo", "Chacabuco 752", "Buenos Aires", "011 4307-0480", 25, 70000.0));
        Hotel h4 = hotelRepo.save(new Hotel("H004", "Cataratas Lodge", "Ruta 12 km 4", "Puerto Iguazú", "03757 49-1800", 30, 120000.0));
        hotelRepo.save(new Hotel("H005", "Mendoza Wine Suites", "San Martín 1020", "Mendoza", "0261 425-1100", 20, 85000.0));

        LocalDateTime base = LocalDate.now().plusDays(10).atTime(8, 30);
        Vuelo v1 = vueloRepo.save(new Vuelo("CV101", base, "Buenos Aires", "Bariloche", 180, 160, 145000, 320000));
        Vuelo v2 = vueloRepo.save(new Vuelo("CV202", base.plusDays(3).withHour(14), "Buenos Aires", "Iguazú", 150, 135, 120000, 260000));
        Vuelo v3 = vueloRepo.save(new Vuelo("CV303", base.plusDays(7).withHour(19), "Córdoba", "Mendoza", 90, 80, 80000, 175000));
        vueloRepo.save(new Vuelo("CV404", base.plusDays(15).withHour(6), "Buenos Aires", "Mar del Plata", 120, 110, 60000, 130000));

        usuarios.crear(new Duenio(), "duenio", "1234", "Diego", "Columbia", "Av. Libertador 100", "duenio@columbiaviajes.com.ar", "011 5555-0000");
        usuarios.crear(new Administrador(), "admin", "1234", "Ana", "Gómez", "Florida 300", "admin@columbiaviajes.com.ar", "011 5555-0001");

        Vendedor ven1 = vendedor("vendedor1", "Lucía", "Fernández", centro);
        Vendedor ven2 = vendedor("vendedor2", "Martín", "López", belgrano);
        Vendedor ven3 = vendedor("vendedor3", "Sofía", "Ramírez", cordoba);

        Cliente c1 = cliente("cliente1", "Juan", "Pérez", centro);
        Cliente c2 = cliente("cliente2", "María", "González", belgrano);
        Cliente c3 = cliente("cliente3", "Carlos", "Díaz", cordoba);
        Cliente c4 = cliente("cliente4", "Valentina", "Torres", centro);

        LocalDate llegada = base.toLocalDate();
        vuelo(c1, ven1, v1, ClaseVuelo.PRIMERA);
        hotel(c1, ven1, h1, Regimen.PENSION_COMPLETA, llegada, llegada.plusDays(5));
        vuelo(c2, ven2, v2, ClaseVuelo.TURISTA);
        hotel(c2, ven2, h4, Regimen.MEDIA_PENSION, llegada.plusDays(3), llegada.plusDays(6));
        vuelo(c3, ven3, v3, ClaseVuelo.TURISTA);
        hotel(c4, ven1, h2, Regimen.MEDIA_PENSION, llegada.plusDays(15), llegada.plusDays(19));
        hotel(c3, ven2, h3, Regimen.MEDIA_PENSION, llegada.plusDays(20), llegada.plusDays(22));
    }

    /**
     * Reservas extra para mostrar en la presentación. Las de hoy en el Hotel Patios de San Telmo
     * (25 plazas) suman 4 + 3 + 3 = 10 personas, así que ese hotel queda con 15 plazas libres hoy.
     */
    private void cargarReservasDeMuestra() {
        Vendedor ven1 = usuario("vendedor1", Vendedor.class);
        Vendedor ven2 = usuario("vendedor2", Vendedor.class);
        Vendedor ven3 = usuario("vendedor3", Vendedor.class);
        Cliente c1 = usuario("cliente1", Cliente.class);
        Hotel llao = hotel("H001"), patios = hotel("H003"), cataratas = hotel("H004"), mendoza = hotel("H005");
        Vuelo bariloche = vuelo("CV101"), iguazu = vuelo("CV202"), mendozaVuelo = vuelo("CV303"), mdq = vuelo("CV404");
        if (ven1 == null || ven2 == null || ven3 == null || c1 == null || llao == null || patios == null
                || cataratas == null || mendoza == null || bariloche == null || iguazu == null
                || mendozaVuelo == null || mdq == null) {
            return; // alguien cambió o borró los datos de ejemplo: no se cargan las reservas de muestra
        }
        Sucursal centro = ven1.getSucursal(), belgrano = ven2.getSucursal(), cordoba = ven3.getSucursal();

        Cliente c5 = cliente("cliente5", "Lucas", "Romero", belgrano);
        Cliente c6 = cliente("cliente6", "Camila", "Herrera", cordoba);
        Cliente c7 = cliente("cliente7", "Federico", "Sosa", centro);
        Cliente c8 = cliente("cliente8", "Julieta", "Molina", belgrano);

        LocalDate hoy = LocalDate.now();
        // Alojados HOY en Patios de San Telmo: 4 + 3 + 3 = 10 personas -> quedan 15 de 25 plazas
        hotel(c5, ven2, patios, Regimen.MEDIA_PENSION, 4, hoy.minusDays(1), hoy.plusDays(3));
        hotel(c6, ven3, patios, Regimen.PENSION_COMPLETA, 3, hoy, hoy.plusDays(2));
        hotel(c7, ven1, patios, Regimen.MEDIA_PENSION, 3, hoy, hoy.plusDays(4));
        // Alojados HOY en el Llao Llao: 2 personas -> quedan 38 de 40
        hotel(c8, ven2, llao, Regimen.PENSION_COMPLETA, 2, hoy.minusDays(2), hoy.plusDays(5));
        // Reservas a futuro
        hotel(c1, ven1, cataratas, Regimen.MEDIA_PENSION, 2, hoy.plusDays(30), hoy.plusDays(34));
        hotel(c6, ven3, mendoza, Regimen.PENSION_COMPLETA, 2, hoy.plusDays(40), hoy.plusDays(43));

        vuelo(c5, ven2, mdq, ClaseVuelo.TURISTA);
        vuelo(c6, ven3, mendozaVuelo, ClaseVuelo.TURISTA);
        vuelo(c7, ven1, iguazu, ClaseVuelo.PRIMERA);
        vuelo(c8, ven2, bariloche, ClaseVuelo.TURISTA);
        vuelo(c1, ven1, iguazu, ClaseVuelo.TURISTA);
    }

    /** Busca un usuario por código; devuelve null si no existe o si ya no es de ese tipo (le cambiaron el rol). */
    private <U extends Usuario> U usuario(String codigo, Class<U> tipo) {
        return usuarioRepo.findByCodigoIgnoreCase(codigo).filter(tipo::isInstance).map(tipo::cast).orElse(null);
    }

    private Hotel hotel(String codigo) {
        return hotelRepo.findAll().stream().filter(h -> codigo.equals(h.getCodigo())).findFirst().orElse(null);
    }

    private Vuelo vuelo(String numero) {
        return vueloRepo.findAll().stream().filter(v -> numero.equals(v.getNumero())).findFirst().orElse(null);
    }

    private Vendedor vendedor(String codigo, String nombre, String apellidos, Sucursal s) {
        Vendedor v = new Vendedor();
        v.setSucursal(s);
        return usuarios.crear(v, codigo, "1234", nombre, apellidos, "Calle Falsa 123",
                codigo + "@columbiaviajes.com.ar", "011 6000-0000");
    }

    private Cliente cliente(String codigo, String nombre, String apellidos, Sucursal s) {
        Cliente c = new Cliente();
        c.setSucursal(s);
        return usuarios.crear(c, codigo, "1234", nombre, apellidos, "Av. Siempreviva 742",
                nombre.toLowerCase() + "@mail.com", "11 5000-0000");
    }

    private void vuelo(Cliente c, Vendedor v, Vuelo vuelo, ClaseVuelo clase) {
        ReservaForm f = new ReservaForm();
        f.setClienteId(c.getId());
        f.setVueloId(vuelo.getId());
        f.setClase(clase);
        reservas.guardarVuelo(f, v);
    }

    private void hotel(Cliente c, Vendedor v, Hotel h, Regimen r, LocalDate llegada, LocalDate partida) {
        hotel(c, v, h, r, 1, llegada, partida);
    }

    private void hotel(Cliente c, Vendedor v, Hotel h, Regimen r, int personas, LocalDate llegada, LocalDate partida) {
        ReservaForm f = new ReservaForm();
        f.setPersonas(personas);
        f.setClienteId(c.getId());
        f.setHotelId(h.getId());
        f.setRegimen(r);
        f.setFechaLlegada(llegada);
        f.setFechaPartida(partida);
        reservas.guardarHotel(f, v);
    }
}
