package com.bibliotecadonbosco.entities;

import java.time.LocalDate;


public class Ejemplar {
    private String idEjemplar;
    private Documento documento; // Referencia al documento padre
    private String codigoEjemplar; // Código único del ejemplar
    private String estado; // "DISPONIBLE", "PRESTADO", "DANADO", "PERDIDO", "EN_REPARACION"
    private String ubicacionEspecifica; // Ubicación exacta en la biblioteca
    private String notas; // Notas adicionales sobre el ejemplar
    private LocalDate fechaAdquisicion;
    
    // Constructores
    public Ejemplar() {
        this.estado = "DISPONIBLE";
        this.fechaAdquisicion = LocalDate.now();
    }
    
    public Ejemplar(String idEjemplar, String codigoEjemplar, Documento documento) {
        this();
        this.idEjemplar = idEjemplar;
        this.codigoEjemplar = codigoEjemplar;
        this.documento = documento;
    }
    
    // Métodos de negocio
    public boolean estaDisponible() {
        return "DISPONIBLE".equals(estado);
    }
    
    public boolean estaPrestado() {
        return "PRESTADO".equals(estado);
    }
    
    public boolean estaDanado() {
        return "DANADO".equals(estado);
    }
    
    public void prestar() {
        if (estaDisponible()) {
            this.estado = "PRESTADO";
        } else {
            throw new IllegalStateException("No se puede prestar un ejemplar no disponible. Estado: " + estado);
        }
    }
    
    public void devolver() {
        if (estaPrestado()) {
            this.estado = "DISPONIBLE";
        } else {
            throw new IllegalStateException("No se puede devolver un ejemplar que no está prestado. Estado: " + estado);
        }
    }
    
    public void marcarComoDanado() {
        this.estado = "DANADO";
    }
    
    public void marcarComoPerdido() {
        this.estado = "PERDIDO";
    }
    
    public void reparar() {
        if (estaDanado() || "EN_REPARACION".equals(estado)) {
            this.estado = "DISPONIBLE";
        }
    }
    
    // Getters y Setters
    public String getIdEjemplar() {
        return idEjemplar;
    }
    
    public void setIdEjemplar(String idEjemplar) {
        this.idEjemplar = idEjemplar;
    }
    
    public Documento getDocumento() {
        return documento;
    }
    
    public void setDocumento(Documento documento) {
        this.documento = documento;
    }
    
    public String getCodigoEjemplar() {
        return codigoEjemplar;
    }
    
    public void setCodigoEjemplar(String codigoEjemplar) {
        this.codigoEjemplar = codigoEjemplar;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public String getUbicacionEspecifica() {
        return ubicacionEspecifica;
    }
    
    public void setUbicacionEspecifica(String ubicacionEspecifica) {
        this.ubicacionEspecifica = ubicacionEspecifica;
    }
    
    public String getNotas() {
        return notas;
    }
    
    public void setNotas(String notas) {
        this.notas = notas;
    }
    
    public LocalDate getFechaAdquisicion() {
        return fechaAdquisicion;
    }
    
    public void setFechaAdquisicion(LocalDate fechaAdquisicion) {
        this.fechaAdquisicion = fechaAdquisicion;
    }
    
    @Override
    public String toString() {
        return String.format("Ejemplar[%s] %s - %s", 
            idEjemplar, codigoEjemplar, estado);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Ejemplar ejemplar = (Ejemplar) obj;
        return idEjemplar.equals(ejemplar.idEjemplar);
    }
    
    @Override
    public int hashCode() {
        return idEjemplar.hashCode();
    }
}