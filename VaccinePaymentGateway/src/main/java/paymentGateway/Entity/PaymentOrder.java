package paymentGateway.Entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name="payment_order")
public class PaymentOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String phoneNumber;
    private String vaccineName;
    private String appointmentRefId;
    private Double amount;
    private String orderId;
    private String paymentId;
    private String status;
    private LocalDateTime createAt;

    public PaymentOrder() {
    }

    public PaymentOrder(Long id, String name, String email,
                        String phoneNumber, String vaccineName, String appointmentRefId,
                        Double amount, String orderId, String paymentId,
                        String status, LocalDateTime createAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.vaccineName = vaccineName;
        this.appointmentRefId = appointmentRefId;
        this.amount = amount;
        this.orderId = orderId;
        this.paymentId = paymentId;
        this.status = status;
        this.createAt = createAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getVaccineName() {
        return vaccineName;
    }

    public void setVaccineName(String vaccineName) {
        this.vaccineName = vaccineName;
    }

    public String getCourseName() {
        return vaccineName;
    }

    public void setCourseName(String courseName) {
        this.vaccineName = courseName;
    }

    public String getAppointmentRefId() {
        return appointmentRefId;
    }

    public void setAppointmentRefId(String appointmentRefId) {
        this.appointmentRefId = appointmentRefId;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreateAt() {
        return createAt;
    }

    public void setCreateAt(LocalDateTime createAt) {
        this.createAt = createAt;
    }

    public LocalDateTime getPaymentAt() {
        return createAt;
    }

    public void setPaymentAt(LocalDateTime createAt) {
        this.createAt = createAt;
    }
}
