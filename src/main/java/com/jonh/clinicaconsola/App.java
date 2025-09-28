package com.jonh.clinicaconsola;

import com.jonh.clinicaconsola.dao.*;
import com.jonh.clinicaconsola.model.*;
import com.jonh.clinicaconsola.model.enums.EstadoCita;
import com.jonh.clinicaconsola.model.enums.Especialidad;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class App {

    private static final Scanner sc = new Scanner(System.in);

    private static final PacienteDAO pacienteDAO = new PacienteDAO();
    private static final MedicoDAO medicoDAO = new MedicoDAO();
    private static final HistorialMedicoDAO historialDAO = new HistorialMedicoDAO();
    private static final CitaDAO citaDAO = new CitaDAO();

    public static void main(String[] args) {

        while (true) {
            System.out.println("\n--- Menú Clínica ---");
            System.out.println("1. Registrar paciente");
            System.out.println("2. Crear/editar historial médico");
            System.out.println("3. Registrar médico");
            System.out.println("4. Agendar cita");
            System.out.println("5. Cambiar estado de una cita");
            System.out.println("6. Consultas");
            System.out.println("7. Eliminar");
            System.out.println("8. Salir");
            System.out.print("Seleccione opción: ");

            String opcion = sc.nextLine();

            switch (opcion) {
                case "1" -> registrarPaciente();
                case "2" -> crearEditarHistorial();
                case "3" -> registrarMedico();
                case "4" -> agendarCita();
                case "5" -> cambiarEstadoCita();
                case "6" -> menuConsultas();
                case "7" -> menuEliminar();
                case "8" -> {
                    System.out.println("Saliendo...");
                    return;
                }
                default -> System.out.println("Opción inválida.");
            }
        }
    }

    // ------------------- OPCIONES -------------------

    private static void registrarPaciente() {
        System.out.println("\n--- Registrar Paciente ---");
        System.out.print("Nombre: "); String nombre = sc.nextLine();
        System.out.print("DPI: "); String dpi = sc.nextLine();

        LocalDate fecha = null;
        while (fecha == null) {
            System.out.print("Fecha de nacimiento (yyyy-MM-dd): ");
            String fechaStr = sc.nextLine();
            try {
                fecha = LocalDate.parse(fechaStr);
            } catch (DateTimeParseException e) {
                System.out.println("Formato inválido. Intente de nuevo.");
            }
        }

        System.out.print("Teléfono: "); String tel = sc.nextLine();
        System.out.print("Email: "); String email = sc.nextLine();

        if (pacienteDAO.buscarPorDPI(dpi) != null) {
            System.out.println("Error: DPI ya registrado.");
            return;
        }

        Paciente p = new Paciente();
        p.setNombre(nombre);
        p.setDpi(dpi);
        p.setFechaNacimiento(fecha);
        p.setTelefono(tel);
        p.setEmail(email);

        pacienteDAO.crear(p);
        System.out.println("Paciente registrado con éxito.");
    }
    private static void crearEditarHistorial() {
        System.out.println("\n--- Crear/Editar Historial Médico ---");
        System.out.print("DPI del paciente: ");
        String dpi = sc.nextLine();

        // Buscar paciente existente
        Paciente p = pacienteDAO.buscarPorDPI(dpi);
        if (p == null) {
            System.out.println("Paciente no encontrado.");
            return;
        }

        // Traer historial existente
        HistorialMedico h = historialDAO.buscarPorPaciente(p);

        if (h == null) {
            // No existe historial, crear uno nuevo
            h = new HistorialMedico();

            System.out.print("Alergias: ");
            h.setAlergias(sc.nextLine());

            System.out.print("Antecedentes: ");
            h.setAntecedentes(sc.nextLine());

            System.out.print("Observaciones: ");
            h.setObservaciones(sc.nextLine());

            // ⚠️ Asignar paciente gestionado antes de guardar
            h.setPaciente(p);
            historialDAO.guardar(h);


            // Asignar historial al paciente para cascada futura
            p.setHistorialMedico(h);
            pacienteDAO.editar(p);

            System.out.println("Historial médico creado con éxito.");
        } else {
            // Editar historial existente
            System.out.print("Alergias (" + h.getAlergias() + "): ");
            String alergias = sc.nextLine();
            if (!alergias.isBlank()) h.setAlergias(alergias);

            System.out.print("Antecedentes (" + h.getAntecedentes() + "): ");
            String antecedentes = sc.nextLine();
            if (!antecedentes.isBlank()) h.setAntecedentes(antecedentes);

            System.out.print("Observaciones (" + h.getObservaciones() + "): ");
            String observaciones = sc.nextLine();
            if (!observaciones.isBlank()) h.setObservaciones(observaciones);

            // Guardar cambios usando DAO
            historialDAO.guardar(h);
            System.out.println("Historial médico actualizado con éxito.");
        }
    }





    private static void registrarMedico() {
        System.out.println("\n--- Registrar Médico ---");
        System.out.print("Nombre: "); String nombre = sc.nextLine();
        System.out.print("Colegiado: "); String colegiado = sc.nextLine();

        if (medicoDAO.buscarPorColegiado(colegiado) != null) {
            System.out.println("Error: Colegiado ya registrado.");
            return;
        }

        System.out.println("Especialidades:");
        for (Especialidad e : Especialidad.values()) System.out.println("- " + e);

        Especialidad especialidadSeleccionada = null;
        while (especialidadSeleccionada == null) {
            System.out.print("Elija especialidad: ");
            String esp = sc.nextLine().toUpperCase().trim();
            try {
                especialidadSeleccionada = Especialidad.valueOf(esp);
            } catch (IllegalArgumentException e) {
                System.out.println("Especialidad no válida. Intente de nuevo.");
            }
        }

        System.out.print("Email: "); String email = sc.nextLine();

        Medico m = new Medico();
        m.setNombre(nombre);
        m.setColegiado(colegiado);
        m.setEspecialidad(especialidadSeleccionada);
        m.setEmail(email);

        medicoDAO.crear(m);
        System.out.println("Médico registrado con éxito.");
    }

    private static void agendarCita() {
        System.out.println("\n--- Agendar Cita ---");
        System.out.print("DPI paciente: "); String dpi = sc.nextLine();
        Paciente p = pacienteDAO.buscarPorDPI(dpi);
        if (p == null) { System.out.println("Paciente no encontrado."); return; }

        System.out.print("Colegiado médico: "); String colegiado = sc.nextLine();
        Medico m = medicoDAO.buscarPorColegiado(colegiado);
        if (m == null) { System.out.println("Médico no encontrado."); return; }

        LocalDateTime fechaHora = null;
        while (fechaHora == null) {
            System.out.print("Fecha y hora (yyyy-MM-dd HH:mm): ");
            String fechaStr = sc.nextLine();
            try {
                fechaHora = LocalDateTime.parse(fechaStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                if (fechaHora.isBefore(LocalDateTime.now())) {
                    System.out.println("No se puede agendar en el pasado.");
                    fechaHora = null;
                } else if (citaDAO.existeCitaMedicoEnFecha(m, fechaHora)) {
                    System.out.println("El médico ya tiene cita a esa hora.");
                    fechaHora = null;
                }
            } catch (DateTimeParseException e) {
                System.out.println("Formato inválido. Intente de nuevo.");
            }
        }

        System.out.print("Motivo: "); String motivo = sc.nextLine();

        Cita c = new Cita();
        c.setPaciente(p);
        c.setMedico(m);
        c.setFechaHora(fechaHora);
        c.setMotivo(motivo);
        c.setEstado(EstadoCita.PROGRAMADA);

        citaDAO.crear(c);
        System.out.println("Cita agendada con éxito.");
    }

    private static void cambiarEstadoCita() {
        System.out.println("\n--- Cambiar Estado de Cita ---");
        System.out.print("ID de la cita: ");
        Long idCita = Long.parseLong(sc.nextLine());

        Cita cita = citaDAO.buscarPorId(idCita);

        if (cita == null) {
            System.out.println("Cita no encontrada.");
            return;
        }

        System.out.println("Cita encontrada: " + cita);
        System.out.print("Nuevo estado (PROGRAMADA, ATENDIDA, CANCELADA): ");
        String estadoStr = sc.nextLine().toUpperCase();

        try {
            cita.setEstado(EstadoCita.valueOf(estadoStr));
            citaDAO.editar(cita);
            System.out.println("Estado actualizado correctamente.");
        } catch (IllegalArgumentException e) {
            System.out.println("Estado inválido.");
        }
    }

    private static void menuConsultas() {
        System.out.println("\n--- Consultas ---");
        System.out.println("1. Listar pacientes con sus citas");
        System.out.println("2. Listar médicos con próximas citas");
        System.out.println("3. Buscar citas por rango de fechas");
        System.out.println("4. Ver historial médico de un paciente");
        System.out.print("Seleccione opción: ");
        String op = sc.nextLine();

        switch (op) {
            case "1" -> listarPacientesConCitas();
            case "2" -> listarMedicosConProximasCitas();
            case "3" -> buscarCitasPorRango();
            case "4" -> verHistorialPaciente();
            default -> System.out.println("Opción inválida.");
        }
    }

    private static void listarPacientesConCitas() {
        List<Paciente> pacientes = pacienteDAO.listar();
        for (Paciente p : pacientes) {
            System.out.println("Paciente: " + p.getNombre() + " - DPI: " + p.getDpi());
            List<Cita> citas = citaDAO.listarPorPaciente(p);
            for (Cita c : citas)
                System.out.println("   Cita ID:" + c.getId() + " Médico: " + c.getMedico().getNombre() +
                        " Fecha: " + c.getFechaHora() + " Estado: " + c.getEstado());
        }
    }

    private static void listarMedicosConProximasCitas() {
        List<Medico> medicos = medicoDAO.listar();
        for (Medico m : medicos) {
            System.out.println("Médico: " + m.getNombre() + " - Especialidad: " + m.getEspecialidad());
            List<Cita> citas = citaDAO.listarPorMedico(m);
            for (Cita c : citas)
                System.out.println("   Cita ID:" + c.getId() + " Paciente: " + c.getPaciente().getNombre() +
                        " Fecha: " + c.getFechaHora() + " Estado: " + c.getEstado());
        }
    }

    private static void buscarCitasPorRango() {
        LocalDateTime inicio = null, fin = null;
        while (inicio == null) {
            System.out.print("Fecha inicio (yyyy-MM-dd HH:mm): ");
            try {
                inicio = LocalDateTime.parse(sc.nextLine(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            } catch (DateTimeParseException e) {
                System.out.println("Formato inválido. Intente de nuevo.");
            }
        }
        while (fin == null) {
            System.out.print("Fecha fin (yyyy-MM-dd HH:mm): ");
            try {
                fin = LocalDateTime.parse(sc.nextLine(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            } catch (DateTimeParseException e) {
                System.out.println("Formato inválido. Intente de nuevo.");
            }
        }

        List<Cita> citas = citaDAO.buscarPorRango(inicio, fin);
        for (Cita c : citas)
            System.out.println("Cita ID:" + c.getId() + " Paciente: " + c.getPaciente().getNombre() +
                    " Médico: " + c.getMedico().getNombre() + " Fecha: " + c.getFechaHora() +
                    " Estado: " + c.getEstado());
    }

    private static void verHistorialPaciente() {
        System.out.print("DPI del paciente: "); String dpi = sc.nextLine();
        Paciente p = pacienteDAO.buscarPorDPI(dpi);
        if (p == null) { System.out.println("Paciente no encontrado."); return; }
        HistorialMedico h = historialDAO.buscarPorPaciente(p);
        if (h == null) System.out.println("No tiene historial médico.");
        else {
            System.out.println("Alergias: " + h.getAlergias());
            System.out.println("Antecedentes: " + h.getAntecedentes());
            System.out.println("Observaciones: " + h.getObservaciones());
        }
    }

    private static void menuEliminar() {
        System.out.println("\n--- Eliminar ---");
        System.out.println("1. Eliminar cita");
        System.out.println("2. Eliminar paciente");
        System.out.print("Seleccione opción: ");
        String op = sc.nextLine();
        switch (op) {
            case "1" -> eliminarCita();
            case "2" -> eliminarPaciente();
            default -> System.out.println("Opción inválida.");
        }
    }

    private static void eliminarCita() {
        System.out.print("ID de la cita: ");
        Long id = Long.parseLong(sc.nextLine());

        Cita c = citaDAO.buscarPorId(id); // buscar directamente por ID
        if (c == null) {
            System.out.println("Cita no encontrada.");
            return;
        }

        citaDAO.eliminarPorId(id);
        System.out.println("Cita eliminada con éxito.");
    }


    private static void eliminarPaciente() {
        System.out.print("DPI del paciente: "); String dpi = sc.nextLine();
        Paciente p = pacienteDAO.buscarPorDPI(dpi);
        if (p == null) { System.out.println("Paciente no encontrado."); return; }
        pacienteDAO.eliminar(p);
        System.out.println("Paciente eliminado (y cascada historial).");
    }
}
