package com.example.companyDataSearch.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "persons_with_significant_control")
@Getter
@Setter
@NoArgsConstructor
public class PersonWithSignificantControl {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "nature_of_control", length = 1000)
    private String natureOfControl;

    @Column(name = "notified_on")
    private String notifiedOn;

    private String nationality;

    @Column(name = "country_of_residence")
    private String countryOfResidence;
}
