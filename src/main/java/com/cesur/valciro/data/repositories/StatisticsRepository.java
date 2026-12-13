package com.cesur.valciro.data.repositories;

import com.cesur.valciro.business.models.Company;
import com.cesur.valciro.business.models.Offer;
import jakarta.persistence.EntityManager;

import java.util.List;

/**
 * Recupera los datos necesarios para las estadísticas.
 */
public class StatisticsRepository {

    public List<Offer> findAllOffers(
            EntityManager entityManager) {

        return entityManager.createQuery(
                "SELECT o FROM Offer o",
                Offer.class
        ).getResultList();
    }

    public List<Company> findAllCompanies(
            EntityManager entityManager) {

        return entityManager.createQuery(
                "SELECT c FROM Company c ORDER BY c.name",
                Company.class
        ).getResultList();
    }
}