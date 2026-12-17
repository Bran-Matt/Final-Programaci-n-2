package com.columbiaviajesweb.columbia_springboot.service;

import com.columbiaviajesweb.columbia_springboot.dto.RankingVendedor;
import com.columbiaviajesweb.columbia_springboot.dto.UsuarioForm;
import com.columbiaviajesweb.columbia_springboot.entity.*;
import com.columbiaviajesweb.columbia_springboot.exception.ReglaNegocioException;
import com.columbiaviajesweb.columbia_springboot.repository.ClienteRepository;
import com.columbiaviajesweb.columbia_springboot.repository.ReservaRepository;
import com.columbiaviajesweb.columbia_springboot.repository.UsuarioRepository;
import com.columbiaviajesweb.columbia_springboot.repository.VendedorRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Alta, baja, modificación y autenticación de usuarios de todos los roles.
 * Hereda listar, buscar, guardar, eliminar y contar de ServicioBase.java.
 */
@Service
@Transactional
public class UsuarioService extends ServicioBase<Usuario> {

    private final UsuarioRepository repo;
    private final ClienteRepository clienteRepo;
    private final VendedorRepository vendedorRepo;
    private final SucursalService sucursalService;
    private final ReservaRepository reservaRepo;
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    /**
     * QUÉ HACE: constructor; recibe los repositorios y el servicio de sucursales que necesita.
     * CÓMO FUNCIONA: Spring lo llama solo al arrancar y le pasa cada objeto ya creado.
     *                (El encoder BCrypt para las claves se crea arriba, en el atributo.)
     * LLAMA A: ninguna función.
     */
    public UsuarioService(UsuarioRepository repo, ClienteRepository clienteRepo,
                          VendedorRepository vendedorRepo, SucursalService sucursalService,
                          ReservaRepository reservaRepo) {
        this.repo = repo;
        this.reservaRepo = reservaRepo;
        this.clienteRepo = clienteRepo;
        this.vendedorRepo = vendedorRepo;
        this.sucursalService = sucursalService;
    }

    /**
     * QUÉ HACE: le dice a ServicioBase qué repositorio usar.
     * CÓMO FUNCIONA: devuelve el UsuarioRepository.
     * LLAMA A: ninguna función.
     */
    @Override protected JpaRepository<Usuario, Long> repositorio() { return repo; }

    /**
     * QUÉ HACE: devuelve "el usuario" para los mensajes de error de ServicioBase.
     * CÓMO FUNCIONA: devuelve un texto fijo.
     * LLAMA A: ninguna función.
     */
    @Override protected String nombreEntidad() { return "el usuario"; }

    /**
     * QUÉ HACE: devuelve todos los usuarios ordenados: primero por rol (dueño, administrador,
     *           vendedor, cliente) y dentro de cada rol por apellido.
     * CÓMO FUNCIONA: trae todos, los copia a una lista nueva y la ordena. ordinal() es la
     *                posición del rol en el enum (CLIENTE=0 ... DUENIO=3); reversed() lo da vuelta.
     * LLAMA A:
     *   - findAll()       (UsuarioRepository.java, viene de JpaRepository de Spring Data)
     *   - getRol()        (Cliente.java / Vendedor.java / Administrador.java / Duenio.java)
     *   - ordinal()       (de Java, posición del valor en el enum Rol.java)
     *   - getApellidos()  (Usuario.java, lo genera Lombok)
     *   - sort(...), Comparator.comparing(...)  (de Java, para ordenar)
     */
    @Override
    public List<Usuario> listar() {
        List<Usuario> todos = new ArrayList<>(repo.findAll());
        todos.sort(Comparator.comparing((Usuario u) -> u.getRol().ordinal()).reversed()
                .thenComparing(Usuario::getApellidos));
        return todos;
    }

    /**
     * Devuelve el usuario si el código y la clave son correctos.
     *
     * QUÉ HACE: revisa el login. Si código y clave están bien, devuelve el usuario;
     *           si no, devuelve un Optional vacío.
     * CÓMO FUNCIONA: busca el usuario por código (sacando espacios de los costados). Si lo encuentra,
     *                compara la clave escrita con el hash BCrypt guardado en la base.
     * LLAMA A:
     *   - trim()                       (de Java, saca espacios)
     *   - findByCodigoIgnoreCase(...)  (UsuarioRepository.java)
     *   - matches(...)                 (de Spring Security, compara clave con el hash BCrypt)
     *   - getClave()                   (Usuario.java, lo genera Lombok)
     */
    @Transactional(readOnly = true)
    public Optional<Usuario> autenticar(String codigo, String clave) {
        return repo.findByCodigoIgnoreCase(codigo.trim())
                .filter(u -> encoder.matches(clave, u.getClave()));
    }

