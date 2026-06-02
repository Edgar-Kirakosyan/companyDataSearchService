package com.example.companyDataSearch.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "officers")
@Getter
@Setter
@NoArgsConstructor
public class Officer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String role;

    @Column(name = "appointed_on")
    private String appointedOn;

    @Column(name = "resigned_on")
    private String resignedOn;

    private String nationality;

    @Column(name = "date_of_birth")
    private String dateOfBirth;

    @Column(name = "country_of_residence")
    private String countryOfResidence;
}
