package com.datapars.libreria.model;

public class Empleado {
    private int idEmpleado;
    private String nombre;
    private int edad;
    private String rfc;
    private int idUsuario; 
    
    // Campos extra para la tabla (vienen del JOIN con la tabla usuario)
    private String rol;
    private String username;

    public Empleado() {}

    public int getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(int idEmpleado) { this.idEmpleado = idEmpleado; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }
    public String getRfc() { return rfc; }
    public void setRfc(String rfc) { this.rfc = rfc; }
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    
    // Getters y Setters extra
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}