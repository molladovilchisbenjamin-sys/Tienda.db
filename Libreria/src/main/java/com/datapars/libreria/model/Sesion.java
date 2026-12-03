package com.datapars.libreria.model;

public class Sesion {
    private static Usuario usuarioActual;
    private static Empleado empleadoActual;

    public static void iniciarSesion(Usuario u, Empleado e) {
        usuarioActual = u;
        empleadoActual = e;
    }

    public static Usuario getUsuarioActual() { return usuarioActual; }
    public static Empleado getEmpleadoActual() { return empleadoActual; }

    public static void cerrarSesion() {
        usuarioActual = null;
        empleadoActual = null;
    }
}