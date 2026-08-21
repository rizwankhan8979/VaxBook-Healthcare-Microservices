package paymentGateway.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender javaMailSender;

    public void sendEmail(String toEmail, String name, String orderId, String paymentId, Double amount, String purpose) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Payment Receipt Confirmed - VaxBook");

        String userName = (name != null && !name.trim().isEmpty()) ? name : "User";
        String formattedAmount = (amount != null) ? String.format("%,.2f", amount) : "0.00";
        String purposeText = (purpose != null && !purpose.trim().isEmpty()) ? purpose : "Vaccination Appointment Slot Booking Fee";

        String emailText = "Dear " + userName + ",\n\n"
                + "Welcome to VaxBook - Online Vaccination Booking & Certificate System!\n\n"
                + "Your payment for vaccination slot booking has been successfully processed and confirmed.\n\n"
                + "Payment Receipt Details:\n"
                + "--------------------------------------------------\n"
                + "Order ID               : " + (orderId != null ? orderId : "N/A") + "\n"
                + "Transaction ID         : " + (paymentId != null ? paymentId : "N/A") + "\n"
                + "Amount Paid            : ₹" + formattedAmount + "\n"
                + "Payment Status         : SUCCESS & CONFIRMED\n"
                + "Purpose                : " + purposeText + "\n"
                + "--------------------------------------------------\n\n"
                + "You can view your confirmed appointment details anytime in the VaxBook application portal.\n\n"
                + "Thank you for choosing VaxBook.\n\n"
                + "Best Regards,\n"
                + "VaxBook Team\n";

        message.setText(emailText);
        javaMailSender.send(message);
    }
}

