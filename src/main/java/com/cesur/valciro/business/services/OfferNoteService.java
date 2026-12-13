package com.cesur.valciro.business.services;

import com.cesur.valciro.business.models.Offer;
import com.cesur.valciro.business.models.OfferNote;
import com.cesur.valciro.data.repositories.OfferNoteRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.function.Function;

/**
 * Servicio para gestionar las notas de las ofertas y sus transacciones.
 */
public class OfferNoteService {

    private static final int MAX_CONTENT_LENGTH = 500;

    private final SessionFactory sessionFactory;
    private final OfferNoteRepository repository;

    public OfferNoteService(
            SessionFactory sessionFactory,
            OfferNoteRepository repository) {

        this.sessionFactory = sessionFactory;
        this.repository = repository;
    }

    /**
     * Recupera las notas de una oferta, de la más reciente a la más antigua.
     */
    public List<OfferNote> findByOfferId(Long offerId) {

        if (offerId == null) {
            throw new IllegalArgumentException(
                    "El identificador de la oferta es obligatorio.");
        }

        return inTransaction(entityManager ->
                repository.findByOfferId(entityManager, offerId));
    }

    /**
     * Guarda o actualiza una nota.
     */
    public OfferNote save(OfferNote note) {

        if (note.getOffer() == null
                || note.getOffer().getId() == null) {

            throw new IllegalArgumentException(
                    "Debes seleccionar una candidatura.");
        }

        if (note.getDate() == null) {
            throw new IllegalArgumentException(
                    "La fecha de la nota es obligatoria.");
        }

        if (note.getContent() == null || note.getContent().isBlank()) {
            throw new IllegalArgumentException(
                    "El texto de la nota es obligatorio.");
        }

        if (note.getContent().length() > MAX_CONTENT_LENGTH) {
            throw new IllegalArgumentException(
                    "La nota no puede superar los "
                            + MAX_CONTENT_LENGTH + " caracteres.");
        }

        return inTransaction(entityManager -> {

            Offer offer = entityManager.find(
                    Offer.class, note.getOffer().getId());

            if (offer == null) {
                throw new IllegalArgumentException(
                        "La candidatura no existe.");
            }

            if (note.getId() != null
                    && repository.findById(entityManager, note.getId()) == null) {

                throw new IllegalArgumentException(
                        "La nota no existe.");
            }

            note.setOffer(offer);

            return repository.save(entityManager, note);
        });
    }

    /**
     * Elimina una nota por su identificador.
     */
    public void deleteById(Long id) {

        inTransaction(entityManager -> {

            OfferNote note = repository.findById(entityManager, id);

            if (note == null) {
                throw new IllegalArgumentException(
                        "La nota no existe.");
            }

            repository.delete(entityManager, note);

            return null;
        });
    }

    private <T> T inTransaction(Function<EntityManager, T> action) {

        try (EntityManager entityManager =
                     sessionFactory.createEntityManager()) {

            EntityTransaction transaction =
                    entityManager.getTransaction();

            transaction.begin();

            try {

                T result = action.apply(entityManager);

                transaction.commit();

                return result;

            } catch (RuntimeException exception) {

                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw exception;
            }
        }
    }
}
