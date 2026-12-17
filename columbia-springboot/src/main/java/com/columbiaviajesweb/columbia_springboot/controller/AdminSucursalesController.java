package com.columbiaviajesweb.columbia_springboot.controller;

import com.columbiaviajesweb.columbia_springboot.entity.Sucursal;
import com.columbiaviajesweb.columbia_springboot.service.SucursalService;
import com.columbiaviajesweb.columbia_springboot.service.ServicioBase;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Alta, baja y modificación de sucursales (solo administradores).
 * Hereda de CrudController.java las páginas de nuevo, editar, guardar y eliminar;
 * acá solo se completan los datos que cambian.
 */
@Controller
@RequestMapping("/admin/sucursales")
public class AdminSucursalesController extends CrudController<Sucursal> {

    private final SucursalService sucursalService;

    /**
     * QUÉ HACE: constructor; recibe el servicio de sucursales.
     * CÓMO FUNCIONA: Spring lo llama solo al arrancar y le pasa el servicio ya creado.
     * LLAMA A: ninguna función.
     */
    public AdminSucursalesController(SucursalService sucursalService) { this.sucursalService = sucursalService; }

    /**
     * QUÉ HACE: le dice a CrudController qué servicio usar para buscar, guardar y eliminar.
     * CÓMO FUNCIONA: devuelve el SucursalService.
     * LLAMA A: ninguna función.
     */
    @Override protected ServicioBase<Sucursal> servicio() { return sucursalService; }

    /**
     * QUÉ HACE: crea una sucursal vacía para el formulario de alta.
     * CÓMO FUNCIONA: hace new Sucursal().
     * LLAMA A:
     *   - Sucursal()  (constructor de Sucursal.java)
     */
    @Override protected Sucursal nueva() { return new Sucursal(); }

    /**
     * QUÉ HACE: avisa que "Sucursal" es femenino, para que los mensajes digan "Nueva" y "guardada".
     * CÓMO FUNCIONA: pisa el false de CrudController y devuelve true.
     * LLAMA A: ninguna función.
     */
    @Override protected boolean femenino() { return true; }

    /**
     * QUÉ HACE: devuelve "Sucursal" para armar títulos y mensajes ("Sucursal guardada correctamente").
     * CÓMO FUNCIONA: devuelve un texto fijo.
     * LLAMA A: ninguna función.
     */
    @Override protected String nombre() { return "Sucursal"; }

    /**
     * QUÉ HACE: indica qué página HTML es el formulario (templates/admin/sucursal-form.html).
     * CÓMO FUNCIONA: devuelve el nombre de la plantilla.
     * LLAMA A: ninguna función.
     */
    @Override protected String vistaFormulario() { return "admin/sucursal-form"; }

    /**
     * QUÉ HACE: indica a qué página volver después de guardar o eliminar (el listado del catálogo).
     * CÓMO FUNCIONA: devuelve la ruta.
     * LLAMA A: ninguna función.
     */
    @Override protected String urlListado() { return "/sucursales"; }
}
