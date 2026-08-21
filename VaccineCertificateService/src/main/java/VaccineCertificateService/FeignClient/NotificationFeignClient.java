package VaccineCertificateService.FeignClient;

import VaccineCertificateService.DTOs.CertificateEmailDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "NotificationService", url = "http://localhost:8089/notification")
public interface NotificationFeignClient {

    @PostMapping("/certificatemessage")
    ResponseEntity<String> sendCertificateMessage(@RequestBody CertificateEmailDto certificateEmailDto);
}
