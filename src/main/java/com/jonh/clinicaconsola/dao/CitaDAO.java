package com.jonh.clinicaconsola.dao;

import com.jonh.clinicaconsola.model.Cita;
import com.jonh.clinicaconsola.model.Medico;
import com.jonh.clinicaconsola.model.Paciente;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;

public class CitaDAO {
    private final EntityManagerFactory emf = Persistence.createEntityManagerFactory("clinicaPU");

    public void crear(Cita cita) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        em.persist(cita);
        em.getTransaction().commit();
        em.close();
    }

    public void editar(Cita cita) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        em.merge(cita);
        em.getTransaction().commit();
        em.close();
    }

    public void eliminarPorId(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Cita cita = em.find(Cita.class, id); // buscar directamente por ID
            if (cita != null) {
                em.remove(cita);
                System.out.println("Cita eliminada con éxito.");
            } else {
                System.out.println("Cita no encontrada con ID: " + id);
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }


    public List<Cita> listarPorPaciente(Paciente paciente) {
        EntityManager em = emf.createEntityManager();
        TypedQuery<Cita> q = em.createQuery(
                "FROM Cita c WHERE c.paciente.id = :id ORDER BY c.fechaHora", Cita.class);
        q.setParameter("id", paciente.getId());
        List<Cita> citas = q.getResultList();
        em.close();
        return citas;
    }

    public List<Cita> listarPorMedico(Medico medico) {
        EntityManager em = emf.createEntityManager();
        TypedQuery<Cita> q = em.createQuery(
                "FROM Cita c WHERE c.medico.id = :id AND c.fechaHora >= :now ORDER BY c.fechaHora", Cita.class);
        q.setParameter("id", medico.getId());
        q.setParameter("now", LocalDateTime.now());
        List<Cita> citas = q.getResultList();
        em.close();
        return citas;
    }

    public List<Cita> buscarPorRango(LocalDateTime inicio, LocalDateTime fin) {
        EntityManager em = emf.createEntityManager();
        TypedQuery<Cita> q = em.createQuery(
                "FROM Cita c WHERE c.fechaHora BETWEEN :inicio AND :fin ORDER BY c.fechaHora", Cita.class);
        q.setParameter("inicio", inicio);
        q.setParameter("fin", fin);
        List<Cita> citas = q.getResultList();
        em.close();
        return citas;
    }

    public boolean existeCitaMedicoEnFecha(Medico medico, LocalDateTime fechaHora) {
        EntityManager em = emf.createEntityManager();
        TypedQuery<Long> q = em.createQuery(
                "SELECT COUNT(c) FROM Cita c WHERE c.medico.id = :id AND c.fechaHora = :fecha", Long.class);
        q.setParameter("id", medico.getId());
        q.setParameter("fecha", fechaHora);
        Long count = q.getSingleResult();
        em.close();
        return count > 0;
    }

    // 🔹 NUEVO MÉTODO: buscar cita directamente por ID
    public Cita buscarPorId(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.find(Cita.class, id);
        } finally {
            em.close();
        }
    }
}
