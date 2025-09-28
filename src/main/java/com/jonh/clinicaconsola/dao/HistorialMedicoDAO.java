package com.jonh.clinicaconsola.dao;

import com.jonh.clinicaconsola.model.HistorialMedico;
import com.jonh.clinicaconsola.model.Paciente;
import jakarta.persistence.*;

public class HistorialMedicoDAO {

    private final EntityManagerFactory emf = Persistence.createEntityManagerFactory("clinicaPU");

    // Crear o actualizar historial
    public void guardar(HistorialMedico historial) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            // Traer paciente gestionado
            Paciente pacienteGestionado = em.find(Paciente.class, historial.getPaciente().getId());
            if (pacienteGestionado == null) {
                throw new IllegalArgumentException("El paciente no existe en la base de datos");
            }

            // Asignar paciente gestionado al historial
            historial.setPaciente(pacienteGestionado);

            // Persist o merge según corresponda
            if (buscarPorPaciente(pacienteGestionado) == null) {
                em.persist(historial); // nuevo historial
            } else {
                em.merge(historial);   // historial existente
            }

            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    // Buscar historial por paciente
    public HistorialMedico buscarPorPaciente(Paciente paciente) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<HistorialMedico> q = em.createQuery(
                    "FROM HistorialMedico h WHERE h.paciente.id = :id", HistorialMedico.class
            );
            q.setParameter("id", paciente.getId());
            return q.getResultStream().findFirst().orElse(null);
        } finally {
            em.close();
        }
    }

    // Eliminar historial
    public void eliminar(HistorialMedico historial) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            HistorialMedico h = em.merge(historial); // asegurar que esté gestionado
            em.remove(h);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}
