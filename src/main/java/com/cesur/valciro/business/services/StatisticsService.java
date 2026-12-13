package com.cesur.valciro.business.services;

import com.cesur.valciro.business.models.Company;
import com.cesur.valciro.business.models.Offer;
import com.cesur.valciro.business.models.OfferStatus;
import com.cesur.valciro.data.repositories.StatisticsRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.hibernate.SessionFactory;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Calcula las estadísticas de candidaturas.
 */
public class StatisticsService {

    private final SessionFactory sessionFactory;
    private final StatisticsRepository repository;

    private static final DateTimeFormatter MONTH_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM");

    public StatisticsService(
            SessionFactory sessionFactory,
            StatisticsRepository repository) {

        this.sessionFactory = sessionFactory;
        this.repository = repository;
    }

    /**
     * Fila de estadísticas por empresa o mes.
     */
    public record CountRow(String label, long count) {
    }

    /**
     * Fila de estadísticas por estado.
     */
    public record StatusRow(
            String label,
            long count,
            double percentage) {
    }

    /**
     * Resultado completo de las estadísticas.
     */
    public record Statistics(
            List<CountRow> byCompany,
            List<StatusRow> byStatus,
            List<CountRow> byMonth,
            double successRate,
            long totalOffers) {
    }

    /**
     * Recupera los datos y calcula las estadísticas.
     */
    public Statistics loadStatistics() {

        try (EntityManager entityManager =
                     sessionFactory.createEntityManager()) {

            EntityTransaction transaction =
                    entityManager.getTransaction();

            transaction.begin();

            try {

                List<Offer> offers =
                        repository.findAllOffers(entityManager);

                List<Company> companies =
                        repository.findAllCompanies(entityManager);

                Statistics statistics =
                        calculate(offers, companies);

                transaction.commit();

                return statistics;

            } catch (RuntimeException exception) {

                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw exception;
            }
        }
    }

    /**
     * Calcula las estadísticas a partir de las listas.
     */
    public Statistics calculate(
            List<Offer> offers,
            List<Company> companies) {

        long total = offers.size();

        // Ofertas por empresa
        List<CountRow> byCompany = new ArrayList<>();

        for (Company company : companies) {

            long count = offers.stream()
                    .filter(offer -> offer.getCompany()
                            .getId().equals(company.getId()))
                    .count();

            byCompany.add(
                    new CountRow(company.getName(), count));
        }

        // Ofertas por estado
        List<StatusRow> byStatus = new ArrayList<>();

        for (OfferStatus status : OfferStatus.values()) {

            long count = offers.stream()
                    .filter(offer -> offer.getStatus() == status)
                    .count();

            double percentage = total == 0
                    ? 0
                    : count * 100.0 / total;

            byStatus.add(new StatusRow(
                    status.toString(),
                    count,
                    percentage
            ));
        }

        // Ofertas por mes
        Map<String, Long> monthCounts = new HashMap<>();

        for (Offer offer : offers) {

            String month =
                    offer.getDate().format(MONTH_FORMAT);

            monthCounts.merge(month, 1L, Long::sum);
        }

        List<CountRow> byMonth = new ArrayList<>();

        monthCounts.keySet().stream()
                .sorted()
                .forEach(month -> byMonth.add(
                        new CountRow(
                                month,
                                monthCounts.get(month))
                ));


        long accepted = offers.stream()
                .filter(offer ->
                        offer.getStatus() == OfferStatus.ACCEPTED)
                .count();

        double successRate = total == 0
                ? 0
                : accepted * 100.0 / total;

        return new Statistics(
                byCompany,
                byStatus,
                byMonth,
                successRate,
                total
        );
    }
}