package com.bibliotecadonbosco.entities;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Entidad que representa un préstamo de un ejemplar a un usuario
 * Gestiona el ciclo completo de préstamo, devolución y moras
 */
public class Prestamo {
    private int idPrestamo;
    private Ejemplar ejemplar;
    private Usuario usuario;
    private LocalDate fechaPrestamo;
    private LocalDate fechaDevolucionPrevista;
    private LocalDate fechaDevolucionReal;
    private String estado; // "ACTIVO", "DEVUELTO", "VENCIDO", "CON_MORA"
    private double moraAcumulada;
    private String observaciones;
    private LocalDate fechaRenovacion;
    private int numeroRenovaciones;
    
    // Constantes para estados
    public static final String ACTIVO = "ACTIVO";
    public static final String DEVUELTO = "DEVUELTO";
    public static final String VENCIDO = "VENCIDO";
    public static final String CON_MORA = "CON_MORA";
    
    // Constructores
    public Prestamo() {
        this.fechaPrestamo = LocalDate.now();
        this.estado = ACTIVO;
        this.moraAcumulada = 0.0;
        this.numeroRenovaciones = 0;
    }
    
    public Prestamo(Ejemplar ejemplar, Usuario usuario) {
        this();
        this.ejemplar = ejemplar;
        this.usuario = usuario;
        this.fechaDevolucionPrevista = calcularFechaDevolucionPrevista();
        
        // Prestar el ejemplar automáticamente
        if (ejemplar != null) {
            ejemplar.prestar();
        }
    }
    
    // Métodos de negocio
    private LocalDate calcularFechaDevolucionPrevista() {
        if (usuario == null) {
            return fechaPrestamo.plusDays(7); // Default 7 días
        }
        
        int diasPrestamo = usuario.obtenerDiasPrestamo();
        return fechaPrestamo.plusDays(diasPrestamo);
    }
    
    public boolean estaActivo() {
        return ACTIVO.equals(estado);
    }
    
    public boolean estaDevuelto() {
        return DEVUELTO.equals(estado);
    }
    
    public boolean estaVencido() {
        return VENCIDO.equals(estado) || 
               (ACTIVO.equals(estado) && LocalDate.now().isAfter(fechaDevolucionPrevista));
    }
    
    public boolean tieneMora() {
        return CON_MORA.equals(estado) || moraAcumulada > 0;
    }
    
    public long calcularDiasVencido() {
        if (!estaVencido()) {
            return 0;
        }
        
        LocalDate fechaComparacion = estaDevuelto() ? fechaDevolucionReal : LocalDate.now();
        return ChronoUnit.DAYS.between(fechaDevolucionPrevista, fechaComparacion);
    }
    
    public boolean puedeRenovar() {
        return estaActivo() && 
               !estaVencido() && 
               numeroRenovaciones < obtenerMaximoRenovaciones() &&
               !usuario.tieneMora();
    }
    
    public void renovar() {
        if (!puedeRenovar()) {
            throw new IllegalStateException("No se puede renovar el préstamo");
        }
        
        this.fechaRenovacion = LocalDate.now();
        this.numeroRenovaciones++;
        this.fechaDevolucionPrevista = fechaDevolucionPrevista.plusDays(
            usuario.obtenerDiasPrestamo()
        );
    }
    
    private int obtenerMaximoRenovaciones() {
        return usuario.esProfesor() ? 2 : 1;
    }
    
    public void devolver() {
        if (estaDevuelto()) {
            throw new IllegalStateException("El préstamo ya fue devuelto");
        }
        
        this.fechaDevolucionReal = LocalDate.now();
        this.estado = DEVUELTO;
        
        if (ejemplar != null) {
            ejemplar.devolver();
        }
        
        // Calcular mora si hay retraso
        if (fechaDevolucionReal.isAfter(fechaDevolucionPrevista)) {
            this.estado = CON_MORA;
            calcularMora();
        }
    }
    
    public void calcularMora() {
        if (!estaDevuelto() || !fechaDevolucionReal.isAfter(fechaDevolucionPrevista)) {
            return;
        }
        
        long diasRetraso = ChronoUnit.DAYS.between(fechaDevolucionPrevista, fechaDevolucionReal);
        // La mora diaria se configurará externamente, por ahora valor por defecto
        double moraDiaria = 1.0; // $1.00 por día de retraso
        this.moraAcumulada = diasRetraso * moraDiaria;
    }
    
    public String obtenerInformacionPrestamo() {
        return String.format("Préstamo #%d: %s a %s", 
            idPrestamo, 
            ejemplar != null ? ejemplar.getCodigoEjemplar() : "N/A", 
            usuario != null ? usuario.getNombreCompleto() : "N/A");
    }
    
    // Getters y Setters
    public int getIdPrestamo() {
        return idPrestamo;
    }
    
    public void setIdPrestamo(int idPrestamo) {
        this.idPrestamo = idPrestamo;
    }
    
    public Ejemplar getEjemplar() {
        return ejemplar;
    }
    
    public void setEjemplar(Ejemplar ejemplar) {
        this.ejemplar = ejemplar;
    }
    
    public Usuario getUsuario() {
        return usuario;
    }
    
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
    
    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }
    
    public void setFechaPrestamo(LocalDate fechaPrestamo) {
        this.fechaPrestamo = fechaPrestamo;
    }
    
    public LocalDate getFechaDevolucionPrevista() {
        return fechaDevolucionPrevista;
    }
    
    public void setFechaDevolucionPrevista(LocalDate fechaDevolucionPrevista) {
        this.fechaDevolucionPrevista = fechaDevolucionPrevista;
    }
    
    public LocalDate getFechaDevolucionReal() {
        return fechaDevolucionReal;
    }
    
    public void setFechaDevolucionReal(LocalDate fechaDevolucionReal) {
        this.fechaDevolucionReal = fechaDevolucionReal;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public double getMoraAcumulada() {
        return moraAcumulada;
    }
    
    public void setMoraAcumulada(double moraAcumulada) {
        this.moraAcumulada = moraAcumulada;
    }
    
    public String getObservaciones() {
        return observaciones;
    }
    
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
    
    public LocalDate getFechaRenovacion() {
        return fechaRenovacion;
    }
    
    public void setFechaRenovacion(LocalDate fechaRenovacion) {
        this.fechaRenovacion = fechaRenovacion;
    }
    
    public int getNumeroRenovaciones() {
        return numeroRenovaciones;
    }
    
    public void setNumeroRenovaciones(int numeroRenovaciones) {
        this.numeroRenovaciones = numeroRenovaciones;
    }
    
    @Override
    public String toString() {
        return String.format("Préstamo[%d] %s - %s (%s)", 
            idPrestamo, 
            ejemplar != null ? ejemplar.getCodigoEjemplar() : "Sin ejemplar",
            usuario != null ? usuario.getNombreCompleto() : "Sin usuario",
            estado);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Prestamo prestamo = (Prestamo) obj;
        return idPrestamo == prestamo.idPrestamo;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(idPrestamo);
    }
}