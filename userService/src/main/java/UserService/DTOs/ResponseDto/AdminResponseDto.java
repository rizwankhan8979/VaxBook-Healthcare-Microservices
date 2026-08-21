package UserService.DTOs.ResponseDto;

import UserService.Enum.Gender;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminResponseDto {
    private Long id;
    private String name;
    private String email;
    private String mobileNo;
    private Gender gender;
    private int age;
    private boolean vaccinated;
    private List<String> roles;

}
