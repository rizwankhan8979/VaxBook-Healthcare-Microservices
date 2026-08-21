package notification_service.DTOS;

import lombok.Data;

@Data
public class AppointmentEmailDto {
    private String email;
    private String name;
    private Long appointmentId;
    private String vaccineName;
    private String doctorName;
    private String centerName;
    private String centerAddress;
    private String appointmentDate;
    private String appointmentTime;
}
