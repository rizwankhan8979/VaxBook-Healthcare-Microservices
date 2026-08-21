package VaccineCertificateService.Controller;

import VaccineCertificateService.DTOs.CertificateResponseDto;
import VaccineCertificateService.Service.CertificateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/certificate")
public class CertificateController {

    @Autowired
    private CertificateService certificateService;

    // 1. GENERATE CERTIFICATE BY USER ID
    @PostMapping("/generate/{userId}")
    public ResponseEntity<CertificateResponseDto> generateCertificate(@PathVariable("userId") Long userId) {
        CertificateResponseDto response = certificateService.generateCertificate(userId);
        return ResponseEntity.ok(response);
    }

    // 2. VIEW CERTIFICATE JSON DATA BY CERTIFICATE NO
    @GetMapping("/view/{certificateNo}")
    public ResponseEntity<CertificateResponseDto> viewCertificate(@PathVariable("certificateNo") String certificateNo) {
        CertificateResponseDto response = certificateService.getCertificateByNo(certificateNo);
        return ResponseEntity.ok(response);
    }

    // 3. DOWNLOAD PRINTABLE PDF CERTIFICATE FILE
    @GetMapping("/download/{certificateNo}")
    public ResponseEntity<byte[]> downloadCertificatePdf(
            @PathVariable("certificateNo") String certificateNo,
            @RequestParam(value = "dose", required = false) Integer doseNum) {
        byte[] pdfBytes = certificateService.generatePdfCertificate(certificateNo, doseNum);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", certificateNo + (doseNum != null ? "-dose" + doseNum : "") + ".pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }
}
