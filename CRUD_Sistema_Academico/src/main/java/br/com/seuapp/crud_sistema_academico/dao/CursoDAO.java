package br.com.seuapp.crud_sistema_academico.dao;

import br.com.seuapp.crud_sistema_academico.model.Curso;
import br.com.seuapp.crud_sistema_academico.utils.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class CursoDAO {

    public void create(Curso obj) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(obj);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public void update(Curso obj) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(obj);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public void delete(Curso obj) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Curso gerenciado = em.merge(obj);
            em.remove(gerenciado);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public Curso findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Curso.class, id);
        } finally {
            em.close();
        }
    }

    public List<Curso> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Curso> q =
                    em.createQuery("SELECT c FROM Curso c", Curso.class);
            return q.getResultList();
        } finally {
            em.close();
        }
    }
}
