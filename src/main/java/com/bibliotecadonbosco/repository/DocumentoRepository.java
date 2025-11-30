package com.bibliotecadonbosco.repository;

import com.bibliotecadonbosco.entities.Documento;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository para operaciones CRUD de la entidad Documento
 */
public class DocumentoRepository {
    private final DatabaseConnection dbConnection;
    
    public DocumentoRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Guarda un nuevo documento en la base de datos
     */
    public Documento save(Documento documento) {
        String sql = "INSERT INTO documentos (titulo, autor, autores_secundarios, año_publicacion, editorial, " +
                    "isbn, tipo_documento, descripcion, clasificacion, temas, idioma, numero_paginas, " +
                    "edicion, ubicacion_fisica, cantidad_ejemplares, ejemplares_disponibles) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, documento.getTitulo());
            pstmt.setString(2, documento.getAutor());
            pstmt.setString(3, documento.getAutoresSecundarios());
            pstmt.setInt(4, documento.getAñoPublicacion());
            pstmt.setString(5, documento.getEditorial());
            pstmt.setString(6, documento.getIsbn());
            pstmt.setString(7, documento.getTipoDocumento());
            pstmt.setString(8, documento.getDescripcion());
            pstmt.setString(9, documento.getClasificacion());
            pstmt.setString(10, documento.getTemas());
            pstmt.setString(11, documento.getIdioma());
            pstmt.setInt(12, documento.getNumeroPaginas());
            pstmt.setString(13, documento.getEdicion());
            pstmt.setString(14, documento.getUbicacionFisica());
            pstmt.setInt(15, documento.getCantidadEjemplares());
            pstmt.setInt(16, documento.getEjemplaresDisponibles());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        documento.setIdDocumento(generatedKeys.getString(1));
                    }
                }
            }
            
            System.out.println("✅ Documento guardado en BD: " + documento.getTitulo());
            return documento;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al guardar documento: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Actualiza un documento existente en la base de datos
     */
    public Documento update(Documento documento) {
        String sql = "UPDATE documentos SET titulo = ?, autor = ?, autores_secundarios = ?, año_publicacion = ?, " +
                    "editorial = ?, isbn = ?, tipo_documento = ?, descripcion = ?, clasificacion = ?, " +
                    "temas = ?, idioma = ?, numero_paginas = ?, edicion = ?, ubicacion_fisica = ?, " +
                    "cantidad_ejemplares = ?, ejemplares_disponibles = ? WHERE id_documento = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, documento.getTitulo());
            pstmt.setString(2, documento.getAutor());
            pstmt.setString(3, documento.getAutoresSecundarios());
            pstmt.setInt(4, documento.getAñoPublicacion());
            pstmt.setString(5, documento.getEditorial());
            pstmt.setString(6, documento.getIsbn());
            pstmt.setString(7, documento.getTipoDocumento());
            pstmt.setString(8, documento.getDescripcion());
            pstmt.setString(9, documento.getClasificacion());
            pstmt.setString(10, documento.getTemas());
            pstmt.setString(11, documento.getIdioma());
            pstmt.setInt(12, documento.getNumeroPaginas());
            pstmt.setString(13, documento.getEdicion());
            pstmt.setString(14, documento.getUbicacionFisica());
            pstmt.setInt(15, documento.getCantidadEjemplares());
            pstmt.setInt(16, documento.getEjemplaresDisponibles());
            pstmt.setString(17, documento.getIdDocumento());
            
            pstmt.executeUpdate();
            System.out.println("✅ Documento actualizado en BD: " + documento.getTitulo());
            return documento;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar documento: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Busca un documento por su ID
     */
    public Documento findById(String idDocumento) {
        String sql = "SELECT * FROM documentos WHERE id_documento = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, idDocumento);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToDocumento(rs);
            }
            
            return null;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar documento por ID: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    
    
    /**
     * Busca documentos por título (búsqueda parcial)
     */
    public List<Documento> findByTitle(String titulo) {
        String sql = "SELECT * FROM documentos WHERE titulo LIKE ? ORDER BY titulo";
        List<Documento> documentos = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + titulo + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                documentos.add(mapResultSetToDocumento(rs));
            }
            
            return documentos;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar documentos por título: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Busca documentos por autor (búsqueda parcial)
     */
    public List<Documento> findByAuthor(String autor) {
        String sql = "SELECT * FROM documentos WHERE autor LIKE ? ORDER BY titulo";
        List<Documento> documentos = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + autor + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                documentos.add(mapResultSetToDocumento(rs));
            }
            
            return documentos;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar documentos por autor: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Busca documentos por tipo
     */
    public List<Documento> findByType(String tipoDocumento) {
        String sql = "SELECT * FROM documentos WHERE tipo_documento = ? ORDER BY titulo";
        List<Documento> documentos = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, tipoDocumento);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                documentos.add(mapResultSetToDocumento(rs));
            }
            
            return documentos;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar documentos por tipo: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Busca documentos por tema/palabra clave
     */
    public List<Documento> findByTopic(String tema) {
        String sql = "SELECT * FROM documentos WHERE temas LIKE ? ORDER BY titulo";
        List<Documento> documentos = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + tema + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                documentos.add(mapResultSetToDocumento(rs));
            }
            
            return documentos;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar documentos por tema: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Busca documentos por ISBN
     */
    public Documento findByIsbn(String isbn) {
        String sql = "SELECT * FROM documentos WHERE isbn = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, isbn);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToDocumento(rs);
            }
            
            return null;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar documento por ISBN: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Obtiene todos los documentos de la base de datos
     */
    public List<Documento> findAll() {
        String sql = "SELECT * FROM documentos ORDER BY titulo";
        List<Documento> documentos = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                documentos.add(mapResultSetToDocumento(rs));
            }
            
            return documentos;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener todos los documentos: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Elimina un documento de la base de datos
     */
    public boolean delete(String idDocumento) {
        String sql = "DELETE FROM documentos WHERE id_documento = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, idDocumento);
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("✅ Documento eliminado de BD: ID " + idDocumento);
                return true;
            }
            
            return false;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar documento: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Actualiza la cantidad de ejemplares disponibles
     */
    public void updateAvailableCopies(String idDocumento, int ejemplaresDisponibles) {
        String sql = "UPDATE documentos SET ejemplares_disponibles = ? WHERE id_documento = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, ejemplaresDisponibles);
            pstmt.setString(2, idDocumento);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar ejemplares disponibles: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
  
    
    /**
     * Mapea un ResultSet a un objeto Documento
     */
    private Documento mapResultSetToDocumento(ResultSet rs) throws SQLException {
        Documento documento = new Documento();
        documento.setIdDocumento(rs.getString("id_documento"));
        documento.setTitulo(rs.getString("titulo"));
        documento.setAutor(rs.getString("autor"));
        documento.setAutoresSecundarios(rs.getString("autores_secundarios"));
        documento.setAñoPublicacion(rs.getInt("año_publicacion"));
        documento.setEditorial(rs.getString("editorial"));
        documento.setIsbn(rs.getString("isbn"));
        documento.setTipoDocumento(rs.getString("tipo_documento"));
        documento.setDescripcion(rs.getString("descripcion"));
        documento.setClasificacion(rs.getString("clasificacion"));
        documento.setTemas(rs.getString("temas"));
        documento.setIdioma(rs.getString("idioma"));
        documento.setNumeroPaginas(rs.getInt("numero_paginas"));
        documento.setEdicion(rs.getString("edicion"));
        documento.setUbicacionFisica(rs.getString("ubicacion_fisica"));
        documento.setCantidadEjemplares(rs.getInt("cantidad_ejemplares"));
        documento.setEjemplaresDisponibles(rs.getInt("ejemplares_disponibles"));
        
        return documento;
    }
    
    /**
     * Verifica si existe un documento con el mismo título y autor
     */
    public boolean existsByTitleAndAuthor(String titulo, String autor) {
        String sql = "SELECT COUNT(*) FROM documentos WHERE titulo = ? AND autor = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, titulo);
            pstmt.setString(2, autor);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
            return false;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al verificar existencia de documento: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
    
    /**
     * Obtiene estadísticas de documentos por tipo
     */
    public long countByType(String tipoDocumento) {
        String sql = "SELECT COUNT(*) FROM documentos WHERE tipo_documento = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, tipoDocumento);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getLong(1);
            }
            
            return 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al contar documentos por tipo: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }
}