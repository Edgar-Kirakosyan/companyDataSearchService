package com.example.companyDataSearch.repository;

import com.example.companyDataSearch.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findByCompanyNumber(String companyNumber);
}
