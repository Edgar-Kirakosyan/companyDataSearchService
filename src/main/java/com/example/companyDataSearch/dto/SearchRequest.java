package com.example.companyDataSearch.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class SearchRequest {
    private List<String> queries;
    private boolean forceRefresh = false;
}
