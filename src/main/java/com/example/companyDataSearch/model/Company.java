package com.example.companyDataSearch.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "companies")
@Getter
@Setter
@NoArgsConstructor
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_number", unique = true, nullable = false)
    private String companyNumber;

    @Column(name = "company_name")
    private String companyName;

    private String status;

    @Column(name = "company_type")
    private String companyType;

    @Column(name = "incorporated_on")
    private String incorporatedOn;

    @Column(name = "dissolved_on")
    private String dissolvedOn;

    @Column(name = "address", length = 1000)
    private String address;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "company_id")
    private List<Officer> officers = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "company_id")
    private List<PersonWithSignificantControl> personsWithSignificantControl = new ArrayList<>();

    @Column(name = "fetched_at", nullable = false)
    private LocalDateTime fetchedAt;
}
