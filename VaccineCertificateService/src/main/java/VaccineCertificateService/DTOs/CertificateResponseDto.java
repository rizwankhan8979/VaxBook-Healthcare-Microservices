package VaccineCertificateService.DTOs;

import lombok.Data;

import java.util.List;

@Data
public class CertificateResponseDto {
    private String certificateNo;
    private String issueDate;

    // Beneficiary Details
    private String patientName;
    private String age;
    private String gender;
    private String mobileNumber;
    private Long userId;

    // Vaccination Status
    private String vaccinationStatus;
    private int totalDoses;

    // Doses History
    private List<DoseDto> doseRecords;

    private String verificationUrl;
    private String message;
}
