package VaccineCertificateService.DTOs;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DoseDto {
    private Long id;
    private Long userId;
    private String userName;
    private String userMobileNo;
    private String doctorName;
    private String vaccineName;
    private String centerName;
    private String centerAddress;
    private String vialNumber;
    private int doseNumber;
    private String certificateNo;
    private LocalDateTime doseTakenTime;
    private LocalDateTime vaccinationDate;

    public LocalDateTime getDoseTakenTime() {
        return doseTakenTime != null ? doseTakenTime : vaccinationDate;
    }
}
