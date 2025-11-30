package com.bibliotecadonbosco.services;

import com.bibliotecadonbosco.entities.Prestamo;
import com.bibliotecadonbosco.entities.Usuario;
import com.bibliotecadonbosco.repository.PrestamoRepository;
import com.bibliotecadonbosco.repository.DatabaseConnection;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class MoraService {

    private final PrestamoRepository prestamoRepository;
    private final PrestamoService prestamoService;
    private final UsuarioService usuarioService;

    public MoraService(PrestamoService prestamoService, UsuarioService usuarioService) {
        this.prestamoRepository = new PrestamoRepository();
        this.prestamoService = prestamoService;
        this.usuarioService = usuarioService;
    }

    // ==== Consultas básicas usadas por MoraPanel ====

    public List<Prestamo> obtenerPrestamosConMora() {
        return prestamoRepository.findPrestamosConMora();
    }

    public double calcularTotalMoraUsuario(Usuario usuario) {
        if (usuario == null) return 0.0;
        return prestamoRepository.sumMoraUsuario(usuario.getIdUsuario());
    }

    public double calcularTotalMoraSistema() {
        return prestamoRepository.sumMoraSistema();
    }

    // ==== Cálculo masivo usando procedimiento almacenado (opcional) ====

    public void calcularMoraParaTodosLosPrestamos() {
        // Si creaste el SP `calcular_moras_automaticas` en MySQL/MariaDB
        String sql = "{CALL calcular_moras_automaticas()}";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.execute();
            System.out.println("✅ Moras recalculadas mediante SP");

        } catch (SQLException e) {
            System.err.println("❌ Error al ejecutar SP de moras: " + e.getMessage());
            throw new RuntimeException("Error al calcular moras", e);
        }
    }

    // ==== Registro de pagos de mora ====

    /**
     * Registra un pago de mora distribuyendo el monto entre los préstamos con mora
     * del usuario, de los más antiguos a los más recientes.
     *
     * @return monto de mora restante después del pago
     */
    public double registrarPagoMora(Usuario usuario, double montoPago) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario requerido para registrar pago");
        }
        if (montoPago <= 0) {
            throw new IllegalArgumentException("El monto de pago debe ser mayor a cero");
        }

        List<Prestamo> prestamosConMora = prestamoRepository
                .findByUsuario(usuario.getIdUsuario(), true);

        // Filtrar solo los que realmente tienen mora
        prestamosConMora.removeIf(p -> p.getMoraAcumulada() <= 0);

        // Ordenar por fecha de préstamo (más viejo primero)
        prestamosConMora.sort((a, b) ->
                a.getFechaPrestamo().compareTo(b.getFechaPrestamo()));

        double restante = montoPago;

        for (Prestamo p : prestamosConMora) {
            if (restante <= 0) break;

            double mora = p.getMoraAcumulada();
            if (mora <= 0) continue;

            if (restante >= mora) {
                // Se paga toda la mora de este préstamo
                restante -= mora;
                p.setMoraAcumulada(0.0);
                // Si ya fue devuelto, podemos marcarlo como DEVUELTO sin mora
                if (p.estaDevuelto() || p.getFechaDevolucionReal() != null) {
                    p.setEstado(Prestamo.DEVUELTO);
                }
            } else {
                // Se paga parcialmente
                p.setMoraAcumulada(mora - restante);
                restante = 0;
            }

            prestamoRepository.update(p);
        }

        double totalMoraDespues = prestamoRepository.sumMoraUsuario(usuario.getIdUsuario());
        return totalMoraDespues;
    }

    // ==== Bloqueo / desbloqueo de usuarios por mora ====

    public boolean bloquearUsuarioPorMora(Usuario usuario) {
        if (usuario == null) return false;

        double mora = calcularTotalMoraUsuario(usuario);
        if (mora <= 0) {
            return false; // No tiene mora
        }

        if ("BLOQUEADO".equals(usuario.getEstadoCuenta())) {
            return false; // Ya está bloqueado
        }

        Usuario admin = usuarioService.getUsuarioAutenticado();
        if (admin == null || !admin.esAdministrador()) {
            throw new IllegalStateException("Solo un administrador puede bloquear usuarios");
        }

        usuarioService.cambiarEstadoCuenta(usuario.getIdUsuario(), "BLOQUEADO", admin);
        usuario.setEstadoCuenta("BLOQUEADO");
        return true;
    }

    public boolean desbloquearUsuario(Usuario usuario) {
        if (usuario == null) return false;

        double mora = calcularTotalMoraUsuario(usuario);
        if (mora > 0) {
            // No se puede desbloquear si todavía debe
            return false;
        }

        if (!"BLOQUEADO".equals(usuario.getEstadoCuenta())) {
            return false; // No está bloqueado
        }

        Usuario admin = usuarioService.getUsuarioAutenticado();
        if (admin == null || !admin.esAdministrador()) {
            throw new IllegalStateException("Solo un administrador puede desbloquear usuarios");
        }

        usuarioService.cambiarEstadoCuenta(usuario.getIdUsuario(), "ACTIVO", admin);
        usuario.setEstadoCuenta("ACTIVO");
        return true;
    }

    // ==== Métodos de “reporte” simples (para consola) ====

    public void mostrarConfiguraciones() {
        // Aquí podrías usar ConfiguracionRepository para listar la mora diaria, límites, etc.
        System.out.println("🔧 (TODO) Mostrar configuraciones de moras");
    }

    public void mostrarEstadisticas() {
        double totalMora = calcularTotalMoraSistema();
        List<Prestamo> conMora = obtenerPrestamosConMora();
        long usuariosConMora = conMora.stream()
                .map(Prestamo::getUsuario)
                .distinct()
                .count();

        System.out.println("=== ESTADISTICAS DE MORAS ===");
        System.out.println("Total Mora Sistema: $" + String.format("%.2f", totalMora));
        System.out.println("Usuarios con Mora: " + usuariosConMora);
        System.out.println("Prestamos con Mora: " + conMora.size());
        System.out.println("=============================");
    }
    
        // ==== Reportes detallados de moras (para consola) ====

    /**
     * Genera un reporte de todos los préstamos con mora.
     * Por ahora escribe el reporte en la consola (System.out).
     */
    public void generarReporteMoras() {
        List<Prestamo> prestamosConMora = obtenerPrestamosConMora();

        System.out.println("\n========== REPORTE DE MORAS ==========");
        if (prestamosConMora.isEmpty()) {
            System.out.println("No hay prestamos con mora.");
        } else {
            for (Prestamo p : prestamosConMora) {
                Usuario u = p.getUsuario();
                System.out.printf(
                    "Prestamo #%d | Usuario: %s (%s) | Ejemplar: %s | Documento: %s | " +
                    "Mora: $%.2f | Estado: %s | F. Prestamo: %s | F. Devolucion Prevista: %s | F. Devolucion Real: %s%n",
                    p.getIdPrestamo(),
                    u != null ? u.getNombreCompleto() : "N/A",
                    u != null ? u.getCorreo() : "N/A",
                    p.getEjemplar() != null ? p.getEjemplar().getCodigoEjemplar() : "N/A",
                    (p.getEjemplar() != null && p.getEjemplar().getDocumento() != null)
                        ? p.getEjemplar().getDocumento().getTitulo() : "N/A",
                    p.getMoraAcumulada(),
                    p.getEstado(),
                    p.getFechaPrestamo(),
                    p.getFechaDevolucionPrevista(),
                    p.getFechaDevolucionReal() != null ? p.getFechaDevolucionReal() : "Pendiente"
                );
            }
        }
        System.out.println("======================================\n");
    }

    /**
     * Genera un reporte de los usuarios con mayor mora acumulada.
     * Muestra el TOP N en consola.
     */
    public void generarReporteTopMorosos() {
        List<Prestamo> prestamosConMora = obtenerPrestamosConMora();

        // Agrupar mora por usuario
        java.util.Map<Usuario, Double> moraPorUsuario = new java.util.HashMap<>();

        for (Prestamo p : prestamosConMora) {
            Usuario u = p.getUsuario();
            if (u == null) continue;

            double actual = moraPorUsuario.getOrDefault(u, 0.0);
            moraPorUsuario.put(u, actual + p.getMoraAcumulada());
        }

        // Ordenar por mora descendente
        java.util.List<java.util.Map.Entry<Usuario, Double>> lista =
                new java.util.ArrayList<>(moraPorUsuario.entrySet());

        lista.sort((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()));

        int TOP = 10; // puedes cambiar a el número que quieras mostrar

        System.out.println("\n====== TOP " + TOP + " USUARIOS MOROSOS ======");
        if (lista.isEmpty()) {
            System.out.println("No hay usuarios con mora.");
        } else {
            int pos = 1;
            for (java.util.Map.Entry<Usuario, Double> entry : lista) {
                if (pos > TOP) break;
                Usuario u = entry.getKey();
                double totalMora = entry.getValue();

                System.out.printf(
                    "%d) %s (%s) | Tipo: %s | Estado: %s | Mora total: $%.2f%n",
                    pos++,
                    u.getNombreCompleto(),
                    u.getCorreo(),
                    u.getTipoUsuario(),
                    u.getEstadoCuenta(),
                    totalMora
                );
            }
        }
        System.out.println("======================================\n");
    }

}
