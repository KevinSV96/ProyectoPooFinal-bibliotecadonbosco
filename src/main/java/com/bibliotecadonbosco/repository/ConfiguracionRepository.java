package com.bibliotecadonbosco.repository;

import com.bibliotecadonbosco.entities.Configuracion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository para operaciones CRUD de la entidad Configuracion
 * Maneja las configuraciones del sistema como mora diaria, límites de préstamos, etc.
 */
public class ConfiguracionRepository {
    private final DatabaseConnection dbConnection;
    
    public ConfiguracionRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Guarda una nueva configuración en la base de datos
     */
    public Configuracion save(Configuracion configuracion) {
        String sql = "INSERT INTO configuraciones (clave, valor, descripcion, tipo) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, configuracion.getClave());
            pstmt.setString(2, configuracion.getValor());
            pstmt.setString(3, configuracion.getDescripcion());
            pstmt.setString(4, configuracion.getTipo());
            
            pstmt.executeUpdate();
            System.out.println("✅ Configuración guardada en BD: " + configuracion.getClave());
            return configuracion;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al guardar configuración: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Actualiza una configuración existente en la base de datos
     */
    public Configuracion update(Configuracion configuracion) {
        String sql = "UPDATE configuraciones SET valor = ?, descripcion = ?, tipo = ? WHERE clave = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, configuracion.getValor());
            pstmt.setString(2, configuracion.getDescripcion());
            pstmt.setString(3, configuracion.getTipo());
            pstmt.setString(4, configuracion.getClave());
            
            pstmt.executeUpdate();
            System.out.println("✅ Configuración actualizada en BD: " + configuracion.getClave());
            return configuracion;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar configuración: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Busca una configuración por su clave
     */
    public Configuracion findByKey(String clave) {
        String sql = "SELECT * FROM configuraciones WHERE clave = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, clave);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToConfiguracion(rs);
            }
            
            return null;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar configuración por clave: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Obtiene todas las configuraciones de la base de datos
     */
    public List<Configuracion> findAll() {
        String sql = "SELECT * FROM configuraciones ORDER BY clave";
        List<Configuracion> configuraciones = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                configuraciones.add(mapResultSetToConfiguracion(rs));
            }
            
            return configuraciones;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener todas las configuraciones: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Busca configuraciones por tipo
     */
    public List<Configuracion> findByType(String tipo) {
        String sql = "SELECT * FROM configuraciones WHERE tipo = ? ORDER BY clave";
        List<Configuracion> configuraciones = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, tipo);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                configuraciones.add(mapResultSetToConfiguracion(rs));
            }
            
            return configuraciones;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar configuraciones por tipo: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Elimina una configuración de la base de datos
     */
    public boolean delete(String clave) {
        String sql = "DELETE FROM configuraciones WHERE clave = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, clave);
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("✅ Configuración eliminada de BD: " + clave);
                return true;
            }
            
            return false;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar configuración: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Actualiza el valor de una configuración específica
     */
    public void updateValue(String clave, String valor) {
        String sql = "UPDATE configuraciones SET valor = ? WHERE clave = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, valor);
            pstmt.setString(2, clave);
            pstmt.executeUpdate();
            
            System.out.println("✅ Valor de configuración actualizado: " + clave + " = " + valor);
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar valor de configuración: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Verifica si existe una configuración con la clave especificada
     */
    public boolean existsByKey(String clave) {
        String sql = "SELECT COUNT(*) FROM configuraciones WHERE clave = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, clave);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
            return false;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al verificar existencia de configuración: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Obtiene el valor de una configuración como String
     */
    public String getValue(String clave) {
        Configuracion config = findByKey(clave);
        return config != null ? config.getValor() : null;
    }
    
    /**
     * Obtiene el valor de una configuración como double
     */
    public double getValueAsDouble(String clave) {
        String valor = getValue(clave);
        if (valor != null) {
            try {
                return Double.parseDouble(valor);
            } catch (NumberFormatException e) {
                System.err.println("❌ Error al convertir valor a double: " + clave + " = " + valor);
            }
        }
        return 0.0;
    }
    
    /**
     * Obtiene el valor de una configuración como int
     */
    public int getValueAsInt(String clave) {
        String valor = getValue(clave);
        if (valor != null) {
            try {
                return Integer.parseInt(valor);
            } catch (NumberFormatException e) {
                System.err.println("❌ Error al convertir valor a int: " + clave + " = " + valor);
            }
        }
        return 0;
    }
    
    /**
     * Obtiene el valor de una configuración como boolean
     */
    public boolean getValueAsBoolean(String clave) {
        String valor = getValue(clave);
        return valor != null && ("true".equalsIgnoreCase(valor) || "1".equals(valor));
    }
    
    /**
     * Inicializa las configuraciones por defecto del sistema
     */
    public void inicializarConfiguracionesPorDefecto() {
        // Configuraciones de mora
        guardarOActualizarConfiguracion(new Configuracion(
            "MORA_DIARIA", "1.50", "Mora diaria por retraso en dólares", "NUMERO"
        ));
        
        guardarOActualizarConfiguracion(new Configuracion(
            "DIAS_GRACIA", "2", "Días de gracia antes de aplicar mora", "NUMERO"
        ));
        
        guardarOActualizarConfiguracion(new Configuracion(
            "MORA_MAXIMA", "50.00", "Mora máxima acumulable por préstamo", "NUMERO"
        ));
        
        guardarOActualizarConfiguracion(new Configuracion(
            "BLOQUEAR_AUTOMATICAMENTE", "true", "Bloquear usuarios automáticamente por mora", "BOOLEANO"
        ));
        
        guardarOActualizarConfiguracion(new Configuracion(
            "NOTIFICAR_MORA", "true", "Notificar cuando se genere mora", "BOOLEANO"
        ));
        
        // Configuraciones de préstamos
        guardarOActualizarConfiguracion(new Configuracion(
            "LIMITE_PRESTAMOS_PROFESOR", "6", "Límite de préstamos simultáneos para profesores", "NUMERO"
        ));
        
        guardarOActualizarConfiguracion(new Configuracion(
            "LIMITE_PRESTAMOS_ALUMNO", "3", "Límite de préstamos simultáneos para alumnos", "NUMERO"
        ));
        
        guardarOActualizarConfiguracion(new Configuracion(
            "DIAS_PRESTAMO_PROFESOR", "15", "Días de préstamo para profesores", "NUMERO"
        ));
        
        guardarOActualizarConfiguracion(new Configuracion(
            "DIAS_PRESTAMO_ALUMNO", "7", "Días de préstamo para alumnos", "NUMERO"
        ));
        
        guardarOActualizarConfiguracion(new Configuracion(
            "MAX_RENOVACIONES_PROFESOR", "2", "Máximo de renovaciones para profesores", "NUMERO"
        ));
        
        guardarOActualizarConfiguracion(new Configuracion(
            "MAX_RENOVACIONES_ALUMNO", "1", "Máximo de renovaciones para alumnos", "NUMERO"
        ));
        
        // Configuraciones generales del sistema
        guardarOActualizarConfiguracion(new Configuracion(
            "NOMBRE_BIBLIOTECA", "Biblioteca Colegio Don Bosco", "Nombre de la biblioteca", "TEXTO"
        ));
        
        guardarOActualizarConfiguracion(new Configuracion(
            "DIAS_SUSPENSION_MORA", "30", "Días de suspensión por mora", "NUMERO"
        ));
        
        System.out.println("✅ Configuraciones por defecto inicializadas");
    }
    
    /**
     * Guarda o actualiza una configuración (si ya existe la actualiza, si no existe la crea)
     */
    private void guardarOActualizarConfiguracion(Configuracion configuracion) {
        if (existsByKey(configuracion.getClave())) {
            update(configuracion);
        } else {
            save(configuracion);
        }
    }
    
    /**
     * Mapea un ResultSet a un objeto Configuracion
     */
    private Configuracion mapResultSetToConfiguracion(ResultSet rs) throws SQLException {
        return new Configuracion(
            rs.getString("clave"),
            rs.getString("valor"),
            rs.getString("descripcion"),
            rs.getString("tipo")
        );
    }
    
    /**
     * Obtiene todas las configuraciones del sistema como un mapa de clave-valor
     */
    public java.util.Map<String, String> getAllAsMap() {
        List<Configuracion> configuraciones = findAll();
        java.util.Map<String, String> mapa = new java.util.HashMap<>();
        
        for (Configuracion config : configuraciones) {
            mapa.put(config.getClave(), config.getValor());
        }
        
        return mapa;
    }
    
    /**
     * Muestra todas las configuraciones del sistema
     */
    public void mostrarTodasLasConfiguraciones() {
        List<Configuracion> configuraciones = findAll();
        
        System.out.println("=== CONFIGURACIONES DEL SISTEMA ===");
        if (configuraciones.isEmpty()) {
            System.out.println("No hay configuraciones registradas");
        } else {
            for (Configuracion config : configuraciones) {
                System.out.println("🔧 " + config.getClave() + " = " + config.getValor() + 
                                 " (" + config.getDescripcion() + ")");
            }
        }
        System.out.println("=================================");
    }
}