package notification_service.Controller;

import notification_service.DTOS.SendEmailDto;
import notification_service.Service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notification")
public class NotificationController {

    private NotificationService notificationService;

    public NotificationController(NotificationService notificationService){
        this.notificationService=notificationService;
    }


    @PostMapping("/sendotp")
    public ResponseEntity<String> sendOtp(@RequestParam String email){
        String otp=notificationService.generateAndSendOtp(email);
        return ResponseEntity.ok(otp);

    }

    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(@RequestParam String email,
                                            @RequestParam String otp){
        String response=notificationService.verifyOtp(email, otp);
        return ResponseEntity.ok(response);

    }

    @PostMapping("/registermessage")
    public ResponseEntity<String> registerMessage(@RequestBody SendEmailDto sendEmailDto){
        notificationService.registerUserMessage(sendEmailDto.getEmail(), sendEmailDto.getName());
        return ResponseEntity.ok("Registration Notification send Succesfully..");
    }

    @PostMapping("/loginmessage")
    public ResponseEntity<String> loginMessage(@RequestBody SendEmailDto sendEmailDto){
        notificationService.loginUserMessage(sendEmailDto.getEmail(), sendEmailDto.getName());
        return  ResponseEntity.ok("Login Notification Send Successfully..");
    }


   @PostMapping("/password-reset-success")
    public ResponseEntity<String> passwordResetSuccessMessage(@RequestBody SendEmailDto sendEmailDto) {
        notificationService.sendPasswordResetSuccessMessage(sendEmailDto.getEmail(), sendEmailDto.getName());
        return ResponseEntity.ok("Password Reset Confirmation Mail Sent Successfully..");
    }

    @PostMapping("/appointmentmessage")
    public ResponseEntity<String> sendAppointmentConfirmationMessage(@RequestBody notification_service.DTOS.AppointmentEmailDto dto) {
        notificationService.sendAppointmentConfirmationMessage(dto);
        return ResponseEntity.ok("Appointment Confirmation Email Sent Successfully..");
    }

    @PostMapping("/certificatemessage")
    public ResponseEntity<String> sendCertificateConfirmationMessage(@RequestBody notification_service.DTOS.CertificateEmailDto dto) {
        notificationService.sendCertificateGeneratedMessage(dto);
        return ResponseEntity.ok("Certificate Confirmation Email Sent Successfully..");
    }

}


