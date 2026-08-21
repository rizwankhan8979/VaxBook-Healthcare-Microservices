package VaccineCertificateService.DTOs;

import lombok.Data;

@Data
public class CertificateEmailDto {
    private String email;
    private String name;
    private String certificateNo;
    private String status;
    private String vaccineName;
    private String issueDate;
}
