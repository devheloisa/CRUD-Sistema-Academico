package br.com.seuapp.crud_sistema_academico.dao;

import br.com.seuapp.crud_sistema_academico.model.Turma;
import br.com.seuapp.crud_sistema_academico.utils.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class TurmaDAO {

    public void create(Turma obj) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(obj);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public void update(Turma obj) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(obj);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public void delete(Turma obj) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Turma gerenciado = em.merge(obj);
            em.remove(gerenciado);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public Turma findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Turma.class, id);
        } finally {
            em.close();
        }
    }

    public List<Turma> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Turma> q =
                    em.createQuery("SELECT t FROM Turma t", Turma.class);
            return q.getResultList();
        } finally {
            em.close();
        }
    }
}
