package com.datapars.libreria.model;

public class Producto {
    private int idProducto;
    private String tipo;
    private String titulo;
    private String autor;
    private String genero;
    private double precio;
    private int existencias; // NUEVO CAMPO

    public Producto() {}

    // Getters y Setters
    public int getIdProducto() { return idProducto; }
    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
    public int getExistencias() { return existencias; }
    public void setExistencias(int existencias) { this.existencias = existencias; }
    
        @Override
    public String toString() {
        return titulo + " ($" + String.format("%.2f", precio) + ") - Stock: " + existencias;
    }
}