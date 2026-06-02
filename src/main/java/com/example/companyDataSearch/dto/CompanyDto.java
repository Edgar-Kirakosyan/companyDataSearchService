package com.example.companyDataSearch.dto;

import com.example.companyDataSearch.model.Company;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class CompanyDto {

    private String companyNumber;
    private String companyName;
    private String status;
    private String companyType;
    private String incorporatedOn;
    private String dissolvedOn;
    private String address;
    private List<OfficerDto> officers;
    private List<PscDto> personsWithSignificantControl;

    public static CompanyDto from(Company c) {
        CompanyDto dto = new CompanyDto();
        dto.companyNumber = c.getCompanyNumber();
        dto.companyName = c.getCompanyName();
        dto.status = c.getStatus();
        dto.companyType = c.getCompanyType();
        dto.incorporatedOn = c.getIncorporatedOn();
        dto.dissolvedOn = c.getDissolvedOn();
        dto.address = c.getAddress();
        dto.officers = c.getOfficers().stream().map(OfficerDto::from).toList();
        dto.personsWithSignificantControl = c.getPersonsWithSignificantControl().stream().map(PscDto::from).toList();
        return dto;
    }
}
