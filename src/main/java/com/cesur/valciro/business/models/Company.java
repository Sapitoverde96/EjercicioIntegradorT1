package com.cesur.valciro.business.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

import java.time.LocalDate;

/**
 * Empresa a la que se asocian candidaturas.
 */
@Getter
@Setter
@Entity
@Table(name = "company")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "industry", nullable = false)
    private String industry;

    @Column(name = "website")
    private String website;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @OneToMany(mappedBy = "company", fetch = FetchType.LAZY)
    private List<Offer> offers = new ArrayList<>();
}
