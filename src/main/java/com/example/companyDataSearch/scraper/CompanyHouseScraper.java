package com.example.companyDataSearch.scraper;

import com.example.companyDataSearch.model.Company;
import com.example.companyDataSearch.model.Officer;
import com.example.companyDataSearch.model.PersonWithSignificantControl;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class CompanyHouseScraper {

    private static final String BASE_URL = "https://find-and-update.company-information.service.gov.uk";
    private static final String USER_AGENT =
            "CompanyDataSearchService/1.0 (educational project; github.com/serob)";
    private static final int MAX_COMPANIES = 100;

    @Value("${scraper.request-delay-ms:800}")
    private int requestDelayMs;

    public List<Company> searchAndFetch(String query) {
        List<Company> results = new ArrayList<>();
        int page = 1;

        try {
            while (results.size() < MAX_COMPANIES) {
                List<String> numbers = scrapeSearchPage(query, page);
                if (numbers.isEmpty()) {
                    log.debug("No results on page {} for query '{}'", page, query);
                    break;
                }

                for (String number : numbers) {
                    if (results.size() >= MAX_COMPANIES) break;
                    try {
                        Company company = fetchCompany(number);
                        results.add(company);
                        delay();
                    } catch (Exception e) {
                        log.warn("Failed to fetch company {}: {}", number, e.getMessage());
                    }
                }

                if (numbers.size() < 20) break;
                page++;
                delay();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Scraping interrupted for query '{}'", query);
        }

        log.info("Fetched {} companies for query '{}'", results.size(), query);
        return results;
    }

    List<String> scrapeSearchPage(String query, int page) throws InterruptedException {
        String url = BASE_URL + "/search?q=" + URLEncoder.encode(query, StandardCharsets.UTF_8)
                + "&page=" + page;
        log.debug("Fetching search page: {}", url);

        Document doc = fetchDoc(url);
        if (doc == null) return List.of();

        List<String> numbers = new ArrayList<>();
        for (Element link : doc.select("li h3 a[href]")) {
            String href = link.attr("href");
            if (href.startsWith("/company/")) {
                String[] parts = href.split("/");
                if (parts.length >= 3 && !parts[2].isBlank()) {
                    numbers.add(parts[2]);
                }
            }
        }
        return numbers;
    }

    Company fetchCompany(String companyNumber) throws InterruptedException {
        Company company = new Company();
        company.setCompanyNumber(companyNumber);
        company.setFetchedAt(LocalDateTime.now());

        String overviewUrl = BASE_URL + "/company/" + companyNumber;
        Document overview = fetchDoc(overviewUrl);
        if (overview != null) {
            parseOverview(overview, company);
        }
        delay();

        String officersUrl = BASE_URL + "/company/" + companyNumber + "/officers";
        Document officersDoc = fetchDoc(officersUrl);
        if (officersDoc != null) {
            company.setOfficers(parseOfficers(officersDoc));
        }
        delay();

        String pscUrl = BASE_URL + "/company/" + companyNumber + "/persons-with-significant-control";
        Document pscDoc = fetchDoc(pscUrl);
        if (pscDoc != null) {
            company.setPersonsWithSignificantControl(parsePsc(pscDoc));
        }

        return company;
    }

    void parseOverview(Document doc, Company company) {

        Element h1 = doc.selectFirst("h1");
        if (h1 != null) company.setCompanyName(h1.text().trim());


        for (Element row : doc.select("dl div, dl .govuk-summary-list__row")) {
            String key = textOf(row.selectFirst("dt"));
            String value = textOf(row.selectFirst("dd"));
            if (key == null || value == null) continue;

            switch (key.toLowerCase()) {
                case "company status" -> company.setStatus(value);
                case "company type"   -> company.setCompanyType(value);
                case "incorporated on" -> company.setIncorporatedOn(value);
                case "dissolved on"    -> company.setDissolvedOn(value);
            }
        }


        Element addrHeading = doc.selectFirst("h2:containsOwn(Registered office address)");
        if (addrHeading != null) {
            Element addrPara = addrHeading.nextElementSibling();
            if (addrPara != null) company.setAddress(addrPara.text().trim());
        }


        if (company.getStatus() == null) {
            Element statusTag = doc.selectFirst(".status, [class*=status]");
            if (statusTag != null) company.setStatus(statusTag.text().trim());
        }
    }

    List<Officer> parseOfficers(Document doc) {
        List<Officer> officers = new ArrayList<>();


        for (Element item : doc.select("li:has(h3 a), li:has(h2 a)")) {
            Officer officer = new Officer();

            Element nameLink = item.selectFirst("h3 a, h2 a");
            if (nameLink == null) continue;
            officer.setName(nameLink.text().trim());


            for (Element row : item.select("dl div, .govuk-summary-list__row")) {
                String key = textOf(row.selectFirst("dt"));
                String value = textOf(row.selectFirst("dd"));
                if (key == null || value == null) continue;

                switch (key.toLowerCase()) {
                    case "role"              -> officer.setRole(value);
                    case "appointed on"      -> officer.setAppointedOn(value);
                    case "resigned on"       -> officer.setResignedOn(value);
                    case "nationality"       -> officer.setNationality(value);
                    case "date of birth"     -> officer.setDateOfBirth(value);
                    case "country of residence" -> officer.setCountryOfResidence(value);
                }
            }


            if (officer.getRole() == null) {

                String itemText = item.text();
                for (String role : List.of("Director", "Secretary", "LLP Designated Member",
                        "LLP Member", "Corporate Director", "Nominee Director")) {
                    if (itemText.contains(role)) {
                        officer.setRole(role);
                        break;
                    }
                }
            }

            officers.add(officer);
        }

        return officers;
    }

    List<PersonWithSignificantControl> parsePsc(Document doc) {
        List<PersonWithSignificantControl> pscs = new ArrayList<>();


        for (Element item : doc.select("li:has(h3 a), li:has(h2 a)")) {
            PersonWithSignificantControl psc = new PersonWithSignificantControl();

            Element nameLink = item.selectFirst("h3 a, h2 a");
            if (nameLink == null) continue;
            psc.setName(nameLink.text().trim());

            List<String> controls = new ArrayList<>();

            for (Element row : item.select("dl div, .govuk-summary-list__row")) {
                String key = textOf(row.selectFirst("dt"));
                String value = textOf(row.selectFirst("dd"));
                if (key == null || value == null) continue;

                switch (key.toLowerCase()) {
                    case "notified on"         -> psc.setNotifiedOn(value);
                    case "nationality"          -> psc.setNationality(value);
                    case "country of residence" -> psc.setCountryOfResidence(value);

                    case "nature of control"   -> controls.add(value);
                    default -> {
                        if (key.toLowerCase().startsWith("nature of control")) {
                            controls.add(value);
                        }
                    }
                }
            }

            if (!controls.isEmpty()) {
                psc.setNatureOfControl(String.join("; ", controls));
            }

            pscs.add(psc);
        }

        return pscs;
    }


    private Document fetchDoc(String url) {
        try {
            return Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .timeout(15_000)
                    .get();
        } catch (IOException e) {
            log.warn("HTTP error fetching {}: {}", url, e.getMessage());
            return null;
        }
    }

    private void delay() throws InterruptedException {
        Thread.sleep(requestDelayMs);
    }

    private String textOf(Element el) {
        return el == null ? null : el.text().trim();
    }
}