    /**
     * QUÉ HACE: devuelve todos los clientes ordenados por apellido y nombre.
     * CÓMO FUNCIONA: se lo pide al repositorio de clientes.
     * LLAMA A:
     *   - findAllByOrderByApellidosAscNombreAsc()  (ClienteRepository.java)
     */
    public List<Cliente> listarClientes() { return clienteRepo.findAllByOrderByApellidosAscNombreAsc(); }

    /**
     * QUÉ HACE: devuelve todos los vendedores ordenados por apellido y nombre.
     * CÓMO FUNCIONA: se lo pide al repositorio de vendedores.
     * LLAMA A:
     *   - findAllByOrderByApellidosAscNombreAsc()  (VendedorRepository.java)
     */
    public List<Vendedor> listarVendedores() { return vendedorRepo.findAllByOrderByApellidosAscNombreAsc(); }

    /**
     * QUÉ HACE: busca un cliente por id; si no existe (o no es cliente) lanza error.
     * CÓMO FUNCIONA: lo busca en la tabla de clientes.
     * LLAMA A:
     *   - findById(...)              (ClienteRepository.java, viene de JpaRepository de Spring Data)
     *   - ReglaNegocioException(...) (ReglaNegocioException.java)
     */
    public Cliente buscarCliente(Long id) {
        return clienteRepo.findById(id).orElseThrow(() -> new ReglaNegocioException("No se encontró el cliente"));
    }

    /**
     * QUÉ HACE: busca un vendedor por id; si no existe (o no es vendedor) lanza error.
     * CÓMO FUNCIONA: lo busca en la tabla de vendedores.
     * LLAMA A:
     *   - findById(...)              (VendedorRepository.java, viene de JpaRepository de Spring Data)
     *   - ReglaNegocioException(...) (ReglaNegocioException.java)
     */
    public Vendedor buscarVendedor(Long id) {
        return vendedorRepo.findById(id).orElseThrow(() -> new ReglaNegocioException("No se encontró el vendedor"));
    }

    /**
     * Crea o actualiza un usuario a partir del formulario.
     * Usa la fábrica del rol para instanciar la subclase correcta.
     *
     * QUÉ HACE: guarda un usuario sin saber quién lo está editando.
     * CÓMO FUNCIONA: llama a la otra versión de guardar() pasándole null como usuario actual
     *                (sobrecarga). Lo usa la gestión de clientes del vendedor.
     * LLAMA A:
     *   - guardar(form, null)  (este archivo, la versión de abajo)
     */
    public Usuario guardar(UsuarioForm form) {
        return guardar(form, null);
    }

