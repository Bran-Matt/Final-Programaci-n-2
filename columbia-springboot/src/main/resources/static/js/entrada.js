/* Pantalla de ingreso: animación de entrada (GSAP) y detalles del formulario. */
/*
 * QUÉ HACE: función principal de la pantalla de ingreso (index.html). Maneja el reloj del
 *           tablero, la animación de entrada, los errores, el botón del ojo, los usuarios
 *           de prueba y el envío del formulario.
 * CÓMO FUNCIONA: se ejecuta sola apenas se carga el archivo, (function(){...})(). Primero
 *                busca en la página los elementos que va a usar (formulario, campos, botones).
 * LLAMA A:
 *   - document.querySelector / getElementById  (del navegador, buscan elementos de la página)
 *   - tic(), mostrarError(), limpiarError()     (este archivo)
 *   - gsap.timeline(...), gsap.matchMedia(), gsap.set(...), gsap.fromTo(...)  (de la librería GSAP)
 *   - setInterval / setTimeout                  (del navegador, ejecutan algo cada tanto / más tarde)
 */
(function () {
    var form = document.querySelector('.cv-pasaje');
    var codigo = document.getElementById('codigo');
    var clave = document.getElementById('clave');
    var grupo = document.getElementById('campos');
    var boton = document.getElementById('embarcar');
    var ojo = document.getElementById('ver-clave');
    var demos = document.querySelectorAll('.cv-demo button');
    var reducido = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    /* Reloj del tablero */
    var reloj = document.getElementById('reloj');
    /*
     * QUÉ HACE: actualiza la hora del reloj del tablero (formato HH:MM).
     * CÓMO FUNCIONA: toma la hora actual, le agrega un 0 adelante si hace falta y la escribe.
     *                Se llama una vez al cargar y después cada 15 segundos con setInterval.
     * LLAMA A:
     *   - new Date(), getHours(), getMinutes()  (de JavaScript)
     *   - padStart(...)                         (de JavaScript, rellena con ceros)
     */
    function tic() {
        var d = new Date();
        reloj.textContent = String(d.getHours()).padStart(2, '0') + ':' + String(d.getMinutes()).padStart(2, '0');
    }
    tic();
    setInterval(tic, 15000);

    /* Entrada: un solo momento coreografiado, sólo al cargar la página */
    /*
     * Animación de entrada con GSAP. mm.add(...) recibe funciones que se ejecutan según la preferencia
     * de movimiento: con movimiento normal se anima todo en orden (timeline) y el avión recorre la ruta;
     * con movimiento reducido solo se ubica el avión en su lugar, sin animar.
     */
    if (window.gsap) {
        if (window.MotionPathPlugin) gsap.registerPlugin(MotionPathPlugin);
        var mm = gsap.matchMedia();

        mm.add('(prefers-reduced-motion: no-preference)', function () {
            var tl = gsap.timeline({ defaults: { ease: 'expo.out', duration: 0.9 } });

            tl.from('.cv-terminal-marca', { autoAlpha: 0, y: -8, duration: 0.6 })
              .from('.cv-titular .cv-linea, .cv-bajada', {
                  autoAlpha: 0, y: 18, filter: 'blur(6px)', stagger: 0.09, clearProps: 'filter'
              }, '<0.1')
              .from('.cv-pasaje', { autoAlpha: 0, y: 24, scale: 0.98, duration: 1, clearProps: 'transform' }, '<0.15')
              .from('.cv-pasaje-cuerpo > *, .cv-talon', { autoAlpha: 0, y: 10, stagger: 0.05, duration: 0.7 }, '<0.2')
              .from('.cv-ruta-punteado', { autoAlpha: 0, duration: 0.6 }, '<')
              .from('.cv-ruta-punto, .cv-ruta-codigo', { autoAlpha: 0, scale: 0.4, transformOrigin: '50% 50%', stagger: 0.08, duration: 0.5 }, '<')
              .from('.cv-tablero', { autoAlpha: 0, y: 16 }, '<0.1')
              .from('.cv-tablero-fila', {
                  autoAlpha: 0, rotationX: -80, transformPerspective: 600, stagger: 0.07, duration: 0.6, ease: 'back.out(1.6)'
              }, '<0.2');

            if (window.MotionPathPlugin) {
                // El avión despega de Buenos Aires y llega al destino del próximo vuelo
                tl.fromTo('.cv-avion', { autoAlpha: 0 }, {
                    autoAlpha: 1, duration: 2.6, ease: 'power2.inOut',
                    motionPath: { path: '#cv-ruta-camino', align: '#cv-ruta-camino', alignOrigin: [0.5, 0.5], autoRotate: 90, end: 0.86 }
                }, 0.5);
            }
        });

        mm.add('(prefers-reduced-motion: reduce)', function () {
            if (window.MotionPathPlugin) {
                gsap.set('.cv-avion', { motionPath: { path: '#cv-ruta-camino', align: '#cv-ruta-camino', alignOrigin: [0.5, 0.5], autoRotate: 90, end: 0.86 } });
            }
        });
    }

    /* Error: sacudida + mensaje, que se va solo al escribir */
    /*
     * QUÉ HACE: muestra el error del login y sacude los campos.
     * CÓMO FUNCIONA: si recibe un texto lo pone en el mensaje. Agrega la clase "is-error" (rojo)
     *                y reinicia la clase "is-shaking" (la sacudida); leer offsetWidth obliga
     *                al navegador a reiniciar la animación. A los 320 ms saca la sacudida.
     * LLAMA A:
     *   - document.querySelector(...)        (del navegador)
     *   - classList.add / classList.remove   (del navegador, ponen y sacan clases CSS)
     *   - setTimeout(...)                    (del navegador)
     */
    function mostrarError(texto) {
        if (texto) document.querySelector('#error span').textContent = texto;
        grupo.classList.add('is-error');
        grupo.classList.remove('is-shaking');
        void grupo.offsetWidth;
        grupo.classList.add('is-shaking');
        setTimeout(function () { grupo.classList.remove('is-shaking'); }, 320);
    }
    /*
     * QUÉ HACE: saca el estado de error (lo rojo) de los campos.
     * CÓMO FUNCIONA: quita la clase "is-error". Se ejecuta cada vez que se escribe en código o clave.
     * LLAMA A:
     *   - classList.remove(...)  (del navegador)
     */
    function limpiarError() { grupo.classList.remove('is-error'); }
    codigo.addEventListener('input', limpiarError);
    clave.addEventListener('input', limpiarError);

    if (form.dataset.error === 'true') {
        // Error que vino del servidor: espera a que termine la entrada
        setTimeout(function () { mostrarError(); clave.focus(); }, reducido ? 0 : 900);
    } else if (!codigo.value) {
        codigo.focus({ preventScroll: true });
    }

    /* Mostrar u ocultar la clave */
    /*
     * Botón del ojo. QUÉ HACE: al hacer clic muestra u oculta la clave.
     * CÓMO FUNCIONA: cambia el tipo del campo entre "password" y "text" y actualiza los textos
     *                de accesibilidad (aria-pressed, aria-label).
     * LLAMA A: setAttribute(...) (del navegador)
     */
    ojo.addEventListener('click', function () {
        var visible = clave.type === 'password';
        clave.type = visible ? 'text' : 'password';
        ojo.setAttribute('aria-pressed', String(visible));
        ojo.setAttribute('aria-label', visible ? 'Ocultar clave' : 'Mostrar clave');
    });

    /* Usuarios de prueba: completa los campos */
    /*
     * Botones de usuarios de prueba. QUÉ HACE: al hacer clic en uno, completa código y clave (1234).
     * CÓMO FUNCIONA: marca ese botón como apretado, limpia el error, llena los campos,
     *                los anima un poquito con GSAP y pone el foco en el botón de ingresar.
     * LLAMA A: limpiarError() (este archivo), gsap.fromTo(...) (de GSAP), focus(...) (del navegador)
     */
    demos.forEach(function (b) {
        b.addEventListener('click', function () {
            demos.forEach(function (o) { o.setAttribute('aria-pressed', 'false'); });
            b.setAttribute('aria-pressed', 'true');
            limpiarError();
            codigo.value = b.dataset.codigo;
            clave.value = '1234';
            if (window.gsap && !reducido) {
                gsap.fromTo([codigo, clave], { autoAlpha: 0.2, x: -6 }, { autoAlpha: 1, x: 0, duration: 0.35, ease: 'expo.out', stagger: 0.05 });
            }
            boton.focus({ preventScroll: true });
        });
    });

    /* Enviar: valida y muestra estado de carga */
    /*
     * Envío del formulario. QUÉ HACE: antes de mandar el login al servidor, revisa que no esté vacío.
     * CÓMO FUNCIONA: si falta el código o la clave, cancela el envío (preventDefault), muestra
     *                el error y pone el foco en el campo vacío. Si está todo, pone el botón en
     *                "cargando" y deja que el formulario viaje a POST /login (AuthController.java).
     * LLAMA A: mostrarError(...) (este archivo), preventDefault() y focus() (del navegador)
     */
    form.addEventListener('submit', function (e) {
        if (!codigo.value.trim() || !clave.value) {
            e.preventDefault();
            mostrarError('Completá el código y la clave.');
            (codigo.value.trim() ? clave : codigo).focus();
            return;
        }
        boton.classList.add('is-cargando');
        boton.setAttribute('aria-busy', 'true');
    });

    /* Si el navegador vuelve atrás con la página en caché, quitar el estado de carga */
    /*
     * QUÉ HACE: si se vuelve atrás con el navegador, saca el estado "cargando" del botón.
     * CÓMO FUNCIONA: el evento "pageshow" se dispara también cuando la página sale del caché.
     * LLAMA A: classList.remove(...) y removeAttribute(...) (del navegador)
     */
    window.addEventListener('pageshow', function () {
        boton.classList.remove('is-cargando');
        boton.removeAttribute('aria-busy');
    });
})();
