package UserService.DTOs.ResponseDto;

import UserService.Enum.Gender;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponseDto {
    private Long id;
    private String name;
    private String email;
    private String mobileNo;
    private Gender gender;
    private int age;
    private boolean vaccinated;

}