    /**
     * Igual que {@link #guardar(UsuarioForm)}, pero sabiendo quién edita.
     * Si el rol cambió, el usuario pasa a ser de otra subclase (ver {@link #cambiarRol}).
     *
     * QUÉ HACE: crea un usuario nuevo o modifica uno existente con los datos del formulario.
     * CÓMO FUNCIONA:
     *   1) Si ya hay otro usuario con ese código, lanza error.
     *   2) Si es nuevo: exige clave y crea el objeto del tipo correcto con la fábrica del rol.
     *      Si ya existía: lo busca y, si le cambiaron el rol, llama a cambiarRol().
     *   3) Copia nombre, apellidos, dirección, e-mail y teléfono.
     *   4) Si se escribió una clave, la guarda encriptada con BCrypt (si no, deja la anterior).
     *   5) Si es cliente o vendedor, le asigna la sucursal elegida.
     *   6) Lo guarda en la base.
     * LLAMA A:
     *   - existsByCodigoIgnoreCaseAndIdNot(...)  (UsuarioRepository.java)
     *   - idONinguno(...)                        (ServicioBase.java)
     *   - getId(), getCodigo(), getClave(), getRol(), getNombre(), ... (UsuarioForm.java, Lombok)
     *   - crearUsuario()                         (Rol.java, fábrica)
     *   - buscar(...)                            (ServicioBase.java)
     *   - getRol()                               (Cliente.java / Vendedor.java / Administrador.java / Duenio.java)
     *   - cambiarRol(...)                        (este archivo)
     *   - setCodigo(), setNombre(), setApellidos(), setDireccion(), setEmail(), setTelefono(), setClave()
     *                                            (Usuario.java, los genera Lombok)
     *   - encode(...)                            (de Spring Security, encripta la clave con BCrypt)
     *   - buscar(...)                            (SucursalService.java, heredado de ServicioBase.java)
     *   - setSucursal(...)                       (Cliente.java / Vendedor.java, los genera Lombok)
     *   - save(...)                              (UsuarioRepository.java, viene de JpaRepository)
     *   - ReglaNegocioException(...)             (ReglaNegocioException.java)
     */
    public Usuario guardar(UsuarioForm form, Usuario actual) {
        if (repo.existsByCodigoIgnoreCaseAndIdNot(form.getCodigo().trim(), idONinguno(form.getId()))) {
            throw new ReglaNegocioException("Ya existe un usuario con el código " + form.getCodigo());
        }
        Usuario u;
        if (form.getId() == null) {
            if (form.getClave() == null || form.getClave().isBlank()) {
                throw new ReglaNegocioException("La clave es obligatoria para un usuario nuevo");
            }
            u = form.getRol().crearUsuario();
        } else {
            u = buscar(form.getId());
            if (u.getRol() != form.getRol()) {
                u = cambiarRol(u, form.getRol(), actual);
            }
        }
        u.setCodigo(form.getCodigo().trim());
        u.setNombre(form.getNombre().trim());
        u.setApellidos(form.getApellidos().trim());
        u.setDireccion(form.getDireccion());
        u.setEmail(form.getEmail());
        u.setTelefono(form.getTelefono());
        if (form.getClave() != null && !form.getClave().isBlank()) {
            u.setClave(encoder.encode(form.getClave()));
        }
        Sucursal sucursal = form.getSucursalId() == null ? null : sucursalService.buscar(form.getSucursalId());
        if (u instanceof Cliente c) c.setSucursal(sucursal);
        if (u instanceof Vendedor v) v.setSucursal(sucursal);
        return repo.save(u);
    }

    /**
     * Cambia el rol de un usuario. Como cada rol es una subclase distinta (herencia JOINED),
     * no alcanza con cambiar un campo: se crea un usuario del nuevo tipo con los mismos datos
     * y se borra el anterior. A un cliente con reservas no se lo puede cambiar (los viajes son suyos);
     * si un vendedor tenía ventas, las reservas siguen existiendo pero quedan sin vendedor.
     *
     * QUÉ HACE: reemplaza al usuario por uno nuevo del otro rol (conservando la clave).
     * CÓMO FUNCIONA:
     *   1) Nadie puede cambiarse su propio rol -> error.
     *   2) Un cliente con reservas no se puede cambiar -> error.
     *   3) Si es un vendedor con ventas, esas reservas quedan sin vendedor y se lo vuelve a leer.
     *   4) Crea el usuario vacío del nuevo rol, le copia la clave, borra el viejo y hace flush()
     *      para liberar el código. Devuelve el nuevo (guardar() le completa el resto de los datos).
     * LLAMA A:
     *   - getId()                    (Usuario.java, lo genera Lombok)
     *   - getReservas()              (Cliente.java / Vendedor.java, los genera Lombok)
     *   - quitarVendedor(...)        (ReservaRepository.java)
     *   - buscar(...)                (ServicioBase.java)
     *   - crearUsuario()             (Rol.java, fábrica)
     *   - getClave(), setClave()     (Usuario.java, los genera Lombok)
     *   - delete(...), flush()       (UsuarioRepository.java, vienen de JpaRepository)
     *   - ReglaNegocioException(...) (ReglaNegocioException.java)
     */
    private Usuario cambiarRol(Usuario anterior, Rol nuevoRol, Usuario actual) {
        if (actual != null && anterior.getId().equals(actual.getId())) {
            throw new ReglaNegocioException("No podés cambiar tu propio rol");
        }
        if (anterior instanceof Cliente c && !c.getReservas().isEmpty()) {
            throw new ReglaNegocioException("No se puede cambiar el rol: el cliente tiene "
                    + c.getReservas().size() + " reserva(s). Eliminalas primero.");
        }
        if (anterior instanceof Vendedor v && !v.getReservas().isEmpty()) {
            reservaRepo.quitarVendedor(v);
            anterior = buscar(v.getId()); // se vuelve a leer: la actualización limpió la sesión de JPA
        }
        Usuario nuevo = nuevoRol.crearUsuario();
        nuevo.setClave(anterior.getClave()); // conserva la clave si no se escribe una nueva
        repo.delete(anterior);
        repo.flush(); // libera el código antes de insertar el nuevo usuario
        return nuevo;
    }

