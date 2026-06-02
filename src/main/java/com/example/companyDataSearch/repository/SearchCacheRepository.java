package com.example.companyDataSearch.repository;

import com.example.companyDataSearch.model.SearchCache;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SearchCacheRepository extends JpaRepository<SearchCache, Long> {
    Optional<SearchCache> findByQueryText(String queryText);
}
