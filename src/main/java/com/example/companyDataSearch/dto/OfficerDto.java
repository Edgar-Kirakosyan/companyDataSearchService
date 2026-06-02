package com.example.companyDataSearch.dto;

import com.example.companyDataSearch.model.Officer;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OfficerDto {

    private String name;
    private String role;
    private String appointedOn;
    private String resignedOn;
    private String nationality;
    private String dateOfBirth;
    private String countryOfResidence;

    public static OfficerDto from(Officer o) {
        OfficerDto dto = new OfficerDto();
        dto.name = o.getName();
        dto.role = o.getRole();
        dto.appointedOn = o.getAppointedOn();
        dto.resignedOn = o.getResignedOn();
        dto.nationality = o.getNationality();
        dto.dateOfBirth = o.getDateOfBirth();
        dto.countryOfResidence = o.getCountryOfResidence();
        return dto;
    }
}
