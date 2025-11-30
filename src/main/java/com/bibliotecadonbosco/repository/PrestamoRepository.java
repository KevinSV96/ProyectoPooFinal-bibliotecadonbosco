package com.bibliotecadonbosco.repository;

import com.bibliotecadonbosco.entities.Prestamo;
import com.bibliotecadonbosco.entities.Usuario;
import com.bibliotecadonbosco.entities.Ejemplar;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository para operaciones CRUD y consultas de la entidad Prestamo
 */
public class PrestamoRepository {

    private final DatabaseConnection dbConnection;
    private final UsuarioRepository usuarioRepository;
    private final EjemplarRepository ejemplarRepository;

    public PrestamoRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.usuarioRepository = new UsuarioRepository();   // asumo que ya lo tienes
        this.ejemplarRepository = new EjemplarRepository();
    }

    public Prestamo save(Prestamo prestamo) {
        String sql = "INSERT INTO prestamos (" +
                "id_ejemplar, id_usuario, fecha_prestamo, fecha_devolucion_prevista, " +
                "fecha_devolucion_real, estado, mora_acumulada, observaciones, " +
                "fecha_renovacion, numero_renovaciones) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, prestamo.getEjemplar().getIdEjemplar());
            pstmt.setInt(2, prestamo.getUsuario().getIdUsuario());
            pstmt.setDate(3, Date.valueOf(prestamo.getFechaPrestamo()));
            pstmt.setDate(4, Date.valueOf(prestamo.getFechaDevolucionPrevista()));
            if (prestamo.getFechaDevolucionReal() != null) {
                pstmt.setDate(5, Date.valueOf(prestamo.getFechaDevolucionReal()));
            } else {
                pstmt.setNull(5, Types.DATE);
            }
            pstmt.setString(6, prestamo.getEstado());
            pstmt.setDouble(7, prestamo.getMoraAcumulada());
            pstmt.setString(8, prestamo.getObservaciones());
            if (prestamo.getFechaRenovacion() != null) {
                pstmt.setDate(9, Date.valueOf(prestamo.getFechaRenovacion()));
            } else {
                pstmt.setNull(9, Types.DATE);
            }
            pstmt.setInt(10, prestamo.getNumeroRenovaciones());

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        prestamo.setIdPrestamo(rs.getInt(1));
                    }
                }
            }

            System.out.println("✅ Prestamo guardado en BD: #" + prestamo.getIdPrestamo());
            return prestamo;

        } catch (SQLException e) {
            System.err.println("❌ Error al guardar prestamo: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    public Prestamo update(Prestamo prestamo) {
        String sql = "UPDATE prestamos SET " +
                "id_ejemplar = ?, id_usuario = ?, fecha_prestamo = ?, " +
                "fecha_devolucion_prevista = ?, fecha_devolucion_real = ?, " +
                "estado = ?, mora_acumulada = ?, observaciones = ?, " +
                "fecha_renovacion = ?, numero_renovaciones = ? " +
                "WHERE id_prestamo = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, prestamo.getEjemplar().getIdEjemplar());
            pstmt.setInt(2, prestamo.getUsuario().getIdUsuario());
            pstmt.setDate(3, Date.valueOf(prestamo.getFechaPrestamo()));
            pstmt.setDate(4, Date.valueOf(prestamo.getFechaDevolucionPrevista()));
            if (prestamo.getFechaDevolucionReal() != null) {
                pstmt.setDate(5, Date.valueOf(prestamo.getFechaDevolucionReal()));
            } else {
                pstmt.setNull(5, Types.DATE);
            }
            pstmt.setString(6, prestamo.getEstado());
            pstmt.setDouble(7, prestamo.getMoraAcumulada());
            pstmt.setString(8, prestamo.getObservaciones());
            if (prestamo.getFechaRenovacion() != null) {
                pstmt.setDate(9, Date.valueOf(prestamo.getFechaRenovacion()));
            } else {
                pstmt.setNull(9, Types.DATE);
            }
            pstmt.setInt(10, prestamo.getNumeroRenovaciones());
            pstmt.setInt(11, prestamo.getIdPrestamo());

            pstmt.executeUpdate();
            System.out.println("✅ Prestamo actualizado en BD: #" + prestamo.getIdPrestamo());
            return prestamo;

        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar prestamo: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    public Prestamo findById(int idPrestamo) {
        String sql = "SELECT * FROM prestamos WHERE id_prestamo = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idPrestamo);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToPrestamo(rs);
            }
            return null;

        } catch (SQLException e) {
            System.err.println("❌ Error al buscar prestamo por ID: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    public List<Prestamo> findAll() {
        String sql = "SELECT * FROM prestamos ORDER BY fecha_prestamo DESC";
        List<Prestamo> prestamos = new ArrayList<>();

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                prestamos.add(mapResultSetToPrestamo(rs));
            }
            return prestamos;

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener todos los prestamos: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    public List<Prestamo> findActivos() {
        String sql = "SELECT * FROM prestamos WHERE estado = ? OR estado = ? ORDER BY fecha_prestamo DESC";
        List<Prestamo> prestamos = new ArrayList<>();

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, Prestamo.ACTIVO);
            pstmt.setString(2, Prestamo.CON_MORA);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                prestamos.add(mapResultSetToPrestamo(rs));
            }
            return prestamos;

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener prestamos activos: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    public List<Prestamo> findByUsuario(int idUsuario, boolean incluirDevueltos) {
        String sql = "SELECT * FROM prestamos WHERE id_usuario = ? ";
        if (!incluirDevueltos) {
            sql += "AND estado <> 'DEVUELTO' ";
        }
        sql += "ORDER BY fecha_prestamo DESC";

        List<Prestamo> prestamos = new ArrayList<>();

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idUsuario);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                prestamos.add(mapResultSetToPrestamo(rs));
            }
            return prestamos;

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener prestamos por usuario: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    public long countPrestamosActivosUsuario(int idUsuario) {
        String sql = "SELECT COUNT(*) FROM prestamos " +
                     "WHERE id_usuario = ? AND estado IN ('ACTIVO', 'CON_MORA', 'VENCIDO')";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idUsuario);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al contar prestamos activos de usuario: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    public List<Prestamo> findPrestamosConMora() {
        String sql = "SELECT * FROM prestamos WHERE mora_acumulada > 0 OR estado = 'CON_MORA'";
        List<Prestamo> prestamos = new ArrayList<>();

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                prestamos.add(mapResultSetToPrestamo(rs));
            }
            return prestamos;

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener prestamos con mora: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    public double sumMoraUsuario(int idUsuario) {
        String sql = "SELECT SUM(mora_acumulada) FROM prestamos " +
                     "WHERE id_usuario = ? AND (mora_acumulada > 0 OR estado = 'CON_MORA')";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idUsuario);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
            return 0.0;

        } catch (SQLException e) {
            System.err.println("❌ Error al sumar mora de usuario: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    public double sumMoraSistema() {
        String sql = "SELECT SUM(mora_acumulada) FROM prestamos WHERE mora_acumulada > 0";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble(1);
            }
            return 0.0;

        } catch (SQLException e) {
            System.err.println("❌ Error al sumar mora del sistema: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    private Prestamo mapResultSetToPrestamo(ResultSet rs) throws SQLException {
        Prestamo prestamo = new Prestamo();

        prestamo.setIdPrestamo(rs.getInt("id_prestamo"));

        int idUsuario = rs.getInt("id_usuario");
        String idEjemplar = rs.getString("id_ejemplar");

        Usuario usuario = usuarioRepository.findById(idUsuario);
        Ejemplar ejemplar = ejemplarRepository.findById(idEjemplar);

        prestamo.setUsuario(usuario);
        prestamo.setEjemplar(ejemplar);

        Date fechaPrestamo = rs.getDate("fecha_prestamo");
        Date fechaPrevista = rs.getDate("fecha_devolucion_prevista");
        Date fechaReal = rs.getDate("fecha_devolucion_real");
        Date fechaRenovacion = rs.getDate("fecha_renovacion");

        if (fechaPrestamo != null) {
            prestamo.setFechaPrestamo(fechaPrestamo.toLocalDate());
        } else {
            prestamo.setFechaPrestamo(LocalDate.now());
        }

        if (fechaPrevista != null) {
            prestamo.setFechaDevolucionPrevista(fechaPrevista.toLocalDate());
        }

        if (fechaReal != null) {
            prestamo.setFechaDevolucionReal(fechaReal.toLocalDate());
        }

        if (fechaRenovacion != null) {
            prestamo.setFechaRenovacion(fechaRenovacion.toLocalDate());
        }

        prestamo.setEstado(rs.getString("estado"));
        prestamo.setMoraAcumulada(rs.getDouble("mora_acumulada"));
        prestamo.setObservaciones(rs.getString("observaciones"));
        prestamo.setNumeroRenovaciones(rs.getInt("numero_renovaciones"));

        return prestamo;
    }
    
    // En PrestamoRepository.java

public List<Prestamo> findByEstado(String estado) {
    String sql = "SELECT * FROM prestamos WHERE estado = ?";
    List<Prestamo> prestamos = new ArrayList<>();

    try (Connection conn = dbConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setString(1, estado);

        try (ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                // Usa tu método actual que convierte ResultSet -> Prestamo
                Prestamo p = mapResultSetToPrestamo(rs);
                prestamos.add(p);
            }
        }

        return prestamos;

    } catch (SQLException e) {
        System.err.println("❌ Error al buscar prestamos por estado: " + e.getMessage());
        throw new RuntimeException("Error en base de datos", e);
    }
}

}
