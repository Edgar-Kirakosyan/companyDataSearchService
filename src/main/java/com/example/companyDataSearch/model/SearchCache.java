package com.example.companyDataSearch.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "search_cache")
@Getter
@Setter
@NoArgsConstructor
public class SearchCache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "query_text", unique = true, nullable = false)
    private String queryText;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "search_cache_companies", joinColumns = @JoinColumn(name = "cache_id"))
    @Column(name = "company_number")
    @OrderColumn(name = "result_order")
    private List<String> companyNumbers = new ArrayList<>();

    @Column(name = "fetched_at", nullable = false)
    private LocalDateTime fetchedAt;
}
