package com.bibliotecadonbosco.entities;

/**
 * Entidad para configuraciones del sistema
 * Permite configurar parámetros como mora diaria, límites, etc.
 */
public class Configuracion {
    private String clave;
    private String valor;
    private String descripcion;
    private String tipo; // "NUMERO", "TEXTO", "BOOLEANO", "FECHA"
    
    // Claves de configuración predefinidas
    public static final String MORA_DIARIA = "MORA_DIARIA";
    public static final String LIMITE_PRESTAMOS_PROFESOR = "LIMITE_PRESTAMOS_PROFESOR";
    public static final String LIMITE_PRESTAMOS_ALUMNO = "LIMITE_PRESTAMOS_ALUMNO";
    public static final String DIAS_PRESTAMO_PROFESOR = "DIAS_PRESTAMO_PROFESOR";
    public static final String DIAS_PRESTAMO_ALUMNO = "DIAS_PRESTAMO_ALUMNO";
    public static final String MAX_RENOVACIONES_PROFESOR = "MAX_RENOVACIONES_PROFESOR";
    public static final String MAX_RENOVACIONES_ALUMNO = "MAX_RENOVACIONES_ALUMNO";
    
    // Constructores
    public Configuracion() {}
    
    public Configuracion(String clave, String valor, String descripcion, String tipo) {
        this.clave = clave;
        this.valor = valor;
        this.descripcion = descripcion;
        this.tipo = tipo;
    }
    
    // Métodos de utilidad para obtener valores convertidos
    public double getValorComoDouble() {
        try {
            return Double.parseDouble(valor);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
    
    public int getValorComoInt() {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    
    public boolean getValorComoBoolean() {
        return "true".equalsIgnoreCase(valor) || "1".equals(valor);
    }
    
    // Getters y Setters
    public String getClave() {
        return clave;
    }
    
    public void setClave(String clave) {
        this.clave = clave;
    }
    
    public String getValor() {
        return valor;
    }
    
    public void setValor(String valor) {
        this.valor = valor;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getTipo() {
        return tipo;
    }
    
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
    
    @Override
    public String toString() {
        return String.format("Configuracion[%s] = %s", clave, valor);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Configuracion that = (Configuracion) obj;
        return clave.equals(that.clave);
    }
    
    @Override
    public int hashCode() {
        return clave.hashCode();
    }
}