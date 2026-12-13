package com.cesur.valciro.business.services;

import com.cesur.valciro.business.models.Interview;
import com.cesur.valciro.business.models.Offer;
import com.cesur.valciro.data.repositories.InterviewRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.hibernate.SessionFactory;

import java.util.List;

/**
 * Servicio para gestionar las entrevistas y sus transacciones.
 */
public class InterviewService {

    private final SessionFactory sessionFactory;
    private final InterviewRepository repository;

    public InterviewService(
            SessionFactory sessionFactory,
            InterviewRepository repository) {

        this.sessionFactory = sessionFactory;
        this.repository = repository;
    }

    /**
     * Recupera todas las entrevistas.
     */
    public List<Interview> findAll() {

        return loadInterviews(null);
    }

    /**
     * Recupera el historial de una candidatura.
     */
    public List<Interview> findByOfferId(Long offerId) {

        if (offerId == null) {
            throw new IllegalArgumentException(
                    "El identificador de la oferta es obligatorio.");
        }

        return loadInterviews(offerId);
    }

    private List<Interview> loadInterviews(Long offerId) {

        try (EntityManager entityManager =
                     sessionFactory.createEntityManager()) {

            EntityTransaction transaction =
                    entityManager.getTransaction();

            transaction.begin();

            try {

                List<Interview> interviews;

                if (offerId == null) {

                    interviews = repository.findAll(entityManager);

                } else {

                    interviews = repository.findByOfferId(
                            entityManager, offerId);
                }

                transaction.commit();

                return interviews;

            } catch (RuntimeException exception) {

                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw exception;
            }
        }
    }

    /**
     * Guarda o actualiza una entrevista.
     */
    public Interview save(Interview interview) {

        if (interview.getOffer() == null
                || interview.getOffer().getId() == null) {

            throw new IllegalArgumentException(
                    "Debes seleccionar una candidatura.");
        }

        if (interview.getDate() == null
                || interview.getType() == null
                || interview.getOutcome() == null) {

            throw new IllegalArgumentException(
                    "La fecha, el tipo y el resultado son obligatorios.");
        }

        if (interview.getNotes() != null
                && interview.getNotes().length() > 255) {

            throw new IllegalArgumentException(
                    "Las notas no pueden superar los 255 caracteres.");
        }

        try (EntityManager entityManager =
                     sessionFactory.createEntityManager()) {

            EntityTransaction transaction =
                    entityManager.getTransaction();

            transaction.begin();

            try {

                Offer offer = entityManager.find(
                        Offer.class,
                        interview.getOffer().getId());

                if (offer == null) {
                    throw new IllegalArgumentException(
                            "La candidatura no existe.");
                }

                interview.setOffer(offer);

                Interview saved = repository.save(
                        entityManager, interview);

                transaction.commit();

                return saved;

            } catch (RuntimeException exception) {

                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw exception;
            }
        }
    }

    /**
     * Elimina una entrevista por su identificador.
     */
    public void deleteById(Long id) {

        try (EntityManager entityManager =
                     sessionFactory.createEntityManager()) {

            EntityTransaction transaction =
                    entityManager.getTransaction();

            transaction.begin();

            try {

                Interview interview = repository.findById(
                        entityManager, id);

                if (interview == null) {

                    throw new IllegalArgumentException(
                            "La entrevista no existe.");
                }

                repository.delete(entityManager, interview);

                transaction.commit();

            } catch (RuntimeException exception) {

                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw exception;
            }
        }
    }
}