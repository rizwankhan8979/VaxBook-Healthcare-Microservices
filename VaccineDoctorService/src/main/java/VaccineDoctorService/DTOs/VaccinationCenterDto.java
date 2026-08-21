package VaccineDoctorService.DTOs;

import lombok.Data;

import java.time.LocalTime;

@Data
public class VaccinationCenterDto {
    private Long id;
    private String centreName;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private String address;
    private int doseCapacity;

}
