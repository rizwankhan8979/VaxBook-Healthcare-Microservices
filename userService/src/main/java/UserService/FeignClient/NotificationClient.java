package UserService.FeignClient;

import UserService.DTOs.RequestDto.SendEmailDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "NOTIFICATIONSERVICE", url = "http://localhost:8089/notification")
public interface NotificationClient {//client ke controller se methode ko uthana hai

    // 1. Send OTP for Forgot Password
    @PostMapping("/sendotp")
    ResponseEntity<String> sendOtp(@RequestParam("email") String email);

    // 2. Verify OTP for Forgot Password
    @PostMapping("/verify-otp")
    ResponseEntity<String> verifyOtp(@RequestParam("email") String email,
                                     @RequestParam("otp") String otp);

    // 3. Send Registration Welcome Message
    @PostMapping("/registermessage")
    ResponseEntity<String> registerMessage(@RequestBody SendEmailDto sendEmailDto);

    // 4. Send Login Notification Message
    @PostMapping("/loginmessage")
    ResponseEntity<String> loginMessage(@RequestBody SendEmailDto sendEmailDto);

    //Password Reset Success Email Call
    @PostMapping("/password-reset-success")
    ResponseEntity<String> sendPasswordResetSuccessMessage(@RequestBody SendEmailDto sendEmailDto);

}
