package UserService.DTOs.RequestDto;

import UserService.Enum.Gender;
import lombok.Data;

@Data
public class UpdateProfileDto {
    private String name;
    private int age;
    private Gender gender;
    private String mobileNo;

}
