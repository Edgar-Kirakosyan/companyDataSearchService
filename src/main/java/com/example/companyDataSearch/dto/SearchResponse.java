package com.example.companyDataSearch.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class SearchResponse {
    private Map<String, List<CompanyDto>> results;
    private Map<String, Boolean> servedFromCache;
}
