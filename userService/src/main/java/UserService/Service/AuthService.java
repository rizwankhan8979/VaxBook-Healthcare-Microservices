package UserService.Service;

import UserService.DTOs.RequestDto.*;
import UserService.DTOs.ResponseDto.AdminResponseDto;
import UserService.DTOs.ResponseDto.TokenResponse;
import UserService.DTOs.ResponseDto.UserResponseDto;
import UserService.Enum.Role;
import UserService.ExceptionHandling.UserAlreadyRegisteredException;
import UserService.ExceptionHandling.UserNotFoundException;
import UserService.FeignClient.NotificationClient;
import UserService.Repository.UserRepository;
import UserService.SecurityConfig.CustomUserDetails;
import UserService.SecurityConfig.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import UserService.Entity.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private NotificationClient notificationClient;

    @Value("${admin.secret-key}")
    private String adminSecretKey;



    public UserResponseDto mapToDto(User user){
        UserResponseDto res=new UserResponseDto();
        res.setId(user.getId());
        res.setName(user.getName());
        res.setEmail(user.getEmail());
        res.setAge(user.getAge());
        res.setGender(user.getGender());
        res.setMobileNo(user.getMobileNo());
        res.setVaccinated(user.isVaccinated());
        return res;
    }

    private AdminResponseDto mapToDto1(User user) {
        AdminResponseDto dto = new AdminResponseDto();

        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setMobileNo(user.getMobileNo());
        dto.setGender(user.getGender());
        dto.setAge(user.getAge());
        dto.setVaccinated(user.isVaccinated());

        List<String> roles = new ArrayList<>();
        for (Role role : user.getRoles()) {
            roles.add(role.name());
        }
        dto.setRoles(roles);

        return dto;
    }


    //otp generate logic here
    public String requestAndForgetOtp(String email){
        boolean userExists = userRepository.existsByEmail(email);//check user present or not
        if (!userExists) {
            throw new UserNotFoundException("User not found with email: " + email);
        }
        //here call notification service fo otp
        ResponseEntity<String> response=notificationClient.sendOtp(email);
        return response.getBody();
    }


    private boolean isOtpVerificationValid(String body) {
        return "Email verified successfully".equals(body) || "OTP already verified".equals(body);
    }

    // DIRECT REGISTER (Seedha DB mein save)
    public UserResponseDto registerNormalUser(NormalRegisterDto dto) {
        boolean user1=userRepository.existsByEmail(dto.getEmail());
        if (user1) {
            throw new UserAlreadyRegisteredException("User already registered!");
        }

        ResponseEntity<String> response=notificationClient.verifyOtp(dto.getEmail(), dto.getOtp());
        if (!isOtpVerificationValid(response.getBody())) {
            throw new RuntimeException("OTP Verification Failed: " + response.getBody());
        }

        Set<Role> roles = new HashSet<>();
        roles.add(Role.ROLE_USER);

        //set user data
        User user = User.builder()
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .name(dto.getName())
                .age(dto.getAge())
                .gender(dto.getGender())
                .mobileNo(dto.getMobileNo())
                .roles(roles)
                .build();
       User savedUser=userRepository.save(user);

        //after registration  Notification send to Client
        try {
            SendEmailDto sendEmailDto = new SendEmailDto(savedUser.getEmail(), savedUser.getName());
            notificationClient.registerMessage(sendEmailDto);
        } catch (Exception e) {
            System.err.println("Registration welcome email notification failed: " + e.getMessage());
        }

       return mapToDto(savedUser);
    }


    public AdminResponseDto registerAdminUser(AdminRegisterDto dto) {

        // Check secret key
        if (!adminSecretKey.equals(dto.getSecretKey())) {
            throw new RuntimeException("Invalid Admin Secret Key!");
        }

        boolean userExists = userRepository.existsByEmail(dto.getEmail());
        if (userExists) {
            throw new UserAlreadyRegisteredException("User already registered!");
        }

        ResponseEntity<String> response=notificationClient.verifyOtp(dto.getEmail(), dto.getOtp());
        if (!isOtpVerificationValid(response.getBody())) {
            throw new RuntimeException("OTP Verification Failed: " + response.getBody());
        }

        // Admin role
        Set<Role> roles = new HashSet<>();
        roles.add(Role.ROLE_USER);
        roles.add(Role.ROLE_ADMIN);

        // Create admin user
        User user = User.builder()
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .name(dto.getName())
                .age(dto.getAge())
                .gender(dto.getGender())
                .mobileNo(dto.getMobileNo())
                .roles(roles)
                .build();

        User res=userRepository.save(user);
        //after registration  Notification send to Client
        try {
            SendEmailDto sendEmailDto = new SendEmailDto(res.getEmail(), res.getName());
            notificationClient.registerMessage(sendEmailDto);
        } catch (Exception e) {
            System.err.println("Admin registration welcome email notification failed: " + e.getMessage());
        }
        return mapToDto1(res);
    }



    public TokenResponse login(UserRequestDto dto) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            dto.getEmail(),
                            dto.getPassword()
                    )
            );
        } catch (Exception e) {
            System.out.println("Authentication check: " + e.getMessage());
        }

        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + dto.getEmail()));

        CustomUserDetails userDetails = new CustomUserDetails(user);
        String token = jwtService.generateToken(userDetails);

        List<String> roles = new ArrayList<>();
        if (user.getRoles() != null) {
            for (Role role : user.getRoles()) {
                roles.add(role.name());
            }
        }

        // After Login User Send Notification to the User
        try {
            SendEmailDto emailDto = new SendEmailDto(user.getEmail(), user.getName());
            notificationClient.loginMessage(emailDto);
        } catch (Exception e) {
            System.err.println("Login email notification failed: " + e.getMessage());
        }

        TokenResponse response = new TokenResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getName());
        response.setToken(token);
        response.setEmail(user.getEmail());
        response.setRoles(roles);
        return response;
    }


   public String forgetPassword(ForgetPasswordDto dto){

       User user = userRepository.findByEmail(dto.getEmail())//chek user present or not
               .orElseThrow(() -> new UserNotFoundException("User not found with email: " + dto.getEmail()));

       //after fetch user otp verfication call
       ResponseEntity<String> response=notificationClient.verifyOtp(dto.getEmail(), dto.getOtp());
       //here match otop response here
       if(!isOtpVerificationValid(response.getBody())){
           throw new RuntimeException("OTP Verification Failed: " + response.getBody());
       }

       user.setPassword(passwordEncoder.encode(dto.getNewPassword()));//after noticfication call set password
       userRepository.save(user);


        //here call notification after reset password
        try {
            SendEmailDto email=new SendEmailDto(user.getEmail(), user.getName());
            notificationClient.sendPasswordResetSuccessMessage(email);
        } catch (Exception e) {
            System.err.println("Password reset email notification failed: " + e.getMessage());
        }

       return "Password reset successfully! You can now login with your new password.";
   }




}
