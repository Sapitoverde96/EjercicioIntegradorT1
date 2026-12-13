package com.cesur.valciro.business.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Datos de una entrevista asociada a una oferta.
 */
@Getter
@Setter
@Entity
@Table(name = "interview")
public class Interview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "offer_id", nullable = false)
    private Offer offer;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "notes")
    private String notes;

    @Column(name = "type", nullable = false)
    private String type;

    @Column(name = "outcome", nullable = false)
    private String outcome;

    public InterviewType getType() {
        return type == null ? null :
                InterviewType.valueOf(
                        type.toUpperCase(Locale.ROOT));
    }

    public void setType(InterviewType type) {
        this.type = type == null ? null :
                type.name().toLowerCase(Locale.ROOT);
    }

    public InterviewOutcome getOutcome() {
        return outcome == null ? null :
                InterviewOutcome.valueOf(
                        outcome.toUpperCase(Locale.ROOT));
    }

    public void setOutcome(InterviewOutcome outcome) {
        this.outcome = outcome == null ? null :
                outcome.name().toLowerCase(Locale.ROOT);
    }
}