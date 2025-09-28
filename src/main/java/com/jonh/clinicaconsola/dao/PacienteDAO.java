package com.jonh.clinicaconsola.dao;

import com.jonh.clinicaconsola.model.Paciente;
import jakarta.persistence.*;

import java.util.List;

public class PacienteDAO {

    private final EntityManagerFactory emf = Persistence.createEntityManagerFactory("clinicaPU");

    public void crear(Paciente paciente) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        em.persist(paciente);
        em.getTransaction().commit();
        em.close();
    }

    public void editar(Paciente paciente) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        em.merge(paciente);
        em.getTransaction().commit();
        em.close();
    }

    public void eliminar(Paciente paciente) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        Paciente p = em.find(Paciente.class, paciente.getId());
        if (p != null) em.remove(p);
        em.getTransaction().commit();
        em.close();
    }

    public Paciente buscarPorId(Long id) {
        EntityManager em = emf.createEntityManager();
        Paciente p = em.find(Paciente.class, id);
        em.close();
        return p;
    }

    public List<Paciente> listar() {
        EntityManager em = emf.createEntityManager();
        List<Paciente> pacientes = em.createQuery("FROM Paciente", Paciente.class).getResultList();
        em.close();
        return pacientes;
    }

    public Paciente buscarPorDPI(String dpi) {
        EntityManager em = emf.createEntityManager();
        TypedQuery<Paciente> q = em.createQuery("FROM Paciente p WHERE p.dpi = :dpi", Paciente.class);
        q.setParameter("dpi", dpi);
        List<Paciente> result = q.getResultList();
        em.close();
        return result.isEmpty() ? null : result.get(0);
    }
}
