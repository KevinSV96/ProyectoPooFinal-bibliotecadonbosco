package com.bibliotecadonbosco.services;

import com.bibliotecadonbosco.entities.Prestamo;
import com.bibliotecadonbosco.entities.Usuario;
import com.bibliotecadonbosco.entities.Ejemplar;
import com.bibliotecadonbosco.repository.PrestamoRepository;
import com.bibliotecadonbosco.repository.EjemplarRepository;

import java.util.List;

public class PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final EjemplarRepository ejemplarRepository;

    public PrestamoService() {
        this.prestamoRepository = new PrestamoRepository();
        this.ejemplarRepository = new EjemplarRepository();
    }

    public Prestamo realizarPrestamo(Ejemplar ejemplar, Usuario usuario) {
        if (usuario == null || ejemplar == null) {
            throw new IllegalArgumentException("Usuario y ejemplar son obligatorios");
        }

        if (!usuario.puedePrestar()) {
            throw new IllegalStateException("El usuario no puede realizar préstamos (estado o mora)");
        }

        long prestamosActivos = contarPrestamosActivos(usuario);
        if (prestamosActivos >= usuario.obtenerLimitePrestamos()) {
            throw new IllegalStateException("El usuario ha alcanzado su límite de préstamos");
        }

        if (!ejemplar.estaDisponible()) {
            throw new IllegalStateException("El ejemplar no está disponible para préstamo");
        }

        // Crear entidad de dominio (esto ya calcula fechaDevolucionPrevista)
        Prestamo prestamo = new Prestamo(ejemplar, usuario);

        // Guardar en BD
        prestamo = prestamoRepository.save(prestamo);

        // Actualizar estado del ejemplar en BD
        ejemplarRepository.updateStatus(ejemplar.getIdEjemplar(), ejemplar.getEstado());

        return prestamo;
    }

    public Prestamo buscarPrestamoPorId(int idPrestamo) {
        return prestamoRepository.findById(idPrestamo);
    }

    public Prestamo renovarPrestamo(int idPrestamo) {
        Prestamo prestamo = prestamoRepository.findById(idPrestamo);
        if (prestamo == null) {
            throw new IllegalArgumentException("Prestamo no encontrado");
        }

        prestamo.renovar();           // lógica de negocio en la entidad
        prestamoRepository.update(prestamo); // persistir cambios

        return prestamo;
    }

    public Prestamo devolverPrestamo(int idPrestamo) {
        Prestamo prestamo = prestamoRepository.findById(idPrestamo);
        if (prestamo == null) {
            throw new IllegalArgumentException("Prestamo no encontrado");
        }

        // Cambia estado, fecha_devolucion_real y mora en la entidad
        prestamo.devolver();

        // Persistir cambios
        prestamoRepository.update(prestamo);

        // Persistir estado del ejemplar
        if (prestamo.getEjemplar() != null) {
            ejemplarRepository.updateStatus(
                prestamo.getEjemplar().getIdEjemplar(),
                prestamo.getEjemplar().getEstado()
            );
        }

        return prestamo;
    }

    public List<Prestamo> obtenerPrestamosActivos() {
        return prestamoRepository.findActivos();
    }

    public List<Prestamo> obtenerHistorialPrestamosUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario requerido");
        }
        return prestamoRepository.findByUsuario(usuario.getIdUsuario(), true);
    }

    public long contarPrestamosActivos(Usuario usuario) {
        if (usuario == null) {
            return 0;
        }
        return prestamoRepository.countPrestamosActivosUsuario(usuario.getIdUsuario());
    }

    public List<Prestamo> obtenerTodosLosPrestamos() {
        return prestamoRepository.findAll();
    }
    
        /**
     * Muestra estadísticas generales de los préstamos en la consola.
     * Llamado desde PrestamoPanel.mostrarEstadisticas().
     */
 // En PrestamoService.java

public void mostrarEstadisticas() {
    List<Prestamo> prestamos = prestamoRepository.findAll();

    long total = prestamos.size();
    long activos = prestamos.stream().filter(p -> "ACTIVO".equals(p.getEstado())).count();
    long devueltos = prestamos.stream().filter(p -> "DEVUELTO".equals(p.getEstado())).count();
    long vencidos = prestamos.stream().filter(p -> "VENCIDO".equals(p.getEstado())).count();
    long conMora = prestamos.stream().filter(p -> p.getMoraAcumulada() > 0).count();
    double moraTotal = prestamos.stream()
            .mapToDouble(Prestamo::getMoraAcumulada)
            .sum();

    System.out.println("=== ESTADISTICAS DE PRESTAMOS ===");
    System.out.println("Total de prestamos: " + total);
    System.out.println("Activos: " + activos);
    System.out.println("Devueltos: " + devueltos);
    System.out.println("Vencidos: " + vencidos);
    System.out.println("Con mora > 0: " + conMora);
    System.out.println("Mora total acumulada: $" + String.format("%.2f", moraTotal));
    System.out.println("=================================");
}


    public List<Prestamo> obtenerPrestamosPorEstado(String estado) {
    if (estado == null || "Todos".equalsIgnoreCase(estado)) {
        // Reutilizamos lo que ya tienes
        return obtenerTodosLosPrestamos();
    }

    // Normalizamos el texto a MAYÚSCULAS porque en la BD usas ENUM con valores así
    return prestamoRepository.findByEstado(estado.toUpperCase());
}
}
