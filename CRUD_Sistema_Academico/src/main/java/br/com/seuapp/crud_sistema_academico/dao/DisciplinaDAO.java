package br.com.seuapp.crud_sistema_academico.dao;

import br.com.seuapp.crud_sistema_academico.model.Disciplina;
import br.com.seuapp.crud_sistema_academico.utils.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class DisciplinaDAO {

    public void create(Disciplina obj) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(obj);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public void update(Disciplina obj) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(obj);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public void delete(Disciplina obj) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Disciplina gerenciado = em.merge(obj);
            em.remove(gerenciado);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public Disciplina findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Disciplina.class, id);
        } finally {
            em.close();
        }
    }

    public List<Disciplina> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Disciplina> q =
                    em.createQuery("SELECT d FROM Disciplina d", Disciplina.class);
            return q.getResultList();
        } finally {
            em.close();
        }
    }
}
