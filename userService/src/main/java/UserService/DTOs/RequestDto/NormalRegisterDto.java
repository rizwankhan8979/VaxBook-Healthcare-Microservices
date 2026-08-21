package UserService.DTOs.RequestDto;

import UserService.Enum.Gender;
import lombok.Data;

@Data
public class NormalRegisterDto {
    private String email;
    private String password;
    private String name;
    private int age;
    private Gender gender;
    private String mobileNo;
    private String otp;

}
