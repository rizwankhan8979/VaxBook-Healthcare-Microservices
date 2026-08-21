package VaccineCertificateService.DTOs;

import lombok.Data;

@Data
public class UserDto {
    private Long id;
    private String name;
    private String email;
    private String mobileNo;
    private String gender;
    private String age;
}
