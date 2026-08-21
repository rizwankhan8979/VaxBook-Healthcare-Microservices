package VaccineDoseService.DTOs;

import lombok.Data;

@Data
public class DoctorDto {
    private Long docId;
    private String name;
    private String email;
    private Long centerId;
}
