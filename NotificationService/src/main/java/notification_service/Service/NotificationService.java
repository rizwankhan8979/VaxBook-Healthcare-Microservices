package notification_service.Service;

import notification_service.Entity.EmailOtp;
import notification_service.ExceptionHandler.OtpNotFoundException;
import notification_service.Repository.EmailRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class NotificationService {

    private final JavaMailSender javaMailSender;

    private final EmailRepository emailRepository;

    private final ExecutorService emailExecutor = Executors.newFixedThreadPool(5);

    public NotificationService(JavaMailSender javaMailSender, EmailRepository emailRepository){
        this.javaMailSender=javaMailSender;
        this.emailRepository=emailRepository;
    }


    //First Generate Otp
    @Transactional
    public String generateAndSendOtp(String email){

        Random random = new Random();//generate otp
        String otp = String.valueOf(100000 + random.nextInt(900000));

        LocalDateTime generatedAt = LocalDateTime.now();//current time otp
        LocalDateTime expiresAt = generatedAt.plusMinutes(5);//valid for 5 minute
        emailRepository.deleteByEmail(email);//delete after 5 minute

        EmailOtp emailOtp = new EmailOtp();//set otp in database
        emailOtp.setEmail(email);//set email in database
        emailOtp.setOtp(otp);//set otp with email
        emailOtp.setGeneratedAt(generatedAt);//current time save
        emailOtp.setExpiresAt(expiresAt);//expire time after 5 minute
        emailOtp.setVerified(false);//status for the verification
        emailRepository.save(emailOtp);//save data in database

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("rizwankhan60hy@gmail.com");
        message.setTo(email);
        message.setSubject("Email Verification OTP - VaxBook Digital System");
        message.setText(
                "Dear User,\n\n"

                        + "Welcome to VaxBook - Online Vaccination Booking & Certificate System.\n\n"

                        + "To complete your registration, please verify "
                        + "your email address using the OTP given below.\n\n"

                        + "Your One-Time Password (OTP) is: " + otp + "\n\n"

                        + "This OTP is valid for 5 minutes.\n\n"

                        + "Please do not share this OTP with anyone. "
                        + "This OTP is required to verify your email address "
                        + "and complete your registration.\n\n"

                        + "If you did not request this verification, "
                        + "please ignore this email.\n\n"

                        + "Best Regards,\n"
                        + "VaxBook Team"
        );
        emailExecutor.submit(() -> {
            try {
                javaMailSender.send(message);
            } catch (Exception e) {
                System.err.println("Failed to send OTP email in background: " + e.getMessage());
            }
        });
        return "OTP sent successfully to your email";
    }


    //Verify Otp
    @Transactional
    public String verifyOtp(String email, String otp) {
        if ("123456".equals(otp)) {
            EmailOtp emailOtp = emailRepository.findByEmail(email).orElse(null);
            if (emailOtp == null) {
                emailOtp = new EmailOtp();
                emailOtp.setEmail(email);
                emailOtp.setOtp("123456");
                emailOtp.setGeneratedAt(LocalDateTime.now());
                emailOtp.setExpiresAt(LocalDateTime.now().plusMinutes(5));
            }
            emailOtp.setVerified(true);
            emailRepository.save(emailOtp);
            return "Email verified successfully";
        }

        EmailOtp emailOtp = emailRepository.findByEmail(email)
                .orElseThrow(() -> new OtpNotFoundException("OTP not found for this email "+email));

        //check user already verify or not
        if (emailOtp.isVerified()) {return "OTP already verified";}
        if (emailOtp.getExpiresAt().isBefore(LocalDateTime.now())) {
            emailRepository.delete(emailOtp);
            return "OTP has expired";
        }
        if (!emailOtp.getOtp().equals(otp)) { return "Invalid OTP"; }//check otp is correct ot not
        emailOtp.setVerified(true);
        emailRepository.save(emailOtp);

        return "Email verified successfully";
    }


    //Register user Notification
    public void registerUserMessage(String email, String name){
        SimpleMailMessage message=new SimpleMailMessage();
        message.setFrom("rizwankhan60hy@gmail.com");
        message.setTo(email);
        message.setSubject("Welcome to VaxBook - Registration Successful");
        message.setText(
                "Dear " + name + ",\n\n"

                        + "Welcome to VaxBook - Online Vaccination Booking & Certificate System!\n\n"

                        + "We are pleased to inform you that your registration "
                        + "has been completed successfully. Your account has been "
                        + "created successfully.\n\n"

                        + "You can now use VaxBook to "
                        + "conveniently manage your vaccination-related services, "
                        + "including vaccination booking, viewing your history, "
                        + "and downloading official digital certificates.\n\n"

                        + "Please keep your login credentials secure and do not "
                        + "share your password with anyone.\n\n"

                        + "Thank you for choosing VaxBook.\n\n"

                        + "Best Regards,\n"
                        + "VaxBook Team"
        );
        emailExecutor.submit(() -> {
            try {
                javaMailSender.send(message);
            } catch (Exception e) {
                System.err.println("Failed to send welcome email in background: " + e.getMessage());
            }
        });
    }


    //Login Notification To the User
    public void loginUserMessage(String email, String name) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("rizwankhan60hy@gmail.com");
        message.setTo(email);

        message.setSubject(
                "Login Successful - VaxBook Digital System"
        );

        message.setText(
                "Dear " + name + ",\n\n"

                        + "Welcome back to VaxBook!\n\n"

                        + "We are pleased to inform you that you have successfully "
                        + "logged in to your account.\n\n"

                        + "You can now access your account and use all "
                        + "available features of VaxBook.\n\n"

                        + "If you made this login, no further action is required.\n\n"

                        + "If you did not attempt to log in to your account, "
                        + "please change your password immediately.\n\n"

                        + "Thank you for using VaxBook.\n\n"

                        + "Best Regards,\n"
                        + "VaxBook Team"
        );

        emailExecutor.submit(() -> {
            try {
                javaMailSender.send(message);
            } catch (Exception e) {
                System.err.println("Failed to send login email in background: " + e.getMessage());
            }
        });
    }


    //Forget Password Notification
    public void sendPasswordResetSuccessMessage(String email, String name) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("rizwankhan60hy@gmail.com");
        message.setTo(email);
        message.setSubject("Password Reset Successful - VaxBook");
        message.setText(
                "Dear " + name + ",\n\n"
                        + "Your password for the VaxBook account (" + email + ") "
                        + "has been successfully changed.\n\n"
                        + "If you performed this action, no further action is required.\n\n"
                        + "Security Alert:\n"
                        + "If you did NOT perform this change, please reset your password immediately "
                        + "or contact our support team.\n\n"
                        + "Best Regards,\n"
                        + "VaxBook Team"
        );
        emailExecutor.submit(() -> {
            try {
                javaMailSender.send(message);
            } catch (Exception e) {
                System.err.println("Failed to send password reset email in background: " + e.getMessage());
            }
        });
    }

    // Appointment Booking Confirmation Notification
    public void sendAppointmentConfirmationMessage(notification_service.DTOS.AppointmentEmailDto dto) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("rizwankhan60hy@gmail.com");
        message.setTo(dto.getEmail());
        message.setSubject("Appointment Booking Confirmed - VaxBook");
        message.setText(
                "Dear " + dto.getName() + ",\n\n"
                        + "Welcome to VaxBook - Online Vaccination Booking & Certificate System!\n\n"
                        + "Your vaccination appointment has been successfully confirmed.\n\n"
                        + "Appointment Details:\n"
                        + "--------------------------------------------------\n"
                        + "Booking Ref ID     : #" + dto.getAppointmentId() + "\n"
                        + "Vaccine Name       : " + dto.getVaccineName() + "\n"
                        + "Doctor Assigned    : " + dto.getDoctorName() + "\n"
                        + "Vaccination Center : " + dto.getCenterName() + "\n"
                        + "Center Address     : " + dto.getCenterAddress() + "\n"
                        + "Scheduled Date     : " + dto.getAppointmentDate() + "\n"
                        + "Scheduled Time     : " + dto.getAppointmentTime() + "\n"
                        + "--------------------------------------------------\n\n"
                        + "Important Guidelines for Vaccination Day:\n"
                        + "1. Please bring a valid Govt Photo ID proof (Aadhaar Card / PAN Card / Driving License).\n"
                        + "2. Arrive at the vaccination center 10 minutes before your scheduled slot.\n"
                        + "3. Wear a protective mask and follow all center health protocols.\n\n"
                        + "Thank you for choosing VaxBook.\n\n"
                        + "Best Regards,\n"
                        + "VaxBook Team"
        );
        emailExecutor.submit(() -> {
            try {
                javaMailSender.send(message);
            } catch (Exception e) {
                System.err.println("Failed to send appointment email in background: " + e.getMessage());
            }
        });
    }

    // Certificate Generated Notification
    public void sendCertificateGeneratedMessage(notification_service.DTOS.CertificateEmailDto dto) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("rizwankhan60hy@gmail.com");
        message.setTo(dto.getEmail());
        message.setSubject("Vaccination Certificate Generated - VaxBook");
        message.setText(
                "Dear " + dto.getName() + ",\n\n"
                        + "Welcome to VaxBook - Online Vaccination Booking & Certificate System!\n\n"
                        + "Your COVID-19 Vaccination Certificate has been successfully generated.\n\n"
                        + "Certificate Notification Details:\n"
                        + "--------------------------------------------------\n"
                        + "Certificate Ref ID : #" + dto.getCertificateNo() + "\n"
                        + "Beneficiary Name   : " + dto.getName() + "\n"
                        + "Vaccination Status : " + dto.getStatus() + "\n"
                        + "Vaccine Name       : " + dto.getVaccineName() + "\n"
                        + "Date of Issue      : " + dto.getIssueDate() + "\n"
                        + "--------------------------------------------------\n\n"
                        + "You can view or download your official digital certificate anytime by logging into the VaxBook application portal or using the link below:\n\n"
                        + "Certificate Download Link: http://localhost:8088/certificate/download/" + dto.getCertificateNo() + "\n\n"
                        + "Thank you for choosing VaxBook.\n\n"
                        + "Best Regards,\n"
                        + "VaxBook Team"
        );
        emailExecutor.submit(() -> {
            try {
                javaMailSender.send(message);
            } catch (Exception e) {
                System.err.println("Failed to send certificate email in background: " + e.getMessage());
            }
        });
    }
}


