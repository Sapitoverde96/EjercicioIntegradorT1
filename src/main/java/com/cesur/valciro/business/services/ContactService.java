package com.cesur.valciro.business.services;

import com.cesur.valciro.business.models.Company;
import com.cesur.valciro.business.models.Contact;
import com.cesur.valciro.business.models.Offer;
import com.cesur.valciro.data.repositories.ContactRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.hibernate.SessionFactory;

import java.util.List;

/**
 * Servicio de gestión de contactos profesionales.
 */
public class ContactService {

    private final SessionFactory sessionFactory;
    private final ContactRepository repository;

    public ContactService(
            SessionFactory sessionFactory,
            ContactRepository repository) {

        this.sessionFactory = sessionFactory;
        this.repository = repository;
    }

    public record ContactData(
            List<Contact> contacts,
            List<Company> companies,
            List<Offer> offers) {
    }

    /**
     * Recupera los datos necesarios para la pantalla.
     */
    public ContactData loadData() {

        try (EntityManager em =
                     sessionFactory.createEntityManager()) {

            EntityTransaction tx = em.getTransaction();
            tx.begin();

            try {

                ContactData data = new ContactData(
                        repository.findAll(em),
                        repository.findAllCompanies(em),
                        repository.findAllOffers(em)
                );

                tx.commit();

                return data;

            } catch (RuntimeException exception) {

                if (tx.isActive()) {
                    tx.rollback();
                }

                throw exception;
            }
        }
    }

    /**
     * Recupera las ofertas asociadas a un contacto.
     */
    public List<Offer> findLinkedOffers(Long contactId) {

        try (EntityManager em =
                     sessionFactory.createEntityManager()) {

            EntityTransaction tx = em.getTransaction();
            tx.begin();

            try {

                List<Offer> offers =
                        repository.findLinkedOffers(em, contactId);

                tx.commit();

                return offers;

            } catch (RuntimeException exception) {

                if (tx.isActive()) {
                    tx.rollback();
                }

                throw exception;
            }
        }
    }

    /**
     * Valida los datos del contacto.
     */
    private void validate(Contact contact) {

        if (contact.getName() == null
                || contact.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio.");
        }

        if (contact.getEmail() == null
                || contact.getEmail().isBlank()) {
            throw new IllegalArgumentException(
                    "El correo electrónico es obligatorio.");
        }

        if (!contact.getEmail().contains("@")) {
            throw new IllegalArgumentException(
                    "Introduce un correo electrónico válido.");
        }

        if (contact.getCompany() == null
                || contact.getCompany().getId() == null) {
            throw new IllegalArgumentException(
                    "Selecciona una empresa.");
        }

        if (contact.getPosition() == null
                || contact.getPosition().isBlank()) {
            throw new IllegalArgumentException(
                    "El puesto es obligatorio.");
        }

        if (contact.getDate() == null) {
            throw new IllegalArgumentException(
                    "La fecha es obligatoria.");
        }

        if (contact.getName().length() > 80
                || contact.getPosition().length() > 80
                || contact.getEmail().length() > 120
                || (contact.getPhone() != null
                && contact.getPhone().length() > 30)
                || (contact.getNotes() != null
                && contact.getNotes().length() > 255)) {

            throw new IllegalArgumentException(
                    "Uno de los campos supera la longitud permitida.");
        }
    }

    /**
     * Crea o actualiza un contacto.
     */
    public void save(Contact contact) {

        validate(contact);

        try (EntityManager em =
                     sessionFactory.createEntityManager()) {

            EntityTransaction tx = em.getTransaction();
            tx.begin();

            try {

                Company company = em.find(
                        Company.class,
                        contact.getCompany().getId()
                );

                if (company == null) {
                    throw new IllegalArgumentException(
                            "La empresa seleccionada no existe.");
                }

                Contact managed;

                if (contact.getId() == null) {

                    managed = new Contact();

                } else {

                    managed = repository.findById(
                            em, contact.getId());

                    if (managed == null) {
                        throw new IllegalArgumentException(
                                "El contacto no existe.");
                    }
                }

                managed.setName(contact.getName());
                managed.setEmail(contact.getEmail());
                managed.setPhone(contact.getPhone());
                managed.setCompany(company);
                managed.setPosition(contact.getPosition());
                managed.setDate(contact.getDate());
                managed.setNotes(contact.getNotes());

                if (managed.getId() == null) {
                    repository.save(em, managed);
                }

                tx.commit();

            } catch (RuntimeException exception) {

                if (tx.isActive()) {
                    tx.rollback();
                }

                throw exception;
            }
        }
    }

    /**
     * Elimina un contacto.
     */
    public void deleteById(Long id) {

        try (EntityManager em =
                     sessionFactory.createEntityManager()) {

            EntityTransaction tx = em.getTransaction();
            tx.begin();

            try {

                Contact contact = repository.findById(em, id);

                if (contact == null) {
                    throw new IllegalArgumentException(
                            "El contacto no existe.");
                }

                repository.delete(em, contact);

                tx.commit();

            } catch (RuntimeException exception) {

                if (tx.isActive()) {
                    tx.rollback();
                }

                throw exception;
            }
        }
    }

    /**
     * Vincula o desvincula un contacto de una candidatura.
     */
    public void changeLink(
            Long contactId, Long offerId, boolean link) {

        try (EntityManager em =
                     sessionFactory.createEntityManager()) {

            EntityTransaction tx = em.getTransaction();
            tx.begin();

            try {

                Contact contact =
                        repository.findById(em, contactId);

                Offer offer = em.find(Offer.class, offerId);

                if (contact == null || offer == null) {

                    throw new IllegalArgumentException(
                            "El contacto o la candidatura no existe.");
                }

                boolean alreadyLinked = contact.getOffers()
                        .stream()
                        .anyMatch(o -> o.getId().equals(offerId));

                if (link) {

                    if (alreadyLinked) {

                        throw new IllegalArgumentException(
                                "La candidatura ya está vinculada.");
                    }

                    contact.getOffers().add(offer);
                    offer.getContacts().add(contact);

                } else {

                    if (!alreadyLinked) {

                        throw new IllegalArgumentException(
                                "La candidatura no está vinculada.");
                    }

                    contact.getOffers().remove(offer);
                    offer.getContacts().remove(contact);
                }

                tx.commit();

            } catch (RuntimeException exception) {

                if (tx.isActive()) {
                    tx.rollback();
                }

                throw exception;
            }
        }
    }
}