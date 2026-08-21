package UserService.DTOs.ResponseDto;

import lombok.Data;

import java.util.List;

@Data
public class TokenResponse {
    private Long userId;
    private String token;
    private String username;
    private String email;
    private List<String> roles;

}
