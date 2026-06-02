package com.example.companyDataSearch.dto;

import com.example.companyDataSearch.model.PersonWithSignificantControl;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PscDto {

    private String name;
    private String natureOfControl;
    private String notifiedOn;
    private String nationality;
    private String countryOfResidence;

    public static PscDto from(PersonWithSignificantControl psc) {
        PscDto dto = new PscDto();
        dto.name = psc.getName();
        dto.natureOfControl = psc.getNatureOfControl();
        dto.notifiedOn = psc.getNotifiedOn();
        dto.nationality = psc.getNationality();
        dto.countryOfResidence = psc.getCountryOfResidence();
        return dto;
    }
}