    /**
     * Crea un usuario directamente (lo usa la carga inicial de datos).
     *
     * QUÉ HACE: completa los datos de un usuario ya creado (Cliente, Vendedor, etc.) y lo guarda.
     * CÓMO FUNCIONA: es genérico (<U extends Usuario>): recibe cualquier tipo de usuario y devuelve
     *                el mismo tipo. Setea cada dato, encripta la clave y lo guarda.
     * LLAMA A:
     *   - setCodigo(), setClave(), setNombre(), setApellidos(), setDireccion(), setEmail(), setTelefono()
     *                    (Usuario.java, los genera Lombok)
     *   - encode(...)    (de Spring Security, encripta la clave con BCrypt)
     *   - save(...)      (UsuarioRepository.java, viene de JpaRepository)
     */
    public <U extends Usuario> U crear(U u, String codigo, String clave, String nombre, String apellidos,
                                       String direccion, String email, String telefono) {
        u.setCodigo(codigo);
        u.setClave(encoder.encode(clave));
        u.setNombre(nombre);
        u.setApellidos(apellidos);
        u.setDireccion(direccion);
        u.setEmail(email);
        u.setTelefono(telefono);
        return repo.save(u);
    }

    /**
     * Elimina un usuario, impidiendo que alguien se borre a sí mismo.
     *
     * QUÉ HACE: borra un usuario, salvo que sea el mismo que está logueado.
     * CÓMO FUNCIONA: compara el id a borrar con el del usuario actual; si son iguales lanza error.
     *                Si no, usa el eliminar() heredado.
     * LLAMA A:
     *   - getId()                    (Usuario.java, lo genera Lombok)
     *   - eliminar(id)               (ServicioBase.java)
     *   - ReglaNegocioException(...) (ReglaNegocioException.java)
     */
    public void eliminar(Long id, Usuario actual) {
        if (id.equals(actual.getId())) {
            throw new ReglaNegocioException("No podés eliminar tu propio usuario");
        }
        eliminar(id);
    }

    /**
     * Listado de vendedores ordenado de mayor a menor facturación.
     *
     * QUÉ HACE: arma el ranking de vendedores para el dueño.
     * CÓMO FUNCIONA: trae todos los vendedores y los ordena de mayor a menor por lo facturado.
     *                Toma lo que facturó el primero como el 100%. Recorre la lista y por cada
     *                vendedor crea una fila con: puesto, vendedor, facturado, cantidad de reservas
     *                y porcentaje respecto del primero (para dibujar la barra).
     * LLAMA A:
     *   - findAll()                (VendedorRepository.java, viene de JpaRepository)
     *   - getTotalFacturado()      (Vendedor.java)
     *   - getCantidadReservas()    (Vendedor.java)
     *   - RankingVendedor(...)     (constructor del record RankingVendedor.java)
     *   - sort(...), Comparator.comparingDouble(...)  (de Java, para ordenar)
     */
    @Transactional(readOnly = true)
    public List<RankingVendedor> rankingVendedores() {
        List<Vendedor> vendedores = new ArrayList<>(vendedorRepo.findAll());
        vendedores.sort(Comparator.comparingDouble(Vendedor::getTotalFacturado).reversed());
        double maximo = vendedores.isEmpty() ? 0 : vendedores.get(0).getTotalFacturado();
        List<RankingVendedor> ranking = new ArrayList<>();
        for (int i = 0; i < vendedores.size(); i++) {
            Vendedor v = vendedores.get(i);
            double pct = maximo == 0 ? 0 : v.getTotalFacturado() * 100 / maximo;
            ranking.add(new RankingVendedor(i + 1, v, v.getTotalFacturado(), v.getCantidadReservas(), pct));
        }
        return ranking;
    }
}
