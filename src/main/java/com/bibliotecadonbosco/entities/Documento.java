package com.bibliotecadonbosco.entities;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidad que representa un documento de la biblioteca
 * Puede ser: LIBRO, REVISTA, TESIS, CD, OBRA, etc.
 */
public class Documento {
    private String idDocumento;
    private String titulo;
    private String autor;
    private String autoresSecundarios;
    private int añoPublicacion;
    private String editorial;
    private String isbn;
    private String tipoDocumento; // "LIBRO", "REVISTA", "TESIS", "CD", "OBRA"
    private String descripcion;
    private String clasificacion; // Código de clasificación Dewey o propio
    private String temas; // Palabras clave separadas por comas
    private String idioma;
    private int numeroPaginas;
    private String edicion;
    private String ubicacionFisica; // Estante, sección, etc.
    private int cantidadEjemplares;
    private int ejemplaresDisponibles;
    private List<Ejemplar> ejemplares; // Relación con los ejemplares físicos
    
    // Constructores
    public Documento() {
        this.ejemplares = new ArrayList<>();
        this.cantidadEjemplares = 0;
        this.ejemplaresDisponibles = 0;
    }
    
    public Documento(String idDocumento, String titulo, String autor, String tipoDocumento) {
        this();
        this.idDocumento = idDocumento;
        this.titulo = titulo;
        this.autor = autor;
        this.tipoDocumento = tipoDocumento.toUpperCase();
    }
    
    // Métodos de negocio
    public void agregarEjemplar(Ejemplar ejemplar) {
        this.ejemplares.add(ejemplar);
        this.cantidadEjemplares++;
        this.ejemplaresDisponibles++;
        ejemplar.setDocumento(this); // Establecer la relación bidireccional
    }
    
    public void removerEjemplar(Ejemplar ejemplar) {
        if (this.ejemplares.remove(ejemplar)) {
            this.cantidadEjemplares--;
            if ("DISPONIBLE".equals(ejemplar.getEstado())) {
                this.ejemplaresDisponibles--;
            }
        }
    }
    
    public void actualizarDisponibilidad() {
        this.ejemplaresDisponibles = (int) ejemplares.stream()
                .filter(e -> "DISPONIBLE".equals(e.getEstado()))
                .count();
    }
    
    public boolean tieneEjemplaresDisponibles() {
        return ejemplaresDisponibles > 0;
    }
    
    public String obtenerInformacionBasica() {
        return String.format("%s - %s (%d)", titulo, autor, añoPublicacion);
    }
    
    public boolean esLibro() {
        return "LIBRO".equals(tipoDocumento);
    }
    
    public boolean esRevista() {
        return "REVISTA".equals(tipoDocumento);
    }
    
    public boolean esTesis() {
        return "TESIS".equals(tipoDocumento);
    }
    
    public boolean esCD() {
        return "CD".equals(tipoDocumento);
    }
    
    // Getters y Setters
    public String getIdDocumento() {
        return idDocumento;
    }
    
    public void setIdDocumento(String idDocumento) {
        this.idDocumento = idDocumento;
    }
    
    public String getTitulo() {
        return titulo;
    }
    
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }
    
    public String getAutor() {
        return autor;
    }
    
    public void setAutor(String autor) {
        this.autor = autor;
    }
    
    public String getAutoresSecundarios() {
        return autoresSecundarios;
    }
    
    public void setAutoresSecundarios(String autoresSecundarios) {
        this.autoresSecundarios = autoresSecundarios;
    }
    
    public int getAñoPublicacion() {
        return añoPublicacion;
    }
    
    public void setAñoPublicacion(int añoPublicacion) {
        this.añoPublicacion = añoPublicacion;
    }
    
    public String getEditorial() {
        return editorial;
    }
    
    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }
    
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    
    public String getTipoDocumento() {
        return tipoDocumento;
    }
    
    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento.toUpperCase();
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getClasificacion() {
        return clasificacion;
    }
    
    public void setClasificacion(String clasificacion) {
        this.clasificacion = clasificacion;
    }
    
    public String getTemas() {
        return temas;
    }
    
    public void setTemas(String temas) {
        this.temas = temas;
    }
    
    public String getIdioma() {
        return idioma;
    }
    
    public void setIdioma(String idioma) {
        this.idioma = idioma;
    }
    
    public int getNumeroPaginas() {
        return numeroPaginas;
    }
    
    public void setNumeroPaginas(int numeroPaginas) {
        this.numeroPaginas = numeroPaginas;
    }
    
    public String getEdicion() {
        return edicion;
    }
    
    public void setEdicion(String edicion) {
        this.edicion = edicion;
    }
    
    public String getUbicacionFisica() {
        return ubicacionFisica;
    }
    
    public void setUbicacionFisica(String ubicacionFisica) {
        this.ubicacionFisica = ubicacionFisica;
    }
    
    public int getCantidadEjemplares() {
        return cantidadEjemplares;
    }
    
    public void setCantidadEjemplares(int cantidadEjemplares) {
        this.cantidadEjemplares = cantidadEjemplares;
    }
    
    public int getEjemplaresDisponibles() {
        return ejemplaresDisponibles;
    }
    
    public void setEjemplaresDisponibles(int ejemplaresDisponibles) {
        this.ejemplaresDisponibles = ejemplaresDisponibles;
    }
    
    public List<Ejemplar> getEjemplares() {
        return new ArrayList<>(ejemplares); // Devolver copia para evitar modificaciones externas
    }
    
    public void setEjemplares(List<Ejemplar> ejemplares) {
        this.ejemplares = new ArrayList<>(ejemplares);
        this.cantidadEjemplares = ejemplares.size();
        actualizarDisponibilidad();
    }
    
    @Override
    public String toString() {
        return String.format("Documento[%s] %s - %s (%s)", 
            idDocumento, titulo, autor, tipoDocumento);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Documento documento = (Documento) obj;
        return idDocumento.equals(documento.idDocumento);
    }
    
    @Override
    public int hashCode() {
        return idDocumento.hashCode();
    }
}