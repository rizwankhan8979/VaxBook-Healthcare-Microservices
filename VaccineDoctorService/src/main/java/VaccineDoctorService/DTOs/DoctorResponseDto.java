package VaccineDoctorService.DTOs;

import VaccineDoctorService.Enum.Gender;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DoctorResponseDto {
    private Long docId;
    private String name;
    private int age;
    private Gender gender;
    private String email;
    private Long centerId;
}
