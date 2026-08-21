package UserService.Controller;

import UserService.DTOs.RequestDto.*;
import UserService.DTOs.ResponseDto.AdminResponseDto;
import UserService.DTOs.ResponseDto.TokenResponse;
import UserService.DTOs.ResponseDto.UserResponseDto;
import UserService.Service.AuthService;
import UserService.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import UserService.Entity.User;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserAuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserService userService;


    @PostMapping("/registernormaluser")
    public ResponseEntity<UserResponseDto> registerNormal(@RequestBody NormalRegisterDto dto) {
        UserResponseDto user = authService.registerNormalUser(dto);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(user);
    }

    @PostMapping("/registeradminuser")
    public ResponseEntity<AdminResponseDto> registerAdmin(@RequestBody AdminRegisterDto adminRegisterDto){
        AdminResponseDto res=authService.registerAdminUser(adminRegisterDto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(res);

    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody UserRequestDto dto) {
            TokenResponse response = authService.login(dto);
            return ResponseEntity.ok(response);
    }

    @GetMapping("/get/{email:.+}")
    public ResponseEntity<UserResponseDto> getProfile(@PathVariable String email) {
        UserResponseDto user = userService.getProfile(email);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/update/{email}")
    public ResponseEntity<?> updateProfile(@PathVariable String email,
                                           @RequestBody UpdateProfileDto dto) {
            User updatedUser = userService.updateProfile(email, dto);
            return ResponseEntity.ok(updatedUser);
    }

    @GetMapping("/getall")
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        List<UserResponseDto> list=userService.getAllUsers();
        return ResponseEntity.ok(list);
    }

    @DeleteMapping("/delete/{email}")
    public ResponseEntity<String> deleteUserByEmail(@PathVariable String email){
        userService.deleteUser(email);
        return ResponseEntity.ok("User deleted Succesfully");
    }

    @PostMapping("/forgetotp")
    public ResponseEntity<String> requestForgotPasswordOtp(@RequestParam String email) {
        String message = authService.requestAndForgetOtp(email);
        return ResponseEntity.ok(message);
    }

    @PostMapping("/forgetpassword")
    public ResponseEntity<String> resetPassword(@RequestBody ForgetPasswordDto dto) {
        String response = authService.forgetPassword(dto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/get-by-mobile/{mobileNo}")
    public ResponseEntity<UserResponseDto> getProfileByMobile(@PathVariable String mobileNo) {
        UserResponseDto user = userService.getProfileByMobile(mobileNo);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/get-by-id/{userId}")
    public ResponseEntity<UserResponseDto> getProfileById(@PathVariable Long userId) {
        UserResponseDto user = userService.getProfileById(userId);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/update-vaccination-status/{userId}")
    public ResponseEntity<UserResponseDto> updateVaccinationStatus(@PathVariable Long userId,
                                                                   @RequestParam boolean status) {
        UserResponseDto user = userService.updateVaccinationStatus(userId, status);
        return ResponseEntity.ok(user);
    }

}

