package VaccineDoseService.DTOs;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DoseResponseDto {
    private Long id;
    private Long userId;
    private String userName;
    private String userMobileNo;
    private String doctorName;
    private String centerName;
    private String vaccineName;
    private String vialNumber;
    private int doseNumber;
    private LocalDateTime vaccinationDate;
    private String certificateNo;
    private String status;
    private String message;
}
