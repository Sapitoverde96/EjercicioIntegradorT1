package com.cesur.valciro.data.repositories;

import com.cesur.valciro.business.models.Interview;
import jakarta.persistence.EntityManager;

import java.util.List;

/**
 * Repositorio Hibernate para gestionar entrevistas.
 */
public class InterviewRepository {

    /**
     * Recupera todas las entrevistas.
     */
    public List<Interview> findAll(EntityManager entityManager) {

        return entityManager.createQuery(
                "SELECT i FROM Interview i " +
                        "ORDER BY i.date ASC, i.id ASC",
                Interview.class
        ).getResultList();
    }

    /**
     * Recupera el historial de entrevistas de una candidatura.
     */
    public List<Interview> findByOfferId(
            EntityManager entityManager, Long offerId) {

        return entityManager.createQuery(
                        "SELECT i FROM Interview i " +
                                "WHERE i.offer.id = :offerId " +
                                "ORDER BY i.date ASC, i.id ASC",
                        Interview.class
                )
                .setParameter("offerId", offerId)
                .getResultList();
    }

    /**
     * Busca una entrevista por su identificador.
     */
    public Interview findById(
            EntityManager entityManager, Long id) {

        return entityManager.find(Interview.class, id);
    }

    /**
     * Guarda o actualiza una entrevista.
     */
    public Interview save(
            EntityManager entityManager, Interview interview) {

        if (interview.getId() == null) {

            entityManager.persist(interview);
            return interview;

        } else {

            return entityManager.merge(interview);
        }
    }

    /**
     * Elimina una entrevista existente.
     */
    public void delete(
            EntityManager entityManager, Interview interview) {

        entityManager.remove(interview);
    }
}