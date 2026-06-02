package com.example.companyDataSearch.service;

import com.example.companyDataSearch.dto.CompanyDto;
import com.example.companyDataSearch.model.Company;
import com.example.companyDataSearch.model.SearchCache;
import com.example.companyDataSearch.repository.CompanyRepository;
import com.example.companyDataSearch.repository.SearchCacheRepository;
import com.example.companyDataSearch.scraper.CompanyHouseScraper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class CompanySearchService {

    private final CompanyRepository companyRepository;
    private final SearchCacheRepository searchCacheRepository;
    private final CompanyHouseScraper scraper;

    @Value("${cache.ttl-hours:24}")
    private int cacheTtlHours;

    @Transactional
    public SearchResult search(String query, boolean forceRefresh) {
        String normalizedQuery = query.strip().toLowerCase();

        Optional<SearchCache> existing = searchCacheRepository.findByQueryText(normalizedQuery);

        if (!forceRefresh && existing.isPresent() && isFresh(existing.get())) {
            log.info("Cache hit for query '{}'", normalizedQuery);
            List<CompanyDto> companies = existing.get().getCompanyNumbers().stream()
                    .map(companyRepository::findByCompanyNumber)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .map(CompanyDto::from)
                    .toList();
            return new SearchResult(companies, true);
        }

        log.info("Cache miss for query '{}' — fetching from Companies House", normalizedQuery);
        List<Company> fetched = scraper.searchAndFetch(query);

        List<String> numbers = new ArrayList<>();
        for (Company incoming : fetched) {
            Company saved = companyRepository.findByCompanyNumber(incoming.getCompanyNumber())
                    .map(c -> merge(c, incoming))
                    .orElse(incoming);
            companyRepository.save(saved);
            numbers.add(saved.getCompanyNumber());
        }

        SearchCache cache = existing.orElse(new SearchCache());
        cache.setQueryText(normalizedQuery);
        cache.setCompanyNumbers(numbers);
        cache.setFetchedAt(LocalDateTime.now());
        searchCacheRepository.save(cache);

        return new SearchResult(fetched.stream().map(CompanyDto::from).toList(), false);
    }

    private boolean isFresh(SearchCache cache) {
        return cache.getFetchedAt().plusHours(cacheTtlHours).isAfter(LocalDateTime.now());
    }

    private Company merge(Company existing, Company incoming) {
        existing.setCompanyName(incoming.getCompanyName());
        existing.setStatus(incoming.getStatus());
        existing.setCompanyType(incoming.getCompanyType());
        existing.setIncorporatedOn(incoming.getIncorporatedOn());
        existing.setDissolvedOn(incoming.getDissolvedOn());
        existing.setAddress(incoming.getAddress());
        existing.getOfficers().clear();
        existing.getOfficers().addAll(incoming.getOfficers());
        existing.getPersonsWithSignificantControl().clear();
        existing.getPersonsWithSignificantControl().addAll(incoming.getPersonsWithSignificantControl());
        existing.setFetchedAt(incoming.getFetchedAt());
        return existing;
    }

    public record SearchResult(List<CompanyDto> companies, boolean fromCache) {}
}
