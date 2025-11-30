package com.bibliotecadonbosco.entities;

import java.time.LocalDate;

/**
 * Entidad que representa un usuario del sistema de biblioteca
 * Con tres roles: ADMIN, PROFESOR, ALUMNO
 */
public class Usuario {
    private int idUsuario;
    private String nombreCompleto;
    private String correo;
    private String contrasena;
    private String tipoUsuario; // "ADMIN", "PROFESOR", "ALUMNO"
    private String estadoCuenta; // "ACTIVO", "BLOQUEADO", "INACTIVO"
    private LocalDate fechaRegistro;
    private LocalDate fechaUltimoAcceso;
    private String telefono;
    private String direccion;
    
    // Constructores
    public Usuario() {
        this.fechaRegistro = LocalDate.now();
        this.estadoCuenta = "ACTIVO";
    }
    
    public Usuario(String nombreCompleto, String correo, String contrasena, String tipoUsuario) {
        this();
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
        this.contrasena = contrasena;
        this.tipoUsuario = tipoUsuario.toUpperCase();
    }
    
    // Métodos de negocio
    public boolean puedePrestar() {
        return "ACTIVO".equals(estadoCuenta) && !tieneMora();
    }
    
    public boolean tieneMora() {
        // Esta lógica se completará cuando tengamos el módulo de moras
        // Por ahora, asumimos que no tiene mora a menos que esté BLOQUEADO
        return "BLOQUEADO".equals(estadoCuenta);
    }
    
    public boolean esAdministrador() {
        return "ADMIN".equals(tipoUsuario);
    }
    
    public boolean esProfesor() {
        return "PROFESOR".equals(tipoUsuario);
    }
    
    public boolean esAlumno() {
        return "ALUMNO".equals(tipoUsuario);
    }
    
    public int obtenerLimitePrestamos() {
        switch(tipoUsuario) {
            case "PROFESOR":
                return 6; // Según requerimientos: profesores 6 libros
            case "ALUMNO":
                return 3; // Según requerimientos: alumnos 3 libros
            case "ADMIN":
                return 10; // Límite alto para administradores
            default:
                return 1;
        }
    }
    
    public int obtenerDiasPrestamo() {
        switch(tipoUsuario) {
            case "PROFESOR":
                return 15; // Profesores: 15 días
            case "ALUMNO":
                return 7;  // Alumnos: 7 días
            case "ADMIN":
                return 30; // Admins: 30 días
            default:
                return 5;
        }
    }
    
    public void actualizarUltimoAcceso() {
        this.fechaUltimoAcceso = LocalDate.now();
    }
    
    // Getters y Setters
    public int getIdUsuario() {
        return idUsuario;
    }
    
    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }
    
    public String getNombreCompleto() {
        return nombreCompleto;
    }
    
    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }
    
    public String getCorreo() {
        return correo;
    }
    
    public void setCorreo(String correo) {
        this.correo = correo;
    }
    
    public String getContrasena() {
        return contrasena;
    }
    
    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
    
    public String getTipoUsuario() {
        return tipoUsuario;
    }
    
    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario.toUpperCase();
    }
    
    public String getEstadoCuenta() {
        return estadoCuenta;
    }
    
    public void setEstadoCuenta(String estadoCuenta) {
        this.estadoCuenta = estadoCuenta.toUpperCase();
    }
    
    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }
    
    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
    
    public LocalDate getFechaUltimoAcceso() {
        return fechaUltimoAcceso;
    }
    
    public void setFechaUltimoAcceso(LocalDate fechaUltimoAcceso) {
        this.fechaUltimoAcceso = fechaUltimoAcceso;
    }
    
    public String getTelefono() {
        return telefono;
    }
    
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
    
    public String getDireccion() {
        return direccion;
    }
    
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
    
    @Override
    public String toString() {
        return String.format("Usuario[%d] %s (%s) - %s", 
            idUsuario, nombreCompleto, tipoUsuario, estadoCuenta);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Usuario usuario = (Usuario) obj;
        return idUsuario == usuario.idUsuario;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(idUsuario);
    }
}