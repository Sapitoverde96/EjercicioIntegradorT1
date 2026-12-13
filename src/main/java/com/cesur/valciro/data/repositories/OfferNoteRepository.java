package com.cesur.valciro.data.repositories;

import com.cesur.valciro.business.models.OfferNote;
import jakarta.persistence.EntityManager;

import java.util.List;

/**
 * Repositorio Hibernate para gestionar las notas de las ofertas.
 */
public class OfferNoteRepository {

    /**
     * Recupera las notas de una oferta, de la más reciente a la más antigua.
     */
    public List<OfferNote> findByOfferId(
            EntityManager entityManager, Long offerId) {

        return entityManager.createQuery(
                        "SELECT n FROM OfferNote n " +
                                "WHERE n.offer.id = :offerId " +
                                "ORDER BY n.date DESC, n.id DESC",
                        OfferNote.class
                )
                .setParameter("offerId", offerId)
                .getResultList();
    }

    /**
     * Busca una nota por su identificador.
     */
    public OfferNote findById(
            EntityManager entityManager, Long id) {

        return entityManager.find(OfferNote.class, id);
    }

    /**
     * Guarda o actualiza una nota.
     */
    public OfferNote save(
            EntityManager entityManager, OfferNote note) {

        if (note.getId() == null) {

            entityManager.persist(note);
            return note;

        } else {

            return entityManager.merge(note);
        }
    }

    /**
     * Elimina una nota existente.
     */
    public void delete(
            EntityManager entityManager, OfferNote note) {

        entityManager.remove(note);
    }
}
