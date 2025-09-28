package com.jonh.clinicaconsola.dao;

import com.jonh.clinicaconsola.model.Medico;
import jakarta.persistence.*;

import java.util.List;

public class MedicoDAO {
    private final EntityManagerFactory emf = Persistence.createEntityManagerFactory("clinicaPU");

    public void crear(Medico medico) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        em.persist(medico);
        em.getTransaction().commit();
        em.close();
    }

    public void editar(Medico medico) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        em.merge(medico);
        em.getTransaction().commit();
        em.close();
    }

    public void eliminar(Medico medico) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        Medico m = em.find(Medico.class, medico.getId());
        if (m != null) em.remove(m);
        em.getTransaction().commit();
        em.close();
    }

    public Medico buscarPorId(Long id) {
        EntityManager em = emf.createEntityManager();
        Medico m = em.find(Medico.class, id);
        em.close();
        return m;
    }

    public Medico buscarPorColegiado(String colegiado) {
        EntityManager em = emf.createEntityManager();
        TypedQuery<Medico> q = em.createQuery("FROM Medico m WHERE m.colegiado = :colegiado", Medico.class);
        q.setParameter("colegiado", colegiado);
        List<Medico> result = q.getResultList();
        em.close();
        return result.isEmpty() ? null : result.get(0);
    }

    public List<Medico> listar() {
        EntityManager em = emf.createEntityManager();
        List<Medico> medicos = em.createQuery("FROM Medico", Medico.class).getResultList();
        em.close();
        return medicos;
    }
}
