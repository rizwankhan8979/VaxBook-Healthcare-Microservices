package VaccineDoseService.DTOs;

import lombok.Data;

@Data
public class VaccineDto {
    private int id;
    private String vaccineName;
    private String manufacturer;
    private int dosesRequired;
}
