package com.cesur.valciro.business.models;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Candidatura a una oferta de empleo.
 */
@Data
@Entity
@Table(name = "offer")
public class Offer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "link")
    private String link;

    @Column(name = "description")
    private String description;

    @Column(name = "notes")
    private String notes;

    @Column(name = "salary")
    private Double salary;

    public OfferStatus getStatus() {
        return status == null
                ? null
                : OfferStatus.valueOf(
                status.toUpperCase(Locale.ROOT));
    }

    public void setStatus(OfferStatus status) {
        this.status = status == null
                ? null
                : status.name().toLowerCase(Locale.ROOT);
    }
}