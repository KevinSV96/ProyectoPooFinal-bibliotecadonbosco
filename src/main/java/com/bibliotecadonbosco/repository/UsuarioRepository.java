package com.bibliotecadonbosco.repository;

import com.bibliotecadonbosco.entities.Usuario;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UsuarioRepository {

    private final DatabaseConnection dbConnection;

    public UsuarioRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    // ----------- CRUD BÁSICO -----------

    public Usuario save(Usuario usuario) {
        String sql = "INSERT INTO usuarios " +
                "(nombre_completo, correo, contrasena, tipo_usuario, estado_cuenta, " +
                "fecha_registro, fecha_ultimo_acceso, telefono, direccion) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, usuario.getNombreCompleto());
            pstmt.setString(2, usuario.getCorreo());
            pstmt.setString(3, usuario.getContrasena());
            pstmt.setString(4, usuario.getTipoUsuario());
            pstmt.setString(5, usuario.getEstadoCuenta() != null ? usuario.getEstadoCuenta() : "ACTIVO");

            // fechas
            LocalDate fechaRegistro = usuario.getFechaRegistro() != null
                    ? usuario.getFechaRegistro() : LocalDate.now();
            pstmt.setDate(6, Date.valueOf(fechaRegistro));

            if (usuario.getFechaUltimoAcceso() != null) {
                pstmt.setDate(7, Date.valueOf(usuario.getFechaUltimoAcceso()));
            } else {
                pstmt.setNull(7, Types.DATE);
            }

            pstmt.setString(8, usuario.getTelefono());
            pstmt.setString(9, usuario.getDireccion());

            pstmt.executeUpdate();

            // obtener ID generado
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    usuario.setIdUsuario(rs.getInt(1));
                }
            }

            System.out.println("✅ Usuario guardado en BD: " + usuario);
            return usuario;

        } catch (SQLException e) {
            System.err.println("❌ Error al guardar usuario: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    public void updateBasicData(int idUsuario, String nombre, String telefono, String direccion) {
        String sql = "UPDATE usuarios SET nombre_completo = ?, telefono = ?, direccion = ? " +
                     "WHERE id_usuario = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nombre);
            pstmt.setString(2, telefono);
            pstmt.setString(3, direccion);
            pstmt.setInt(4, idUsuario);

            pstmt.executeUpdate();
            System.out.println("✅ Datos básicos actualizados para usuario ID: " + idUsuario);

        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar usuario: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    public void updateTipo(int idUsuario, String tipoUsuario) {
        String sql = "UPDATE usuarios SET tipo_usuario = ? WHERE id_usuario = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tipoUsuario.toUpperCase());
            pstmt.setInt(2, idUsuario);
            pstmt.executeUpdate();

            System.out.println("✅ Tipo de usuario actualizado para ID: " + idUsuario);

        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar tipo de usuario: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    public void updateEstado(int idUsuario, String estadoCuenta) {
        String sql = "UPDATE usuarios SET estado_cuenta = ? WHERE id_usuario = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, estadoCuenta.toUpperCase());
            pstmt.setInt(2, idUsuario);
            pstmt.executeUpdate();

            System.out.println("✅ Estado de cuenta actualizado para ID: " + idUsuario);

        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar estado de cuenta: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    public void updatePassword(int idUsuario, String nuevaContrasena) {
        String sql = "UPDATE usuarios SET contrasena = ? WHERE id_usuario = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nuevaContrasena);
            pstmt.setInt(2, idUsuario);
            pstmt.executeUpdate();

            System.out.println("✅ Contraseña actualizada para ID: " + idUsuario);

        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar contraseña: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

 public boolean delete(int idUsuario) {
    // Opción: baja lógica
    String sql = "UPDATE usuarios SET estado_cuenta = 'INACTIVO' WHERE id_usuario = ?";

    try (Connection conn = dbConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setInt(1, idUsuario);
        int rows = pstmt.executeUpdate();
        System.out.println("✅ Usuarios desactivados: " + rows);
        return rows > 0;

    } catch (SQLException e) {
        System.err.println("❌ Error al desactivar usuario: " + e.getMessage());
        throw new RuntimeException("Error en base de datos", e);
    }
}


    // ----------- CONSULTAS -----------

    public Usuario findById(int idUsuario) {
        String sql = "SELECT * FROM usuarios WHERE id_usuario = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idUsuario);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUsuario(rs);
                }
            }
            return null;

        } catch (SQLException e) {
            System.err.println("❌ Error al buscar usuario por ID: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    public Usuario findByCorreo(String correo) {
        String sql = "SELECT * FROM usuarios WHERE correo = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, correo);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUsuario(rs);
                }
            }
            return null;

        } catch (SQLException e) {
            System.err.println("❌ Error al buscar usuario por correo: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    public List<Usuario> findByNombreLike(String nombreParcial) {
        String sql = "SELECT * FROM usuarios WHERE LOWER(nombre_completo) LIKE ?";
        List<Usuario> usuarios = new ArrayList<>();

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + nombreParcial.toLowerCase() + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    usuarios.add(mapResultSetToUsuario(rs));
                }
            }

            return usuarios;

        } catch (SQLException e) {
            System.err.println("❌ Error al buscar usuarios por nombre: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    public List<Usuario> findAll() {
        String sql = "SELECT * FROM usuarios ORDER BY fecha_registro DESC";
        List<Usuario> usuarios = new ArrayList<>();

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                usuarios.add(mapResultSetToUsuario(rs));
            }

            return usuarios;

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener todos los usuarios: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    public long countActivos() {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE estado_cuenta = 'ACTIVO'";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al contar usuarios activos: " + e.getMessage());
            throw new RuntimeException("Error en base de datos", e);
        }
    }

    // ----------- MAPEADOR -----------

    private Usuario mapResultSetToUsuario(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(rs.getInt("id_usuario"));
        usuario.setNombreCompleto(rs.getString("nombre_completo"));
        usuario.setCorreo(rs.getString("correo"));
        usuario.setContrasena(rs.getString("contrasena"));
        usuario.setTipoUsuario(rs.getString("tipo_usuario"));
        usuario.setEstadoCuenta(rs.getString("estado_cuenta"));

        Date fechaReg = rs.getDate("fecha_registro");
        if (fechaReg != null) {
            usuario.setFechaRegistro(fechaReg.toLocalDate());
        }

        Date fechaUlt = rs.getDate("fecha_ultimo_acceso");
        if (fechaUlt != null) {
            usuario.setFechaUltimoAcceso(fechaUlt.toLocalDate());
        }

        usuario.setTelefono(rs.getString("telefono"));
        usuario.setDireccion(rs.getString("direccion"));

        return usuario;
    }
    
    public void updateUltimoAcceso(int idUsuario, LocalDate fechaUltimoAcceso) {
    String sql = "UPDATE usuarios SET fecha_ultimo_acceso = ? WHERE id_usuario = ?";

    try (Connection conn = dbConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        if (fechaUltimoAcceso != null) {
            pstmt.setDate(1, Date.valueOf(fechaUltimoAcceso));
        } else {
            pstmt.setNull(1, Types.DATE);
        }
        pstmt.setInt(2, idUsuario);
        pstmt.executeUpdate();

    } catch (SQLException e) {
        System.err.println("❌ Error al actualizar fecha_ultimo_acceso: " + e.getMessage());
        throw new RuntimeException("Error en base de datos", e);
    }
}

}
