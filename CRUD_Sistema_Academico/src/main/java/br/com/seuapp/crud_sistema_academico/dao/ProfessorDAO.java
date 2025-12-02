package br.com.seuapp.crud_sistema_academico.dao;

import br.com.seuapp.crud_sistema_academico.model.Professor;
import br.com.seuapp.crud_sistema_academico.utils.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class ProfessorDAO {

    public void create(Professor obj) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(obj);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public void update(Professor obj) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(obj);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public void delete(Professor obj) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Professor gerenciado = em.merge(obj);
            em.remove(gerenciado);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public Professor findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Professor.class, id);
        } finally {
            em.close();
        }
    }

    public List<Professor> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Professor> q =
                    em.createQuery("SELECT p FROM Professor p", Professor.class);
            return q.getResultList();
        } finally {
            em.close();
        }
    }
}
