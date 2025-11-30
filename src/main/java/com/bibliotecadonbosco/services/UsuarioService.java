package com.bibliotecadonbosco.services;

import com.bibliotecadonbosco.entities.Usuario;
import com.bibliotecadonbosco.repository.UsuarioRepository;

import java.util.List;

public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private Usuario usuarioAutenticado; // se setea al hacer login

    public UsuarioService() {
        this.usuarioRepository = new UsuarioRepository();
    }

    // ----------- AUTENTICACIÓN -----------

    /**
     * Autentica un usuario por correo y contraseña.
     * Retorna el usuario si las credenciales son correctas, o null si no.
     */
    public Usuario autenticar(String correo, String contrasena) {
        Usuario usuario = usuarioRepository.findByCorreo(correo);
      if (usuario != null && usuario.getContrasena().equals(contrasena)) {
    this.usuarioAutenticado = usuario;
    usuario.actualizarUltimoAcceso();
    usuarioRepository.updateUltimoAcceso(
        usuario.getIdUsuario(),
        usuario.getFechaUltimoAcceso()
    );
    return usuario;
}

        return null;
    }
    
    

    public Usuario getUsuarioAutenticado() {
        return usuarioAutenticado;
    }

    public void cerrarSesion() {
        this.usuarioAutenticado = null;
    }

    // ----------- REGISTRO / GESTIÓN BÁSICA -----------

    public Usuario registrarUsuario(String nombre, String correo, String contrasena, String tipo) {
        // Podrías validar que el correo no exista
        Usuario existente = usuarioRepository.findByCorreo(correo);
        if (existente != null) {
            throw new IllegalArgumentException("Ya existe un usuario con ese correo");
        }

        Usuario usuario = new Usuario(nombre, correo, contrasena, tipo);
        // estado ACTIVO y fechaRegistro ya se setean en el constructor de Usuario
        return usuarioRepository.save(usuario);
    }

    public void actualizarUsuario(int idUsuario, String nombre, String telefono, String direccion) {
        usuarioRepository.updateBasicData(idUsuario, nombre, telefono, direccion);
    }

    public boolean eliminarUsuario(int idUsuario, Usuario admin) {
        if (admin == null || !admin.esAdministrador()) {
            throw new SecurityException("Solo un administrador puede eliminar usuarios");
        }

        if (admin.getIdUsuario() == idUsuario) {
            throw new IllegalArgumentException("Un administrador no puede eliminarse a sí mismo");
        }

        return usuarioRepository.delete(idUsuario);
    }

    // ----------- CAMBIOS DE TIPO Y ESTADO -----------

    public void cambiarTipoUsuario(int idUsuario, String nuevoTipo, Usuario admin) {
        if (admin == null || !admin.esAdministrador()) {
            throw new SecurityException("Solo un administrador puede cambiar el tipo de usuario");
        }

        usuarioRepository.updateTipo(idUsuario, nuevoTipo);
    }

    public void cambiarEstadoCuenta(int idUsuario, String nuevoEstado, Usuario admin) {
        if (admin == null || !admin.esAdministrador()) {
            throw new SecurityException("Solo un administrador puede cambiar el estado de la cuenta");
        }

        usuarioRepository.updateEstado(idUsuario, nuevoEstado);
    }

    /**
     * Restablece la contraseña de un usuario (para el módulo de encargados).
     * Podrías usar una contraseña temporal o la que pase la UI.
     */
    public void restablecerContrasena(int idUsuario, String nuevaContrasena, Usuario admin) {
        if (admin == null || !admin.esAdministrador()) {
            throw new SecurityException("Solo un administrador puede restablecer contraseñas");
        }

        usuarioRepository.updatePassword(idUsuario, nuevaContrasena);
    }

    // ----------- CONSULTAS -----------

    public List<Usuario> obtenerTodosLosUsuarios() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarUsuarioPorId(int idUsuario) {
        return usuarioRepository.findById(idUsuario);
    }

    public Usuario buscarUsuarioPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo);
    }

    public List<Usuario> buscarUsuariosPorNombre(String nombreParcial) {
        return usuarioRepository.findByNombreLike(nombreParcial);
    }

    public long contarUsuariosActivos() {
        return usuarioRepository.countActivos();
    }
    
    
}
