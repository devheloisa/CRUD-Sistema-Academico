package br.com.seuapp.crud_sistema_academico.utils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JPAUtil {

    private static final EntityManagerFactory emf =
            Persistence.createEntityManagerFactory("UN-FACULDADE");

    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }
}
