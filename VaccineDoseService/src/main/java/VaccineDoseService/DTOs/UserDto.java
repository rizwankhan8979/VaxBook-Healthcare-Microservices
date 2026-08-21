package VaccineDoseService.DTOs;

import lombok.Data;

@Data
public class UserDto {
    private Long id;
    private String name;
    private String email;
    private String mobileNo;
    private String gender;
    private int age;
    private boolean vaccinated;
}
