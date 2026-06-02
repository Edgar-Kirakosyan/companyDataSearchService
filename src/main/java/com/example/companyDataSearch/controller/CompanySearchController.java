package com.example.companyDataSearch.controller;

import com.example.companyDataSearch.dto.CompanyDto;
import com.example.companyDataSearch.dto.SearchRequest;
import com.example.companyDataSearch.dto.SearchResponse;
import com.example.companyDataSearch.service.CompanySearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class CompanySearchController {

    private final CompanySearchService searchService;

    @PostMapping("/search")
    public ResponseEntity<SearchResponse> search(@RequestBody SearchRequest request) {
        if (request.getQueries() == null || request.getQueries().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        Map<String, List<CompanyDto>> results = new HashMap<>();
        Map<String, Boolean> cacheFlags = new HashMap<>();

        for (String query : request.getQueries()) {
            if (query == null || query.isBlank()) continue;
            log.info("Processing query: '{}' forceRefresh={}", query, request.isForceRefresh());

            CompanySearchService.SearchResult result = searchService.search(query, request.isForceRefresh());
            results.put(query, result.companies());
            cacheFlags.put(query, result.fromCache());
        }

        SearchResponse response = new SearchResponse();
        response.setResults(results);
        response.setServedFromCache(cacheFlags);
        return ResponseEntity.ok(response);
    }
}
