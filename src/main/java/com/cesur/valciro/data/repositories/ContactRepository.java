package com.cesur.valciro.data.repositories;

import com.cesur.valciro.business.models.Company;
import com.cesur.valciro.business.models.Contact;
import com.cesur.valciro.business.models.Offer;
import jakarta.persistence.EntityManager;

import java.util.List;

/**
 * Repositorio Hibernate de contactos profesionales.
 */
public class ContactRepository {

    public List<Contact> findAll(EntityManager entityManager) {

        return entityManager.createQuery(
                "SELECT c FROM Contact c ORDER BY c.name",
                Contact.class
        ).getResultList();
    }

    public Contact findById(
            EntityManager entityManager, Long id) {

        return entityManager.find(Contact.class, id);
    }

    public List<Company> findAllCompanies(
            EntityManager entityManager) {

        return entityManager.createQuery(
                "SELECT c FROM Company c ORDER BY c.name",
                Company.class
        ).getResultList();
    }

    public List<Offer> findAllOffers(
            EntityManager entityManager) {

        return entityManager.createQuery(
                "SELECT o FROM Offer o ORDER BY o.title",
                Offer.class
        ).getResultList();
    }

    public List<Offer> findLinkedOffers(
            EntityManager entityManager, Long contactId) {

        return entityManager.createQuery(
                        "SELECT o FROM Contact c JOIN c.offers o " +
                                "WHERE c.id = :contactId ORDER BY o.title",
                        Offer.class
                )
                .setParameter("contactId", contactId)
                .getResultList();
    }

    public void save(
            EntityManager entityManager, Contact contact) {

        entityManager.persist(contact);
    }

    public void delete(
            EntityManager entityManager, Contact contact) {

        entityManager.remove(contact);
    }
}