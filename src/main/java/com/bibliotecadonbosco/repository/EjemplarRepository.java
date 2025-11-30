package com.bibliotecadonbosco.repository;

import com.bibliotecadonbosco.entities.Ejemplar;
import com.bibliotecadonbosco.entities.Documento;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository para operaciones CRUD de la entidad Ejemplar
 */
public class EjemplarRepository {
    private final DatabaseConnection dbConnection;
    private final DocumentoRepository documentoRepository;
    
    public EjemplarRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.documentoRepository = new DocumentoRepository();
    }
    
    /**
     * Guarda un nuevo ejemplar en la base de datos
     */
    public Ejemplar save(Ejemplar ejemplar) {
        String sql = "INSERT INTO ejemplares (id_documento, codigo_ejemplar, estado, ubicacion_especifica, " +
                    "notas, fecha_adquisicion) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, ejemplar.getDocumento().getIdDocumento());
            pstmt.setString(2, ejemplar.getCodigoEjemplar());
            pstmt.setString(3, ejemplar.getEstado());
            pstmt.setString(4, ejemplar.getUbicacionEspecifica());
            pstmt.setString(5, ejemplar.getNotas());
            pstmt.setDate(6, Date.valueOf(ejemplar.getFechaAdquisicion()));
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        ejemplar.setIdEjemplar(generatedKeys.getString(1));
                    }
                }
            }
            
            // Actualizar el contador de ejemplares en el documento
            actualizarContadorEjemplares(ejemplar.getDocumento().getIdDocumento());
            
            System.out.println("✅ Ejemplar guardado en BD: " + ejemplar.getCodigoEjemplar());
            return ejemplar;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al guardar ejemplar: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Actualiza un ejemplar existente en la base de datos
     */
    public Ejemplar update(Ejemplar ejemplar) {
        String sql = "UPDATE ejemplares SET id_documento = ?, codigo_ejemplar = ?, estado = ?, " +
                    "ubicacion_especifica = ?, notas = ?, fecha_adquisicion = ? WHERE id_ejemplar = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, ejemplar.getDocumento().getIdDocumento());
            pstmt.setString(2, ejemplar.getCodigoEjemplar());
            pstmt.setString(3, ejemplar.getEstado());
            pstmt.setString(4, ejemplar.getUbicacionEspecifica());
            pstmt.setString(5, ejemplar.getNotas());
            pstmt.setDate(6, Date.valueOf(ejemplar.getFechaAdquisicion()));
            pstmt.setString(7, ejemplar.getIdEjemplar());
            
            pstmt.executeUpdate();
            
            // Actualizar el contador de ejemplares en el documento
            actualizarContadorEjemplares(ejemplar.getDocumento().getIdDocumento());
            
            System.out.println("✅ Ejemplar actualizado en BD: " + ejemplar.getCodigoEjemplar());
            return ejemplar;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar ejemplar: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Busca un ejemplar por su ID
     */
    public Ejemplar findById(String idEjemplar) {
        String sql = "SELECT * FROM ejemplares WHERE id_ejemplar = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, idEjemplar);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToEjemplar(rs);
            }
            
            return null;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar ejemplar por ID: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Busca un ejemplar por su código único
     */
    public Ejemplar findByCode(String codigoEjemplar) {
        String sql = "SELECT * FROM ejemplares WHERE codigo_ejemplar = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, codigoEjemplar);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToEjemplar(rs);
            }
            
            return null;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar ejemplar por código: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Busca todos los ejemplares de un documento específico
     */
    public List<Ejemplar> findByDocument(String idDocumento) {
        String sql = "SELECT * FROM ejemplares WHERE id_documento = ? ORDER BY codigo_ejemplar";
        List<Ejemplar> ejemplares = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, idDocumento);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                ejemplares.add(mapResultSetToEjemplar(rs));
            }
            
            return ejemplares;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar ejemplares por documento: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Busca ejemplares por estado
     */
    public List<Ejemplar> findByStatus(String estado) {
        String sql = "SELECT * FROM ejemplares WHERE estado = ? ORDER BY codigo_ejemplar";
        List<Ejemplar> ejemplares = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, estado);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                ejemplares.add(mapResultSetToEjemplar(rs));
            }
            
            return ejemplares;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar ejemplares por estado: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    

    
    /**
     * Obtiene todos los ejemplares de la base de datos
     */
    public List<Ejemplar> findAll() {
        String sql = "SELECT * FROM ejemplares ORDER BY codigo_ejemplar";
        List<Ejemplar> ejemplares = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                ejemplares.add(mapResultSetToEjemplar(rs));
            }
            
            return ejemplares;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener todos los ejemplares: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Elimina un ejemplar de la base de datos
     */
    public boolean delete(String idEjemplar) {
        // Primero obtener el ejemplar para saber a qué documento pertenece
        Ejemplar ejemplar = findById(idEjemplar);
        if (ejemplar == null) {
            return false;
        }
        
        String idDocumento = ejemplar.getDocumento().getIdDocumento();
        String sql = "DELETE FROM ejemplares WHERE id_ejemplar = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, idEjemplar);
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Actualizar el contador de ejemplares en el documento
                actualizarContadorEjemplares(idDocumento);
                System.out.println("✅ Ejemplar eliminado de BD: ID " + idEjemplar);
                return true;
            }
            
            return false;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar ejemplar: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Actualiza el estado de un ejemplar
     */
    public void updateStatus(String idEjemplar, String nuevoEstado) {
        String sql = "UPDATE ejemplares SET estado = ? WHERE id_ejemplar = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, nuevoEstado);
            pstmt.setString(2, idEjemplar);
            pstmt.executeUpdate();
            
            // Actualizar contadores en el documento
            Ejemplar ejemplar = findById(idEjemplar);
            if (ejemplar != null) {
                actualizarContadorEjemplares(ejemplar.getDocumento().getIdDocumento());
            }
            
            System.out.println("✅ Estado de ejemplar actualizado: " + idEjemplar + " -> " + nuevoEstado);
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar estado de ejemplar: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Actualiza los contadores de ejemplares en un documento
     */
    private void actualizarContadorEjemplares(String idDocumento) {
        String sqlCountTotal = "SELECT COUNT(*) FROM ejemplares WHERE id_documento = ?";
        String sqlCountAvailable = "SELECT COUNT(*) FROM ejemplares WHERE id_documento = ? AND estado = 'DISPONIBLE'";
        String sqlUpdate = "UPDATE documentos SET cantidad_ejemplares = ?, ejemplares_disponibles = ? WHERE id_documento = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmtCountTotal = conn.prepareStatement(sqlCountTotal);
             PreparedStatement pstmtCountAvailable = conn.prepareStatement(sqlCountAvailable);
             PreparedStatement pstmtUpdate = conn.prepareStatement(sqlUpdate)) {
            
            // Contar total de ejemplares
            pstmtCountTotal.setString(1, idDocumento);
            ResultSet rsTotal = pstmtCountTotal.executeQuery();
            int totalEjemplares = 0;
            if (rsTotal.next()) {
                totalEjemplares = rsTotal.getInt(1);
            }
            
            // Contar ejemplares disponibles
            pstmtCountAvailable.setString(1, idDocumento);
            ResultSet rsAvailable = pstmtCountAvailable.executeQuery();
            int ejemplaresDisponibles = 0;
            if (rsAvailable.next()) {
                ejemplaresDisponibles = rsAvailable.getInt(1);
            }
            
            // Actualizar el documento
            pstmtUpdate.setInt(1, totalEjemplares);
            pstmtUpdate.setInt(2, ejemplaresDisponibles);
            pstmtUpdate.setString(3, idDocumento);
            pstmtUpdate.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar contadores de ejemplares: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    

    
    /**
     * Mapea un ResultSet a un objeto Ejemplar
     */
    private Ejemplar mapResultSetToEjemplar(ResultSet rs) throws SQLException {
        Ejemplar ejemplar = new Ejemplar();
        ejemplar.setIdEjemplar(rs.getString("id_ejemplar"));
        
        // Obtener el documento asociado
        String idDocumento = rs.getString("id_documento");
        Documento documento = documentoRepository.findById(idDocumento);
        ejemplar.setDocumento(documento);
        
        ejemplar.setCodigoEjemplar(rs.getString("codigo_ejemplar"));
        ejemplar.setEstado(rs.getString("estado"));
        ejemplar.setUbicacionEspecifica(rs.getString("ubicacion_especifica"));
        ejemplar.setNotas(rs.getString("notas"));
        ejemplar.setFechaAdquisicion(rs.getDate("fecha_adquisicion").toLocalDate());
        
        return ejemplar;
    }
    
    /**
     * Verifica si existe un ejemplar con el código especificado
     */
    public boolean existsByCode(String codigoEjemplar) {
        String sql = "SELECT COUNT(*) FROM ejemplares WHERE codigo_ejemplar = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, codigoEjemplar);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
            return false;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al verificar existencia de ejemplar: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Cuenta la cantidad de ejemplares por estado
     */
    public long countByStatus(String estado) {
        String sql = "SELECT COUNT(*) FROM ejemplares WHERE estado = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, estado);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getLong(1);
            }
            
            return 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al contar ejemplares por estado: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Cuenta la cantidad de ejemplares de un documento
     */
    public long countByDocument(String idDocumento) {
        String sql = "SELECT COUNT(*) FROM ejemplares WHERE id_documento = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, idDocumento);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getLong(1);
            }
            
            return 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al contar ejemplares por documento: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Busca ejemplares por ubicación específica
     */
    public List<Ejemplar> findByLocation(String ubicacion) {
        String sql = "SELECT * FROM ejemplares WHERE ubicacion_especifica LIKE ? ORDER BY codigo_ejemplar";
        List<Ejemplar> ejemplares = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + ubicacion + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                ejemplares.add(mapResultSetToEjemplar(rs));
            }
            
            return ejemplares;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar ejemplares por ubicación: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Obtiene estadísticas de ejemplares
     */
    public void mostrarEstadisticasEjemplares() {
        try {
            long totalEjemplares = countAll();
            long disponibles = countByStatus("DISPONIBLE");
            long prestados = countByStatus("PRESTADO");
            long danados = countByStatus("DANADO");
            long perdidos = countByStatus("PERDIDO");
            long enReparacion = countByStatus("EN_REPARACION");
            
            System.out.println("=== ESTADÍSTICAS DE EJEMPLARES ===");
            System.out.println("Total de ejemplares: " + totalEjemplares);
            System.out.println("Disponibles: " + disponibles);
            System.out.println("Prestados: " + prestados);
            System.out.println("Dañados: " + danados);
            System.out.println("Perdidos: " + perdidos);
            System.out.println("En reparación: " + enReparacion);
            System.out.println("================================");
            
        } catch (Exception e) {
            System.err.println("❌ Error al obtener estadísticas de ejemplares: " + e.getMessage());
        }
    }
    
    /**
     * Cuenta todos los ejemplares en el sistema
     */
    public long countAll() {
        String sql = "SELECT COUNT(*) FROM ejemplares";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getLong(1);
            }
            
            return 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al contar todos los ejemplares: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
}